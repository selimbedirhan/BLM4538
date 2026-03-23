package com.focuswithsbo.friendship.repository;

import com.focuswithsbo.friendship.entity.Friendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * FriendshipRepository — Arkadaşlık Veritabanı Erişim Katmanı
 *
 * Hafta 8'de arkadaş takip sistemi geliştirilirken özel sorgular eklenecektir.
 */
@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, UUID> {
}
