package com.bapting.domain.chat.repository;

import com.bapting.domain.chat.entity.ChatRoomMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatRoomMemberRepository extends JpaRepository<ChatRoomMember, Long> {

    @Query("""
            SELECT m
            FROM ChatRoomMember m
            JOIN FETCH m.chatRoom r
            WHERE m.user.id = :userId
              AND m.leftAt IS NULL
            ORDER BY m.updatedAt DESC
            """)
    List<ChatRoomMember> findActiveRoomsByUserId(@Param("userId") Long userId);

    Optional<ChatRoomMember> findByChatRoom_IdAndUser_Id(Long chatRoomId, Long userId);

    boolean existsByChatRoom_IdAndUser_IdAndLeftAtIsNull(Long chatRoomId, Long userId);

    long countByChatRoom_IdAndLeftAtIsNull(Long chatRoomId);
}
