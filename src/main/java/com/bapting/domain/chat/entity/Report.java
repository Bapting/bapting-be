package com.bapting.domain.chat.entity;

import com.bapting.common.config.BaseTimeEntity;
import com.bapting.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "reports")
public class Report extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chat_room_id")
    private ChatRoom chatRoom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_user_id")
    private User reporter;

    @Column
    private Long targetUserId;

    @Column(nullable = false, length = 1000)
    private String reason;

    @Column(length = 2000)
    private String details;

    protected Report() {
    }

    public Report(ChatRoom chatRoom, User reporter, Long targetUserId, String reason, String details) {
        this.chatRoom = chatRoom;
        this.reporter = reporter;
        this.targetUserId = targetUserId;
        this.reason = reason;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public ChatRoom getChatRoom() {
        return chatRoom;
    }

    public User getReporter() {
        return reporter;
    }

    public Long getTargetUserId() {
        return targetUserId;
    }

    public String getReason() {
        return reason;
    }

    public String getDetails() {
        return details;
    }
}
