package com.focuswithsbo.focussession.service;

import com.focuswithsbo.common.exception.BadRequestException;
import com.focuswithsbo.dailystats.service.DailyStatsService;
import com.focuswithsbo.focussession.dto.FocusSessionResponse;
import com.focuswithsbo.focussession.dto.StartSessionRequest;
import com.focuswithsbo.focussession.entity.FocusMode;
import com.focuswithsbo.focussession.entity.FocusSession;
import com.focuswithsbo.focussession.entity.SessionStatus;
import com.focuswithsbo.focussession.repository.FocusSessionRepository;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * FocusSessionServiceTest — Timer Servis Katmanı Birim Testleri
 *
 * JUnit 5 + Mockito kullanılarak yazılmıştır.
 * Veritabanı bağlantısı olmadan tamamen izole şekilde çalışır.
 *
 * Test edilen senaryolar:
 * - Başarılı oturum başlatma
 * - Zaten aktif oturum varken başlatma girişimi (hata beklenir)
 * - Başarılı duraklatma
 * - Duraklatılmamış oturumu duraklatma girişimi (hata beklenir)
 * - Başarılı devam ettirme
 * - Başarılı tamamlama ve süre hesaplama
 * - Anti-cheat: 8 saat üzeri oturum tamamlama girişimi (iptal beklenir)
 */
@ExtendWith(MockitoExtension.class)
class FocusSessionServiceTest {

    @Mock
    private FocusSessionRepository sessionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private DailyStatsService dailyStatsService;

    @InjectMocks
    private FocusSessionService sessionService;

