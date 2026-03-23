package com.focuswithsbo.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JwtTokenProvider — JWT Token Üretme ve Doğrulama Servisi
 *
 * Bu sınıf, JWT (JSON Web Token) işlemlerinin tamamından sorumludur:
 *
 * 1. Token Üretme: Kullanıcı giriş yaptığında, kimlik bilgilerini içeren
 *    imzalı bir token oluşturur.
 * 2. Token Doğrulama: Gelen isteklerdeki token'ın geçerli, süresi dolmamış
 *    ve değiştirilmemiş olduğunu kontrol eder.
 * 3. Bilgi Çıkarma: Token içinden kullanıcı e-postasını (subject) çıkarır.
 *
 * JWT Yapısı (3 parça, nokta ile ayrılır):
 * - Header:    Algoritma ve token tipi ({"alg":"HS256","typ":"JWT"})
 * - Payload:   Claim'ler — subject (e-posta), iat (oluşturma), exp (bitiş)
 * - Signature: Header + Payload'un secret key ile imzalanmış hali
 *
 * application.yml'den okunan değerler:
 * - jwt.secret:     Token imzalama anahtarı (Base64 encoded, min 256-bit)
 * - jwt.expiration: Token geçerlilik süresi (milisaniye)
 */
@Component
public class JwtTokenProvider {

    private static final Logger logger = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final SecretKey secretKey;
    private final long expirationMs;

    /**
     * Constructor — application.yml'den JWT ayarlarını enjekte eder.
     *
     * @param secret     Base64 encoded gizli anahtar
     * @param expiration token geçerlilik süresi (milisaniye)
     */
    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiration) {
        /*
         * Base64 encoded string'i byte dizisine çözer ve HMAC-SHA anahtarına dönüştürür.
         * Bu anahtar, token imzalamak ve doğrulamak için kullanılır.
         */
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expiration;
    }

    /**
     * Kimlik doğrulama bilgisinden JWT token üretir.
     *
     * Token içeriği (Claims):
     * - subject: Kullanıcının e-posta adresi (benzersiz tanımlayıcı olarak)
     * - issuedAt: Token'ın oluşturulma zamanı
     * - expiration: Token'ın geçerliliğinin biteceği zaman
     *
     * @param authentication Spring Security'nin doğruladığı kimlik bilgisi
     * @return imzalanmış JWT token string'i
     */
    public String generateToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(userDetails.getUsername())       // Subject = e-posta adresi
                .issuedAt(now)                            // Token oluşturulma zamanı
                .expiration(expiryDate)                   // Token bitiş zamanı
                .signWith(secretKey)                      // HMAC-SHA ile imzala
                .compact();                               // String'e dönüştür
    }

    /**
     * Token içinden kullanıcı e-posta adresini (subject) çıkarır.
     *
     * Bu metot, {@link JwtAuthenticationFilter} tarafından çağrılır.
     * Token'dan çıkarılan e-posta ile veritabanından kullanıcı bulunur.
     *
     * @param token JWT token string'i
     * @return token'ın subject'i (kullanıcı e-postası)
     */
    public String getEmailFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)                    // İmzayı doğrula
                .build()
                .parseSignedClaims(token)                 // Token'ı ayrıştır
                .getPayload();                            // Payload'u al

        return claims.getSubject();                       // Subject = e-posta
    }

    /**
     * Token'ın geçerli olup olmadığını kontrol eder.
     *
     * Kontrol edilen durumlar:
     * 1. İmza doğru mu? (token değiştirilmemiş mi?)
     * 2. Token formatı geçerli mi?
     * 3. Süre dolmuş mu?
     * 4. Token tipi destekleniyor mu?
     *
     * @param token JWT token string'i
     * @return geçerliyse true, değilse false
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (SecurityException ex) {
            logger.error("Geçersiz JWT imzası: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            logger.error("Bozuk JWT token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            logger.error("Süresi dolmuş JWT token: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            logger.error("Desteklenmeyen JWT token: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            logger.error("JWT claims boş: {}", ex.getMessage());
        }
        return false;
    }
}
