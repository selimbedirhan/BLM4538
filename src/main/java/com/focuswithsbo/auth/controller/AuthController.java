package com.focuswithsbo.auth.controller;

import com.focuswithsbo.auth.dto.AuthResponse;
import com.focuswithsbo.auth.dto.LoginRequest;
import com.focuswithsbo.auth.dto.RegisterRequest;
import com.focuswithsbo.auth.service.AuthService;
import com.focuswithsbo.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AuthController — Kimlik Doğrulama API Endpoint'leri
 *
 * Bu controller, kullanıcı kayıt ve giriş operasyonlarının REST API
 * endpoint'lerini tanımlar. {@code /api/auth} altında çalışır.
 *
 * Endpoint'ler:
 * - POST /api/auth/register → Yeni kullanıcı kaydı
 * - POST /api/auth/login    → Mevcut kullanıcı girişi
 *
 * Bu endpoint'ler SecurityConfig'de {@code .requestMatchers("/api/auth/**").permitAll()}
 * olarak tanımlandığı için JWT token olmadan erişilebilir.
 *
 * {@code @RestController} = {@code @Controller} + {@code @ResponseBody}
 * Tüm metotların dönüş değeri otomatik olarak JSON'a dönüştürülür.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * POST /api/auth/register — Yeni Kullanıcı Kaydı
     *
     * İstemciden gelen kayıt formunu doğrular ve yeni bir kullanıcı oluşturur.
     *
     * {@code @Valid}: RegisterRequest üzerindeki validation anotasyonlarını
     * ({@code @NotBlank}, {@code @Email}, {@code @Size}) çalıştırır.
     * Geçersiz veri durumunda otomatik olarak 400 Bad Request döner.
     *
     * {@code @RequestBody}: HTTP isteğinin gövdesindeki JSON'ı otomatik olarak
     * RegisterRequest nesnesine dönüştürür (Jackson deserialization).
     *
     * @param request kayıt form verileri
     * @return 201 Created — JWT token ve kullanıcı bilgileri
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse authResponse = authService.register(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Kayıt başarılı", authResponse));
    }

    /**
     * POST /api/auth/login — Kullanıcı Girişi
     *
     * İstemciden gelen giriş bilgilerini doğrular ve JWT token üretir.
     *
     * @param request giriş bilgileri (e-posta + şifre)
     * @return 200 OK — JWT token ve kullanıcı bilgileri
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse authResponse = authService.login(request);
        return ResponseEntity
                .ok(ApiResponse.success("Giriş başarılı", authResponse));
    }
}
