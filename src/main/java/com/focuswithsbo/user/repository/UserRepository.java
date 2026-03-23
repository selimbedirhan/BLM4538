package com.focuswithsbo.user.repository;

import com.focuswithsbo.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * UserRepository — Kullanıcı Veritabanı Erişim Katmanı
 *
 * Spring Data JPA'nın {@link JpaRepository} arayüzünü genişleterek
 * temel CRUD işlemlerini (Create, Read, Update, Delete) otomatik olarak sağlar.
 *
 * JpaRepository'nin sağladığı hazır metotlar:
 * - save(entity)        → Kaydetme veya güncelleme
 * - findById(id)        → ID ile bulma
 * - findAll()           → Tüm kayıtları getirme
 * - deleteById(id)      → ID ile silme
 * - count()             → Toplam kayıt sayısı
 *
 * Aşağıdaki özel sorgular Spring Data JPA tarafından metot adından
 * otomatik olarak türetilir (Query Derivation):
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * E-posta adresine göre kullanıcı bulur.
     * Giriş (login) işleminde kullanılır.
     *
     * @param email aranacak e-posta adresi
     * @return kullanıcı varsa Optional içinde döner, yoksa Optional.empty()
     */
    Optional<User> findByEmail(String email);

    /**
     * Kullanıcı adına göre kullanıcı bulur.
     * Profil görüntüleme ve arkadaş ekleme işlemlerinde kullanılır.
     *
     * @param username aranacak kullanıcı adı
     * @return kullanıcı varsa Optional içinde döner, yoksa Optional.empty()
     */
    Optional<User> findByUsername(String username);

    /**
     * Belirtilen e-posta adresinin sistemde kayıtlı olup olmadığını kontrol eder.
     * Kayıt (register) işleminde duplicate kontrolü için kullanılır.
     *
     * @param email kontrol edilecek e-posta adresi
     * @return kayıtlıysa true, değilse false
     */
    boolean existsByEmail(String email);

    /**
     * Belirtilen kullanıcı adının sistemde kayıtlı olup olmadığını kontrol eder.
     * Kayıt (register) işleminde duplicate kontrolü için kullanılır.
     *
     * @param username kontrol edilecek kullanıcı adı
     * @return kayıtlıysa true, değilse false
     */
    boolean existsByUsername(String username);
}
