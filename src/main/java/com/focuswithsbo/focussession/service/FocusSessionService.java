package com.focuswithsbo.focussession.service;

import com.focuswithsbo.common.exception.BadRequestException;
import com.focuswithsbo.common.exception.ResourceNotFoundException;
import com.focuswithsbo.dailystats.service.DailyStatsService;
import com.focuswithsbo.focussession.dto.FocusSessionResponse;
import com.focuswithsbo.focussession.dto.StartSessionRequest;
import com.focuswithsbo.focussession.entity.FocusSession;
import com.focuswithsbo.focussession.entity.SessionStatus;
import com.focuswithsbo.focussession.repository.FocusSessionRepository;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * FocusSessionService — Odaklanma Oturumu Servis Katmanı
 *
 * Timer modülünün tüm iş mantığını yönetir:
 * - Oturum başlatma, duraklatma, devam ettirme, tamamlama, iptal etme
 * - Sunucu zamanı tabanlı süre hesaplama (istemci saatinden bağımsız)
 * - Anti-cheat filtresi: 8 saat üzeri tek oturum engelleme
 * - Tamamlanan oturumlarda DailyStats güncelleme tetikleme
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FocusSessionService {

    /** Anti-cheat: tek bir oturumun aşamayacağı maksimum süre (saniye) */
    private static final long MAX_SESSION_SECONDS = 8 * 60 * 60; // 8 saat

    /** İptal edilmeyip istatistiğe yansıtılacak minimum süre (saniye) */
    private static final long MIN_COUNTED_SECONDS = 60; // 1 dakika

    private final FocusSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final DailyStatsService dailyStatsService;

    // ─────────────────────────────────────────────────────────────
    //  START
    // ─────────────────────────────────────────────────────────────

    /**
     * Yeni bir odaklanma oturumu başlatır.
     *
     * Kurallar:
     * - Kullanıcının zaten RUNNING veya PAUSED durumda bir oturumu varsa 400 hata döner.
     * - startTime sunucu zamanı (Instant.now()) ile set edilir.
     *
     * @param userId  JWT'den alınan kullanıcı ID'si
     * @param request Mod ve hedef süre bilgisi
     * @return Oluşturulan oturumun DTO'su
     */
    @Transactional
    public FocusSessionResponse start(UUID userId, StartSessionRequest request) {
        // Aktif oturum kontrolü
        boolean hasRunning = sessionRepository
                .findByUser_IdAndStatus(userId, SessionStatus.RUNNING).isPresent();
        boolean hasPaused = sessionRepository
                .findByUser_IdAndStatus(userId, SessionStatus.PAUSED).isPresent();

        if (hasRunning || hasPaused) {
            throw new BadRequestException(
                    "Zaten aktif bir odaklanma oturumunuz var. Önce mevcut oturumu tamamlayın veya iptal edin.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + userId));

        UUID roomId = request.roomId() != null ? UUID.fromString(request.roomId()) : null;

        FocusSession session = FocusSession.builder()
                .user(user)
                .mode(request.mode())
                .status(SessionStatus.RUNNING)
                .startTime(Instant.now())
                .roomId(roomId)
                .build();

        sessionRepository.save(session);
        log.info("Oturum başlatıldı: userId={}, mode={}, sessionId={}", userId, request.mode(), session.getId());

        return toResponse(session);
    }

    // ─────────────────────────────────────────────────────────────
    //  PAUSE
    // ─────────────────────────────────────────────────────────────

    /**
     * Çalışan bir oturumu duraklatır.
     *
     * Mekanizma:
     * - pausedAt = şimdiki zaman
     * - accumulatedSeconds += (şimdi - startTime) saniyeleri
     * - startTime değişmez; resume sırasında yeni startTime atanacak.
     *
     * @param sessionId Duraklatılacak oturum ID'si
     * @param userId    Güvenlik kontrolü için kullanıcı ID'si
     */
    @Transactional
    public FocusSessionResponse pause(UUID sessionId, UUID userId) {
        FocusSession session = getSessionForUser(sessionId, userId);

        if (session.getStatus() != SessionStatus.RUNNING) {
            throw new BadRequestException("Yalnızca RUNNING durumundaki oturumlar duraklatılabilir.");
        }

        Instant now = Instant.now();
        long elapsed = ChronoUnit.SECONDS.between(session.getStartTime(), now);

        session.setAccumulatedSeconds(session.getAccumulatedSeconds() + elapsed);
        session.setPausedAt(now);
        session.setStatus(SessionStatus.PAUSED);
        sessionRepository.save(session);

        log.info("Oturum duraklatıldı: sessionId={}, birikmiş={}s", sessionId, session.getAccumulatedSeconds());
        return toResponse(session);
    }

    // ─────────────────────────────────────────────────────────────
    //  RESUME
    // ─────────────────────────────────────────────────────────────

    /**
     * Duraklatılmış bir oturumu devam ettirir.
     *
     * Mekanizma:
     * - startTime = şimdiki zaman (yeni zaman dilimi başlıyor)
     * - pausedAt = null (temizlenir)
     * - accumulatedSeconds değişmez; pause sırasında zaten eklendi.
     *
     * @param sessionId Devam ettirilecek oturum ID'si
     * @param userId    Güvenlik kontrolü için kullanıcı ID'si
     */
    @Transactional
    public FocusSessionResponse resume(UUID sessionId, UUID userId) {
        FocusSession session = getSessionForUser(sessionId, userId);

        if (session.getStatus() != SessionStatus.PAUSED) {
            throw new BadRequestException("Yalnızca PAUSED durumundaki oturumlar devam ettirilebilir.");
        }

        session.setStartTime(Instant.now());
        session.setPausedAt(null);
        session.setStatus(SessionStatus.RUNNING);
        sessionRepository.save(session);

        log.info("Oturum devam ettirildi: sessionId={}", sessionId);
        return toResponse(session);
    }

    // ─────────────────────────────────────────────────────────────
    //  FINISH
    // ─────────────────────────────────────────────────────────────

    /**
     * Bir oturumu başarıyla tamamlar.
     *
     * Adımlar:
     * 1. Son zaman dilimini hesapla ve accumulatedSeconds'a ekle → totalSeconds
     * 2. Anti-cheat: 8 saat üzeri ise CANCELLED yap ve logla
     * 3. durationMinutes = totalSeconds / 60
     * 4. DailyStatsService.updateStats() ile günlük istatistikleri güncelle
     * 5. Oturumu COMPLETED olarak kaydet
     *
     * @param sessionId Tamamlanacak oturum ID'si
     * @param userId    Güvenlik kontrolü için kullanıcı ID'si
     */
    @Transactional
    public FocusSessionResponse finish(UUID sessionId, UUID userId) {
        FocusSession session = getSessionForUser(sessionId, userId);

        if (session.getStatus() != SessionStatus.RUNNING
                && session.getStatus() != SessionStatus.PAUSED) {
            throw new BadRequestException("Bu oturum zaten sonlandırılmış.");
        }

        Instant now = Instant.now();
        long totalSeconds;

        if (session.getStatus() == SessionStatus.RUNNING) {
            // Son aktif zaman dilimini hesaba kat
            long lastElapsed = ChronoUnit.SECONDS.between(session.getStartTime(), now);
            totalSeconds = session.getAccumulatedSeconds() + lastElapsed;
        } else {
            // PAUSED ise yeni bir zaman dilimi yok, sadece birikmiş süre sayılır
            totalSeconds = session.getAccumulatedSeconds();
        }

        // Anti-cheat kontrolü
        if (totalSeconds > MAX_SESSION_SECONDS) {
            log.warn("Anti-cheat: Şüpheli oturum süresi tespit edildi! userId={}, süre={}s — CANCELLED yapıldı",
                    userId, totalSeconds);
            session.setStatus(SessionStatus.CANCELLED);
            session.setEndTime(now);
            sessionRepository.save(session);
            throw new BadRequestException(
                    "Oturum süresi geçerli sınırı aştığı için iptal edildi. Lütfen daha kısa aralıklarla oturum kaydedin.");
        }

        int durationMinutes = (int) (totalSeconds / 60);

        session.setStatus(SessionStatus.COMPLETED);
        session.setEndTime(now);
        session.setDurationMinutes(durationMinutes);
        session.setAccumulatedSeconds(totalSeconds);
        sessionRepository.save(session);

        // Günlük istatistikleri güncelle (1 dk altı ise DailyStatsService içinde atlanır)
        dailyStatsService.updateStats(userId, totalSeconds);

        log.info("Oturum tamamlandı: sessionId={}, toplam={}s ({}dk)", sessionId, totalSeconds, durationMinutes);
        return toResponse(session);
    }

    // ─────────────────────────────────────────────────────────────
    //  CANCEL
    // ─────────────────────────────────────────────────────────────

    /**
     * Aktif veya duraklatılmış bir oturumu iptal eder.
     * İptal edilen oturumlar istatistiklere yansıtılmaz.
     *
     * @param sessionId İptal edilecek oturum ID'si
     * @param userId    Güvenlik kontrolü için kullanıcı ID'si
     */
    @Transactional
    public FocusSessionResponse cancel(UUID sessionId, UUID userId) {
        FocusSession session = getSessionForUser(sessionId, userId);

        if (session.getStatus() == SessionStatus.COMPLETED
                || session.getStatus() == SessionStatus.CANCELLED) {
            throw new BadRequestException("Bu oturum zaten sonlandırılmış.");
        }

        session.setStatus(SessionStatus.CANCELLED);
        session.setEndTime(Instant.now());
        sessionRepository.save(session);

        log.info("Oturum iptal edildi: sessionId={}", sessionId);
        return toResponse(session);
    }

    // ─────────────────────────────────────────────────────────────
    //  HISTORY
    // ─────────────────────────────────────────────────────────────

    /**
     * Kullanıcının tamamlanmış oturumlarını sayfalı döner.
     *
     * @param userId   Sorgulanacak kullanıcı ID'si
     * @param pageable Sayfalama bilgisi (page, size, sort)
     * @return Tamamlanmış oturumların sayfalı listesi
     */
    @Transactional(readOnly = true)
    public Page<FocusSessionResponse> getHistory(UUID userId, Pageable pageable) {
        return sessionRepository
                .findByUser_IdAndStatusOrderByStartTimeDesc(userId, SessionStatus.COMPLETED, pageable)
                .map(this::toResponse);
    }

    // ─────────────────────────────────────────────────────────────
    //  YARDIMCI METOTLAR
    // ─────────────────────────────────────────────────────────────

    /**
     * Oturumu hem ID hem de kullanıcı ID'sine göre getirir.
     * Başka bir kullanıcının oturumuna erişimi önler (403 yerine 404 döner).
     */
    private FocusSession getSessionForUser(UUID sessionId, UUID userId) {
        return sessionRepository.findByIdAndUser_Id(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Oturum bulunamadı: " + sessionId));
    }

    /**
     * FocusSession entity'sini FocusSessionResponse DTO'suna dönüştürür.
     * totalSeconds: RUNNING ise accumulatedSeconds (anlık); COMPLETED ise kesin değer.
     */
    private FocusSessionResponse toResponse(FocusSession session) {
        return new FocusSessionResponse(
                session.getId(),
                session.getMode(),
                session.getStatus(),
                session.getStartTime(),
                session.getEndTime(),
                session.getAccumulatedSeconds(),
                session.getAccumulatedSeconds(), // totalSeconds = accumulated (finish sonrası kesin)
                session.getDurationMinutes()
        );
    }
}
