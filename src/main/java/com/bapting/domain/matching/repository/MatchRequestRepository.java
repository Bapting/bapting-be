package com.bapting.domain.matching.repository;

import com.bapting.domain.matching.entity.MatchRequest;
import com.bapting.domain.matching.entity.MatchRequestStatus;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MatchRequestRepository extends JpaRepository<MatchRequest, Long> {

    Optional<MatchRequest> findByIdAndUser_Id(Long id, Long userId);

    boolean existsByUser_IdAndStatus(Long userId, MatchRequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT mr FROM MatchRequest mr JOIN FETCH mr.user WHERE mr.id = :id")
    Optional<MatchRequest> findForUpdateById(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT mr
            FROM MatchRequest mr
            JOIN FETCH mr.user
            WHERE mr.status = :status
              AND mr.timeSlot = :timeSlot
              AND mr.id <> :requestId
              AND mr.user.id <> :userId
              AND mr.expiresAt > :now
            ORDER BY mr.createdAt ASC
            """)
    List<MatchRequest> findPendingCandidatesForUpdate(
            @Param("status") MatchRequestStatus status,
            @Param("timeSlot") LocalDateTime timeSlot,
            @Param("requestId") Long requestId,
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now,
            Pageable pageable
    );

    List<MatchRequest> findByStatusAndExpiresAtBefore(MatchRequestStatus status, LocalDateTime now);
}
