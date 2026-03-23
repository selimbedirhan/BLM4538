package com.focuswithsbo.common.exception;

import com.focuswithsbo.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler — Merkezi Hata Yöneticisi
 *
 * {@code @RestControllerAdvice} anotasyonu sayesinde uygulamadaki tüm
 * Controller'lardan fırlatılan exception'ları tek bir noktada yakalar
 * ve standart {@link ApiResponse} formatında istemciye döner.
 *
 * Bu yaklaşımın avantajları:
 * 1. Her Controller'da ayrı ayrı try-catch yazmaya gerek kalmaz
 * 2. Tüm hata yanıtları aynı formatta olur (frontend için tutarlılık)
 * 3. Yeni bir exception tipi eklendiğinde sadece buraya bir metot eklenir
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Kaynak bulunamadı (404 Not Found) hatalarını yakalar.
     *
     * Örnek senaryo: Veritabanında olmayan bir kullanıcı ID'si ile sorgu yapıldığında.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Tekrar eden kaynak (409 Conflict) hatalarını yakalar.
     *
     * Örnek senaryo: Zaten kayıtlı bir e-posta adresiyle tekrar kayıt olmaya çalışıldığında.
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicateResource(DuplicateResourceException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Geçersiz istek (400 Bad Request) hatalarını yakalar.
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(BadRequestException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Kimlik doğrulama hatalarını yakalar (401 Unauthorized).
     *
     * Örnek senaryo: Yanlış e-posta veya şifre ile giriş yapılmaya çalışıldığında.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("E-posta veya şifre hatalı"));
    }

    /**
     * Bean Validation (@Valid) hatalarını yakalar (400 Bad Request).
     *
     * DTO'lardaki @NotBlank, @Email, @Size gibi doğrulama anotasyonları
     * başarısız olduğunda bu metot çalışır.
     *
     * Yanıtta her alan için ayrı ayrı hata mesajları döner:
     * { "success": false, "message": "Doğrulama hatası", "data": { "email": "...", "password": "..." } }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Map<String, String>>builder()
                        .success(false)
                        .message("Doğrulama hatası")
                        .data(errors)
                        .build());
    }

    /**
     * Beklenmeyen tüm hataları yakalar (500 Internal Server Error).
     *
     * Üstteki handler'ların hiçbirine uymayan her exception buraya düşer.
     * Güvenlik için hata detayları istemciye gösterilmez.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Beklenmeyen bir hata oluştu"));
    }
}
