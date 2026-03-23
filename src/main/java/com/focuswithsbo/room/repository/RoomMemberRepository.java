package com.focuswithsbo.room.repository;

import com.focuswithsbo.room.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * RoomMemberRepository — Oda Üyelik Veritabanı Erişim Katmanı
 *
 * Hafta 6'da Odalar işlemleri geliştirilirken özel sorgular eklenecektir.
 */
@Repository
public interface RoomMemberRepository extends JpaRepository<RoomMember, UUID> {
}
