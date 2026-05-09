package com.bapting.domain.matching.entity;

import com.bapting.common.config.BaseTimeEntity;
import com.bapting.domain.restaurant.entity.RestaurantCategory;
import com.bapting.domain.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_requests")
public class MatchRequest extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchMode mode;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private RestaurantCategory category;

    @Column
    private Long restaurantId;

    @Column(nullable = false)
    private LocalDateTime timeSlot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchRequestStatus status;

    @Column(nullable = false)
    private boolean relaxed;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column
    private LocalDateTime matchedAt;

    @Column
    private Long matchId;

    @Column
    private Long chatRoomId;

    protected MatchRequest() {
    }

    public MatchRequest(
            User user,
            MatchMode mode,
            RestaurantCategory category,
            Long restaurantId,
            LocalDateTime timeSlot,
            LocalDateTime expiresAt
    ) {
        this.user = user;
        this.mode = mode;
        this.category = category;
        this.restaurantId = restaurantId;
        this.timeSlot = timeSlot;
        this.status = MatchRequestStatus.PENDING;
        this.relaxed = false;
        this.expiresAt = expiresAt;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public MatchMode getMode() {
        return mode;
    }

    public RestaurantCategory getCategory() {
        return category;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public LocalDateTime getTimeSlot() {
        return timeSlot;
    }

    public MatchRequestStatus getStatus() {
        return status;
    }

    public boolean isRelaxed() {
        return relaxed;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getMatchedAt() {
        return matchedAt;
    }

    public void markMatched(LocalDateTime matchedAt, Long matchId, Long chatRoomId) {
        this.status = MatchRequestStatus.MATCHED;
        this.matchedAt = matchedAt;
        this.matchId = matchId;
        this.chatRoomId = chatRoomId;
    }

    public void cancel() {
        this.status = MatchRequestStatus.CANCELLED;
    }

    public void expire() {
        this.status = MatchRequestStatus.EXPIRED;
    }

    public boolean isPending() {
        return this.status == MatchRequestStatus.PENDING;
    }

    public void relaxToQuick() {
        this.mode = MatchMode.QUICK;
        this.category = null;
        this.restaurantId = null;
        this.relaxed = true;
    }

    public Long getMatchId() {
        return matchId;
    }

    public Long getChatRoomId() {
        return chatRoomId;
    }
}
