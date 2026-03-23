package com.focuswithsbo.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * RegisterRequest — Kayıt İsteği DTO'su (Data Transfer Object)
 *
 * İstemciden (React Native) gelen kayıt isteğinin verilerini taşır.
 * DTO, Controller katmanında alınır ve Service katmanına iletilir.
 * Entity ile doğrudan eşlenmez; bu sayede API sözleşmesi ve veri modeli
 * birbirinden bağımsız kalır.
 *
 * Bean Validation anotasyonları ({@code @NotBlank}, {@code @Email}, {@code @Size})
 * Controller'daki {@code @Valid} ile birlikte kullanıldığında,
 * geçersiz istekler otomatik olarak reddedilir ve
 * {@link com.focuswithsbo.common.exception.GlobalExceptionHandler} tarafından
 * standart hata yanıtlarına dönüştürülür.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "E-posta adresi boş olamaz")
    @Email(message = "Geçerli bir e-posta adresi giriniz")
    private String email;

    @NotBlank(message = "Kullanıcı adı boş olamaz")
    @Size(min = 3, max = 50, message = "Kullanıcı adı 3-50 karakter arasında olmalıdır")
    private String username;

    @NotBlank(message = "Şifre boş olamaz")
    @Size(min = 8, max = 100, message = "Şifre en az 8 karakter olmalıdır")
    private String password;

    @Size(max = 100, message = "Görünür ad en fazla 100 karakter olabilir")
    private String displayName;
}
