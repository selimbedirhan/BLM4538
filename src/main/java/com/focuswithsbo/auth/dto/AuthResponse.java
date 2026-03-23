package com.focuswithsbo.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * AuthResponse — Kimlik Doğrulama Yanıt DTO'su
 *
 * Başarılı kayıt veya giriş işleminden sonra istemciye dönen yanıt.
 * JWT token'ı ve temel kullanıcı bilgilerini içerir.
 *
 * İstemci (React Native) bu yanıttan:
 * 1. token'ı alır ve sonraki isteklerde Authorization header'ında kullanır
 * 2. userId, username, email bilgilerini local state'te saklar
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /** JWT erişim token'ı. Her API isteğinde "Bearer <token>" olarak gönderilir */
    private String token;

    /** Kullanıcının benzersiz ID'si */
    private UUID userId;

    /** Kullanıcı adı */
    private String username;

    /** E-posta adresi */
    private String email;

    /** Görünür ad (profilde gösterilir) */
    private String displayName;
}