    private UUID userId;
    private UUID sessionId;
    private User testUser;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        sessionId = UUID.randomUUID();
        testUser = User.builder()
                .id(userId)
                .email("test@example.com")
                .username("testuser")
                .passwordHash("hashed")
                .build();
    }

    // ─────────────────────────────────────────────────────────────
    //  START
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Başarılı oturum başlatma — RUNNING oturum oluşturulmalı")
    void start_shouldCreateRunningSession() {
        // Arrange
        when(sessionRepository.findByUser_IdAndStatus(userId, SessionStatus.RUNNING))
                .thenReturn(Optional.empty());
        when(sessionRepository.findByUser_IdAndStatus(userId, SessionStatus.PAUSED))
                .thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(sessionRepository.save(any(FocusSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        StartSessionRequest request = new StartSessionRequest(FocusMode.POMODORO, 25, null);

        // Act
        FocusSessionResponse response = sessionService.start(userId, request);

        // Assert
        assertThat(response.status()).isEqualTo(SessionStatus.RUNNING);
        assertThat(response.mode()).isEqualTo(FocusMode.POMODORO);
        verify(sessionRepository, times(1)).save(any(FocusSession.class));
    }

    @Test
    @DisplayName("Zaten aktif oturum varken başlatma — BadRequestException fırlatılmalı")
    void start_shouldThrow_whenRunningSessionExists() {
        // Arrange
        FocusSession existingSession = FocusSession.builder()
                .id(sessionId)
                .user(testUser)
                .status(SessionStatus.RUNNING)
                .mode(FocusMode.FREE)
                .startTime(Instant.now())
                .build();

        when(sessionRepository.findByUser_IdAndStatus(userId, SessionStatus.RUNNING))
                .thenReturn(Optional.of(existingSession));

        StartSessionRequest request = new StartSessionRequest(FocusMode.POMODORO, 25, null);

        // Act & Assert
        assertThatThrownBy(() -> sessionService.start(userId, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("aktif bir odaklanma oturumunuz var");
    }

    // ─────────────────────────────────────────────────────────────
    //  PAUSE
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Başarılı duraklatma — accumulated_seconds artmalı, status PAUSED olmalı")
    void pause_shouldAccumulateSecondsAndSetPaused() {
        // Arrange — 60 saniye önce başlatılmış bir oturum
        FocusSession session = FocusSession.builder()
                .id(sessionId)
                .user(testUser)
                .status(SessionStatus.RUNNING)
                .mode(FocusMode.POMODORO)
                .startTime(Instant.now().minusSeconds(60))
                .accumulatedSeconds(0L)
                .build();

        when(sessionRepository.findByIdAndUser_Id(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(any(FocusSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        FocusSessionResponse response = sessionService.pause(sessionId, userId);

        // Assert
        assertThat(response.status()).isEqualTo(SessionStatus.PAUSED);
        // 60 saniye civarında olmalı (±2 saniye tolerans)
        assertThat(response.accumulatedSeconds()).isBetween(58L, 62L);
    }

    @Test
    @DisplayName("PAUSED oturumu tekrar duraklatma girişimi — BadRequestException fırlatılmalı")
    void pause_shouldThrow_whenSessionAlreadyPaused() {
        // Arrange
        FocusSession session = FocusSession.builder()
                .id(sessionId)
                .user(testUser)
                .status(SessionStatus.PAUSED)
                .mode(FocusMode.POMODORO)
                .startTime(Instant.now().minusSeconds(30))
                .build();

        when(sessionRepository.findByIdAndUser_Id(sessionId, userId))
                .thenReturn(Optional.of(session));

        // Act & Assert
        assertThatThrownBy(() -> sessionService.pause(sessionId, userId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("RUNNING durumundaki oturumlar");
    }

    // ─────────────────────────────────────────────────────────────
    //  RESUME
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Başarılı devam ettirme — status RUNNING olmalı, startTime güncellenmeli")
    void resume_shouldSetRunningAndUpdateStartTime() {
        // Arrange
        Instant oldStartTime = Instant.now().minusSeconds(300);
        FocusSession session = FocusSession.builder()
                .id(sessionId)
                .user(testUser)
                .status(SessionStatus.PAUSED)
                .mode(FocusMode.DEEP_WORK)
                .startTime(oldStartTime)
                .accumulatedSeconds(300L)
                .build();

        when(sessionRepository.findByIdAndUser_Id(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(any(FocusSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        FocusSessionResponse response = sessionService.resume(sessionId, userId);

        // Assert
        assertThat(response.status()).isEqualTo(SessionStatus.RUNNING);
        // startTime güncellendi mi? (session.startTime artık oldStartTime değil)
        assertThat(session.getStartTime()).isNotEqualTo(oldStartTime);
        assertThat(session.getPausedAt()).isNull();
    }

    // ─────────────────────────────────────────────────────────────
    //  FINISH
    // ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Başarılı tamamlama — COMPLETED olmalı, DailyStats güncellenmeli")
    void finish_shouldCompleteSessionAndUpdateDailyStats() {
        // Arrange — 10 dakika (600 saniye) önce başlatılmış oturum
        FocusSession session = FocusSession.builder()
                .id(sessionId)
                .user(testUser)
                .status(SessionStatus.RUNNING)
                .mode(FocusMode.FREE)
                .startTime(Instant.now().minusSeconds(600))
                .accumulatedSeconds(0L)
                .build();

        when(sessionRepository.findByIdAndUser_Id(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(any(FocusSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        doNothing().when(dailyStatsService).updateStats(any(), anyLong());

        // Act
        FocusSessionResponse response = sessionService.finish(sessionId, userId);

        // Assert
        assertThat(response.status()).isEqualTo(SessionStatus.COMPLETED);
        assertThat(response.durationMinutes()).isBetween(9, 11); // ~10 dakika
        verify(dailyStatsService, times(1)).updateStats(eq(userId), anyLong());
    }

    @Test
    @DisplayName("Anti-cheat: 8 saat üzeri oturum — BadRequestException ve CANCELLED")
    void finish_shouldCancel_whenSessionExceedsMaxDuration() {
        // Arrange — 9 saat önce başlatılmış oturum (8 saat sınırını aşıyor)
        FocusSession session = FocusSession.builder()
                .id(sessionId)
                .user(testUser)
                .status(SessionStatus.RUNNING)
                .mode(FocusMode.FREE)
                .startTime(Instant.now().minusSeconds(9 * 60 * 60))
                .accumulatedSeconds(0L)
                .build();

        when(sessionRepository.findByIdAndUser_Id(sessionId, userId))
                .thenReturn(Optional.of(session));
        when(sessionRepository.save(any(FocusSession.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act & Assert
        assertThatThrownBy(() -> sessionService.finish(sessionId, userId))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("geçerli sınırı aştığı için iptal edildi");

        // DailyStats güncellenmemeli
        verify(dailyStatsService, never()).updateStats(any(), anyLong());
    }
}
