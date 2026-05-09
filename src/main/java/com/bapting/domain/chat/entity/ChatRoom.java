package com.bapting.domain.chat.entity;

import com.bapting.common.config.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ChatRoomStatus status;

    protected ChatRoom() {
    }

    public ChatRoom(ChatRoomStatus status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public ChatRoomStatus getStatus() {
        return status;
    }
}
