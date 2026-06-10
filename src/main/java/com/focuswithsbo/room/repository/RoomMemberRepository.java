package com.focuswithsbo.room.repository;

import com.focuswithsbo.room.entity.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomMemberRepository extends JpaRepository<RoomMember, UUID> {

    Optional<RoomMember> findByRoom_IdAndUser_Id(UUID roomId, UUID userId);

    boolean existsByRoom_IdAndUser_Id(UUID roomId, UUID userId);

    int countByRoom_Id(UUID roomId);

    @Query("SELECT m FROM RoomMember m JOIN FETCH m.user WHERE m.room.id = :roomId")
    List<RoomMember> findByRoom_IdWithUser(UUID roomId);

    List<RoomMember> findByUser_Id(UUID userId);
}
