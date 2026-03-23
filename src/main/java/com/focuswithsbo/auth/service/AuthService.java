package com.focuswithsbo.auth.service;

import com.focuswithsbo.auth.dto.AuthResponse;
import com.focuswithsbo.auth.dto.LoginRequest;
import com.focuswithsbo.auth.dto.RegisterRequest;
import com.focuswithsbo.auth.security.JwtTokenProvider;
import com.focuswithsbo.common.exception.DuplicateResourceException;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService — Kimlik Doğrulama İş Mantığı Katmanı
 *
 * Kayıt (register) ve giriş (login) işlemlerinin iş mantığını içerir.
 * Controller'dan gelen DTO'ları alır, iş kurallarını uygular ve sonucu döner.
 *
 * Sorumlulukları:
 * 1. Kayıt: E-posta/kullanıcı adı benzersizlik kontrolü, şifre hashleme, kullanıcı
 *    oluşturma, JWT token üretme
 * 2. Giriş: Kimlik doğrulama (e-posta + şifre), JWT token üretme
 *
 * {@code @Transactional}: Kayıt işlemi sırasında veritabanı tutarlılığını garanti eder.
 * İşlem başarısız olursa tüm değişiklikler geri alınır (rollback).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Constructor Injection — Tüm bağımlılıklar Spring tarafından enjekte edilir.
     *
     * Neden Constructor Injection?
     * - Final alanlar kullanılabilir (immutability)
     * - Test yazarken mock nesneler kolayca verilebilir
     * - Bağımlılık eksik olursa derleme zamanında fark edilir
     */
    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * Yeni kullanıcı kaydı oluşturur.
     *
     * İşlem adımları:
     * 1. E-posta adresinin daha önce kayıtlı olup olmadığını kontrol et
     * 2. Kullanıcı adının daha önce alınıp alınmadığını kontrol et
     * 3. Şifreyi BCrypt ile hashle
     * 4. User entity'sini oluştur ve veritabanına kaydet
     * 5. Kayıt sonrası otomatik olarak JWT token üret (kullanıcı tekrar giriş yapmak zorunda kalmasın)
     * 6. AuthResponse döndür (token + kullanıcı bilgileri)
     *
     * @param request kayıt form verileri (email, username, password, displayName)
     * @return JWT token ve kullanıcı bilgileri içeren yanıt
     * @throws DuplicateResourceException e-posta veya kullanıcı adı zaten kayıtlıysa
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        // 1. E-posta benzersizlik kontrolü
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Bu e-posta adresi zaten kayıtlı");
        }

        // 2. Kullanıcı adı benzersizlik kontrolü
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Bu kullanıcı adı zaten kullanılıyor");
        }

        // 3. Şifreyi BCrypt ile hashle
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // 4. User entity'sini Builder pattern ile oluştur ve kaydet
        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .passwordHash(encodedPassword)
                .displayName(request.getDisplayName())
                .build();

        User savedUser = userRepository.save(user);

        // 5. Kayıt sonrası otomatik giriş yaparak JWT token üret
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String token = jwtTokenProvider.generateToken(authentication);

        // 6. Yanıtı oluştur ve döndür
        return AuthResponse.builder()
                .token(token)
                .userId(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .displayName(savedUser.getDisplayName())
                .build();
    }

    /**
     * Mevcut kullanıcı girişi yapar.
     *
     * İşlem adımları:
     * 1. E-posta + şifre çiftiyle kimlik doğrulama yap
     *    (AuthenticationManager → CustomUserDetailsService → BCrypt karşılaştırma)
     * 2. Doğrulama başarılıysa JWT token üret
     * 3. Kullanıcı bilgilerini veritabanından çek
     * 4. AuthResponse döndür
     *
     * @param request giriş form verileri (email, password)
     * @return JWT token ve kullanıcı bilgileri içeren yanıt
     * @throws org.springframework.security.authentication.BadCredentialsException şifre yanlışsa
     */
    public AuthResponse login(LoginRequest request) {

        // 1. Spring Security ile kimlik doğrulama
        // Başarısız olursa BadCredentialsException fırlatılır → GlobalExceptionHandler yakalar
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. JWT token üret
        String token = jwtTokenProvider.generateToken(authentication);

        // 3. Kullanıcı bilgilerini al
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        // 4. Yanıtı oluştur ve döndür
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .build();
    }
}
