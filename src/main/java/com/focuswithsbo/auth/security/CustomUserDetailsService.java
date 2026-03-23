package com.focuswithsbo.auth.security;

import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * CustomUserDetailsService — Özel Kullanıcı Yükleme Servisi
 *
 * Spring Security'nin {@link UserDetailsService} arayüzünü uygulayarak
 * veritabanından kullanıcı bilgilerini yükler.
 *
 * Spring Security, kimlik doğrulama sırasında bu servisi otomatik olarak çağırır:
 * 1. Giriş isteği gelir (e-posta + şifre)
 * 2. Bu servis, e-posta ile veritabanından User entity'sini çeker
 * 3. User entity'sini Spring Security'nin anlayacağı {@link UserDetails} nesnesine dönüştürür
 * 4. Spring Security, dönen UserDetails'taki şifre hash'ini istekteki şifreyle karşılaştırır
 *
 * Not: Spring Security'de "username" kavramı genelleştirilmiş bir tanımlayıcıdır.
 * Bu projede "username" olarak e-posta adresi kullanıyoruz çünkü:
 * - E-posta benzersiz (unique) ve değişmez bir tanımlayıcıdır
 * - Kullanıcılar genelde e-posta ile giriş yapar
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * E-posta adresine göre kullanıcıyı veritabanından yükler ve
     * Spring Security'nin {@link UserDetails} formatına dönüştürür.
     *
     * Spring Security'nin User nesnesi şu bilgileri taşır:
     * - username:    Kullanıcı tanımlayıcısı (bizde e-posta)
     * - password:    BCrypt ile hashlenmiş şifre
     * - authorities: Kullanıcının yetkileri (şimdilik boş, ileride ROLE_USER vb.)
     *
     * @param email kullanıcının e-posta adresi
     * @return Spring Security UserDetails nesnesi
     * @throws UsernameNotFoundException e-posta bulunamazsa
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Bu e-posta adresiyle kayıtlı kullanıcı bulunamadı: " + email
                ));

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),           // Username olarak e-posta kullanılıyor
                user.getPasswordHash(),    // BCrypt hashlenmiş şifre
                Collections.emptyList()    // Yetkiler (roller) — şimdilik boş
        );
    }
}
