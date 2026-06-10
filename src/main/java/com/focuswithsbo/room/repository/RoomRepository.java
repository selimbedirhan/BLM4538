package com.focuswithsbo.room.repository;

import com.focuswithsbo.room.dto.RoomDTOs;
import com.focuswithsbo.room.entity.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {

    Optional<Room> findByInviteCode(String inviteCode);

    @Query("""
            SELECT new com.focuswithsbo.room.dto.RoomDTOs$RoomResponse(
                r.id, r.name, r.description, r.owner.username,
                r.isPrivate, r.maxMembers, r.inviteCode,
                CAST(COUNT(m.id) AS int), r.createdAt
            )
            FROM Room r LEFT JOIN RoomMember m ON m.room.id = r.id
            WHERE r.isPrivate = false
            GROUP BY r.id, r.name, r.description, r.owner.username,
                     r.isPrivate, r.maxMembers, r.inviteCode, r.createdAt
            ORDER BY r.createdAt DESC
            """)
    Page<RoomDTOs.RoomResponse> findPublicRoomsWithMemberCount(Pageable pageable);
}
