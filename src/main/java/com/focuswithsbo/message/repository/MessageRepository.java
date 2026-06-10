package com.focuswithsbo.message.repository;

import com.focuswithsbo.message.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {

    @Query("SELECT m FROM Message m JOIN FETCH m.sender WHERE m.room.id = :roomId ORDER BY m.sentAt DESC")
    List<Message> findByRoom_IdOrderBySentAtDesc(UUID roomId, Pageable pageable);
}
