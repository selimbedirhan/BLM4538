package com.focuswithsbo.auth.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JwtAuthenticationFilter — JWT Kimlik Doğrulama Filtresi
 *
 * Her HTTP isteğinde bir kez çalışan ({@link OncePerRequestFilter}) güvenlik filtresidir.
 * Spring Security'nin filtre zincirinde (Filter Chain) yer alır ve şu işlemleri yapar:
 *
 * 1. İstekteki "Authorization" header'ını kontrol eder
 * 2. "Bearer " ön ekiyle başlayan bir JWT token varsa çıkarır
 * 3. Token'ı {@link JwtTokenProvider} ile doğrular
 * 4. Token geçerliyse, kullanıcı bilgilerini SecurityContext'e yazar
 *
 * SecurityContext'e yazılan kimlik bilgisi sayesinde:
 * - Controller'larda {@code @AuthenticationPrincipal} ile kullanıcıya erişilebilir
 * - {@code @PreAuthorize} gibi yetkilendirme anotasyonları çalışır
 * - SecurityContextHolder.getContext().getAuthentication() ile her yerden erişilebilir
 *
 * Filtre Zinciri Akışı:
 * İstek → [JwtAuthenticationFilter] → [Diğer Filtreler] → Controller
 *                                         ↓
 *                              Token var mı? → Evet → Doğrula → SecurityContext'e yaz
 *                                             → Hayır → Devam et (anonim istek)
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService customUserDetailsService;

    /**
     * Constructor Injection — Bağımlılıklar Spring tarafından otomatik enjekte edilir.
     *
     * @param jwtTokenProvider         token doğrulama ve bilgi çıkarma servisi
     * @param customUserDetailsService veritabanından kullanıcı yükleme servisi
     */
    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
                                   CustomUserDetailsService customUserDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.customUserDetailsService = customUserDetailsService;
    }

    /**
     * Her istekte çalışan ana filtre metodu.
     *
     * @param request     gelen HTTP isteği
     * @param response    döndürülecek HTTP yanıtı
     * @param filterChain filtre zincirinin devamı
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // 1. İstekten JWT token'ı çıkar
            String jwt = extractJwtFromRequest(request);

            // 2. Token varsa ve geçerliyse kimlik doğrulama yap
            if (StringUtils.hasText(jwt) && jwtTokenProvider.validateToken(jwt)) {

                // 3. Token'dan e-posta adresini çıkar
                String email = jwtTokenProvider.getEmailFromToken(jwt);

                // 4. E-posta ile veritabanından kullanıcı bilgilerini yükle
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(email);

                // 5. Spring Security'nin anlayacağı Authentication nesnesini oluştur
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,              // Principal (kimlik)
                                null,                     // Credentials (şifre, artık gerek yok)
                                userDetails.getAuthorities()  // Yetkiler (roller)
                        );

                // 6. İstek detaylarını (IP adresi, session ID) authentication'a ekle
                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                // 7. SecurityContext'e yaz — Artık bu istek kimlik doğrulamalı
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Kullanıcı kimlik doğrulaması yapılamadı: {}", ex.getMessage());
        }

        // 8. Filtre zincirinin devamına geç (sonraki filtre veya controller)
        filterChain.doFilter(request, response);
    }

    /**
     * HTTP isteğinin "Authorization" header'ından JWT token'ı çıkarır.
     *
     * Header formatı: "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..."
     * "Bearer " ön eki (7 karakter) kaldırılarak saf token döndürülür.
     *
     * @param request HTTP isteği
     * @return JWT token veya null (token yoksa)
     */
    private String extractJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);  // "Bearer " sonrası = token
        }
        return null;
    }
}
