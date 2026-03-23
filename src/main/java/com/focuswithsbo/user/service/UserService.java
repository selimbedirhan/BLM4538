package com.focuswithsbo.user.service;

import com.focuswithsbo.common.exception.ResourceNotFoundException;
import com.focuswithsbo.user.dto.UserResponse;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UserService — Kullanıcı İş Mantığı Katmanı
 *
 * Kullanıcıyla ilgili iş kurallarını içerir:
 * - Profil bilgilerini getirme
 * - İleride: profil güncelleme, istatistik hesaplama, vb.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * E-posta adresine göre kullanıcı profilini getirir.
     *
     * Entity'yi doğrudan döndürmek yerine DTO'ya dönüştürür.
     * Bu dönüşüm, hassas bilgilerin (şifre hash'i) API yanıtına sızmasını önler.
     *
     * @param email kullanıcının e-posta adresi
     * @return kullanıcı profil bilgileri
     * @throws ResourceNotFoundException kullanıcı bulunamazsa
     */
    @Transactional(readOnly = true)
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı", "email", email));

        return mapToResponse(user);
    }

    /**
     * User entity'sini UserResponse DTO'suna dönüştüren yardımcı metot.
     *
     * @param user veritabanından gelen kullanıcı entity'si
     * @return istemciye gönderilecek DTO
     */
    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .totalFocusMinutes(user.getTotalFocusMinutes())
                .currentStreak(user.getCurrentStreak())
                .longestStreak(user.getLongestStreak())
                .dailyGoalMinutes(user.getDailyGoalMinutes())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
