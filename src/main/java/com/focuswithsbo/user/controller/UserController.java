package com.focuswithsbo.user.controller;

import com.focuswithsbo.common.dto.ApiResponse;
import com.focuswithsbo.user.dto.UserResponse;
import com.focuswithsbo.user.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * UserController — Kullanıcı API Endpoint'leri
 *
 * Kullanıcı profili ile ilgili REST API endpoint'lerini tanımlar.
 * Bu endpoint'ler JWT kimlik doğrulaması gerektirir.
 *
 * Endpoint'ler:
 * - GET /api/users/me → Giriş yapmış kullanıcının kendi profil bilgileri
 *
 * {@code Authentication} nesnesi Spring Security tarafından otomatik olarak
 * enjekte edilir. JwtAuthenticationFilter token'ı doğruladıktan sonra
 * SecurityContext'e yazdığı kimlik bilgisi buraya ulaşır.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/users/me — Mevcut Kullanıcının Profil Bilgileri
     *
     * JWT token ile kimlik doğrulanmış kullanıcının profilini döner.
     * Token'dan çıkarılan e-posta adresi ile veritabanından kullanıcı bulunur.
     *
     * Bu endpoint'e erişmek için Authorization header'ında geçerli bir JWT
     * token gönderilmelidir: "Authorization: Bearer eyJhbG..."
     *
     * @param authentication Spring Security tarafından enjekte edilen kimlik bilgisi
     * @return kullanıcı profil bilgileri (şifre hash'i hariç)
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        // authentication.getName() → SecurityContext'teki username = e-posta adresi
        String email = authentication.getName();
        UserResponse userResponse = userService.getUserByEmail(email);

        return ResponseEntity.ok(ApiResponse.success("Kullanıcı bilgileri", userResponse));
    }
}
