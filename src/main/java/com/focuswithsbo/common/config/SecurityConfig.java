package com.focuswithsbo.common.config;

import com.focuswithsbo.auth.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * SecurityConfig — Spring Security Yapılandırması
 *
 * Uygulamanın güvenlik kurallarını tanımlar:
 *
 * 1. Hangi endpoint'ler herkesin erişimine açık? (örn: /api/auth/**)
 * 2. Hangi endpoint'ler kimlik doğrulama gerektirir? (geri kalan her şey)
 * 3. Şifreler nasıl hashlenir? (BCrypt)
 * 4. CORS (Cross-Origin Resource Sharing) ayarları nasıl?
 * 5. Oturum yönetimi nasıl? (STATELESS — JWT kullanıyoruz, server-side session yok)
 *
 * JWT tabanlı kimlik doğrulama avantajları:
 * - Sunucu tarafında oturum tutulmaz (ölçeklenebilirlik)
 * - Token istemcide saklanır (mobil uygulama için ideal)
 * - Her istek bağımsızdır (stateless)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Ana güvenlik filtre zincirini yapılandırır.
     *
     * @param http Spring Security'nin HTTP güvenlik yapılandırıcısı
     * @return yapılandırılmış güvenlik filtre zinciri
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // ---------------------------------------------------------------
            //  CORS — Cross-Origin Resource Sharing
            //  React Native gibi farklı origin'lerden gelen isteklere izin ver
            // ---------------------------------------------------------------
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ---------------------------------------------------------------
            //  CSRF — Cross-Site Request Forgery korumasını devre dışı bırak
            //  JWT token'ları kullandığımız için CSRF'e ihtiyacımız yok.
            //  CSRF, session-based (cookie tabanlı) kimlik doğrulama için gereklidir.
            // ---------------------------------------------------------------
            .csrf(AbstractHttpConfigurer::disable)

            // ---------------------------------------------------------------
            //  Oturum Yönetimi — STATELESS
            //  Sunucu tarafında HTTP session oluşturulmaz.
            //  Her istek, JWT token ile kendi kimliğini taşır.
            // ---------------------------------------------------------------
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // ---------------------------------------------------------------
            //  URL Bazlı Yetkilendirme Kuralları
            // ---------------------------------------------------------------
            .authorizeHttpRequests(auth -> auth
                // Auth endpoint'leri herkese açık (kayıt ve giriş)
                .requestMatchers("/api/auth/**").permitAll()
                // WebSocket endpoint'i herkese açık (bağlantı kurulduktan sonra doğrulanır)
                .requestMatchers("/ws/**").permitAll()
                // Sağlık kontrolü endpoint'i (ileride eklenecek)
                .requestMatchers("/actuator/**").permitAll()
                // Geri kalan TÜM endpoint'ler kimlik doğrulama gerektirir
                .anyRequest().authenticated()
            )

            // ---------------------------------------------------------------
            //  JWT Filtresi — UsernamePasswordAuthenticationFilter'dan ÖNCE çalışır
            //  Böylece JWT token ile kimlik doğrulama, form-based login'den önce
            //  değerlendirilir.
            // ---------------------------------------------------------------
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    /**
     * AuthenticationManager — Kimlik doğrulama yöneticisi.
     *
     * Service katmanında {@code authenticationManager.authenticate()} çağrısı
     * yapabilmek için bu bean'i oluşturuyoruz.
     *
     * Bu yönetici, giriş isteğindeki e-posta/şifre çiftini doğrulamak için
     * {@link com.focuswithsbo.auth.security.CustomUserDetailsService} ve
     * {@link #passwordEncoder()} bean'lerini otomatik olarak kullanır.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * PasswordEncoder — Şifre Hashleme Algoritması
     *
     * BCrypt algoritması kullanılır. Özellikleri:
     * - Tek yönlü hash (geri dönüşüm mümkün değil)
     * - Otomatik salt (tuz) ekleme (rainbow table saldırılarını engeller)
     * - Yapılandırılabilir zorluk faktörü (varsayılan: 10 round)
     * - Aynı şifre her seferinde farklı hash üretir (salt sayesinde)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * CORS Yapılandırması
     *
     * React Native (Expo) uygulamasından gelen isteklere izin vermek için
     * tüm origin'ler, header'lar ve metotlar açılır.
     *
     * Not: Üretim (production) ortamında sadece belirli origin'lere izin verilmelidir.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*"));           // Tüm origin'ler
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));           // Tüm header'lar
        configuration.setExposedHeaders(List.of("Authorization"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);  // Tüm endpoint'lere uygula
        return source;
    }
}
