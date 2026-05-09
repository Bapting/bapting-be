package com.bapting.domain.matching.entity;

import com.bapting.common.config.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "matches")
public class Match extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchMode mode;

    @Column(nullable = false)
    private LocalDateTime timeSlot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchStatus status;

    @Column(nullable = false)
    private LocalDateTime matchedAt;

    @Column
    private Long chatRoomId;

    protected Match() {
    }

    public Match(MatchMode mode, LocalDateTime timeSlot, LocalDateTime matchedAt, Long chatRoomId) {
        this.mode = mode;
        this.timeSlot = timeSlot;
        this.status = MatchStatus.ACTIVE;
        this.matchedAt = matchedAt;
        this.chatRoomId = chatRoomId;
    }

    public Long getId() {
        return id;
    }

    public MatchMode getMode() {
        return mode;
    }

    public LocalDateTime getTimeSlot() {
        return timeSlot;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public Long getChatRoomId() {
        return chatRoomId;
    }
}
