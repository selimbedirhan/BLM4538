package com.focuswithsbo.room.repository;

import com.focuswithsbo.room.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * RoomRepository — Çalışma Odası Veritabanı Erişim Katmanı
 *
 * Hafta 6'da Odalar CRUD işlemleri geliştirilirken özel sorgular eklenecektir.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {
}
