package com.bapting.domain.matching.service;

import com.bapting.common.error.ApiException;
import com.bapting.common.error.ErrorCode;
import com.bapting.domain.chat.entity.ChatRoom;
import com.bapting.domain.chat.service.ChatService;
import com.bapting.domain.matching.dto.CreateMatchRequest;
import com.bapting.domain.matching.dto.MatchRequestResponse;
import com.bapting.domain.matching.entity.Match;
import com.bapting.domain.matching.entity.MatchMode;
import com.bapting.domain.matching.entity.MatchParticipant;
import com.bapting.domain.matching.entity.MatchRequest;
import com.bapting.domain.matching.entity.MatchRequestStatus;
import com.bapting.domain.matching.repository.MatchParticipantRepository;
import com.bapting.domain.matching.repository.MatchRepository;
import com.bapting.domain.matching.repository.MatchRequestRepository;
import com.bapting.domain.realtime.service.RealtimeService;
import com.bapting.domain.user.entity.User;
import com.bapting.domain.user.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchingService {

    private static final int RELAXATION_SUGGESTION_SECONDS = 30;
    private static final int REQUEST_TIMEOUT_MINUTES = 5;

    private final MatchRequestRepository matchRequestRepository;
    private final MatchRepository matchRepository;
    private final MatchParticipantRepository matchParticipantRepository;
    private final UserRepository userRepository;
    private final ChatService chatService;
    private final RealtimeService realtimeService;
    private final Clock clock;

    public MatchingService(
            MatchRequestRepository matchRequestRepository,
            MatchRepository matchRepository,
            MatchParticipantRepository matchParticipantRepository,
            UserRepository userRepository,
            ChatService chatService,
            RealtimeService realtimeService,
            Clock clock
    ) {
        this.matchRequestRepository = matchRequestRepository;
        this.matchRepository = matchRepository;
        this.matchParticipantRepository = matchParticipantRepository;
        this.userRepository = userRepository;
        this.chatService = chatService;
        this.realtimeService = realtimeService;
        this.clock = clock;
    }

    @Transactional
    public MatchRequestResponse createRequest(Long userId, CreateMatchRequest request) {
        validateRequest(request);

        if (matchRequestRepository.existsByUser_IdAndStatus(userId, MatchRequestStatus.PENDING)) {
            throw new ApiException(ErrorCode.CONFLICT, "You already have an active matching request.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found."));

        MatchRequest matchRequest = new MatchRequest(
                user,
                request.mode(),
                request.category(),
                request.restaurantId(),
                TimeSlotCalculator.toThirtyMinuteSlot(request.desiredAt()),
                now().plusMinutes(REQUEST_TIMEOUT_MINUTES)
        );

        MatchRequest saved = matchRequestRepository.saveAndFlush(matchRequest);
        tryMatch(saved.getId());

        MatchRequest refreshed = matchRequestRepository.findByIdAndUser_Id(saved.getId(), userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Match request not found."));
        return toResponse(refreshed);
    }

    @Transactional
    public MatchRequestResponse relaxRequest(Long userId, Long requestId) {
        MatchRequest request = matchRequestRepository.findForUpdateById(requestId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Match request not found."));
        assertOwner(request, userId);
        assertPending(request);

        if (isExpired(request)) {
            request.expire();
            publishExpired(request);
            return toResponse(request);
        }

        request.relaxToQuick();
        matchRequestRepository.saveAndFlush(request);
        tryMatch(request.getId());

        return toResponse(request);
    }

    @Transactional(readOnly = true)
    public MatchRequestResponse getRequest(Long userId, Long requestId) {
        MatchRequest request = matchRequestRepository.findByIdAndUser_Id(requestId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Match request not found."));
        return toResponse(request);
    }

    @Transactional
    public void cancelRequest(Long userId, Long requestId) {
        MatchRequest request = matchRequestRepository.findForUpdateById(requestId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Match request not found."));

        assertOwner(request, userId);
        assertPending(request);

        request.cancel();
        matchRequestRepository.save(request);
        realtimeService.publishMatching(request.getId(), "MATCHING_STATUS", Map.of("status", request.getStatus().name()));
    }

    @Transactional
    public MatchRequestResponse subscribe(Long userId, Long requestId, String sessionId) {
        MatchRequest request = matchRequestRepository.findByIdAndUser_Id(requestId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Match request not found."));

        realtimeService.subscribeMatching(sessionId, requestId);

        MatchRequestResponse response = toResponse(request);
        realtimeService.publishMatching(requestId, "MATCHING_STATUS", response);
        return response;
    }

    @Scheduled(fixedDelay = 10000)
    @Transactional
    public void expirePendingRequests() {
        List<MatchRequest> expired = matchRequestRepository.findByStatusAndExpiresAtBefore(MatchRequestStatus.PENDING, now());
        for (MatchRequest request : expired) {
            request.expire();
            publishExpired(request);
        }
    }

    @Transactional
    public void tryMatch(Long requestId) {
        MatchRequest request = matchRequestRepository.findForUpdateById(requestId)
                .orElse(null);
        if (request == null || !request.isPending()) {
            return;
        }

        if (isExpired(request)) {
            request.expire();
            publishExpired(request);
            return;
        }

        List<MatchRequest> candidates = matchRequestRepository.findPendingCandidatesForUpdate(
                MatchRequestStatus.PENDING,
                request.getTimeSlot(),
                request.getId(),
                request.getUser().getId(),
                now(),
                PageRequest.of(0, 50)
        );

        for (MatchRequest candidate : candidates) {
            if (!candidate.isPending()) {
                continue;
            }
            if (isExpired(candidate)) {
                candidate.expire();
                publishExpired(candidate);
                continue;
            }
            if (!isCompatible(request, candidate)) {
                continue;
            }

            LocalDateTime matchedAt = now();
            ChatRoom room = chatService.createRoomForMatchParticipants(List.of(request.getUser(), candidate.getUser()));
            Match match = matchRepository.save(new Match(resolveMode(request, candidate), request.getTimeSlot(), matchedAt, room.getId()));

            matchParticipantRepository.save(new MatchParticipant(match, request.getUser()));
            matchParticipantRepository.save(new MatchParticipant(match, candidate.getUser()));

            request.markMatched(matchedAt, match.getId(), room.getId());
            candidate.markMatched(matchedAt, match.getId(), room.getId());

            publishMatched(request, candidate, match.getId(), room.getId());
            return;
        }

        realtimeService.publishMatching(request.getId(), "MATCHING_STATUS", toResponse(request));
    }

    private void validateRequest(CreateMatchRequest request) {
        if (request.mode() == MatchMode.DINING && request.restaurantId() == null) {
            throw new ApiException(ErrorCode.INVALID_REQUEST, "restaurantId is required for DINING mode.");
        }
        if (request.mode() == MatchMode.DELIVERY && request.category() == null) {
            throw new ApiException(ErrorCode.INVALID_REQUEST, "category is required for DELIVERY mode.");
        }
    }

    private boolean isCompatible(MatchRequest first, MatchRequest second) {
        if (first.getMode() == MatchMode.QUICK || second.getMode() == MatchMode.QUICK) {
            return true;
        }

        if (first.getMode() == MatchMode.DELIVERY && second.getMode() == MatchMode.DELIVERY) {
            return first.getCategory() == second.getCategory();
        }

        if (first.getMode() == MatchMode.DINING && second.getMode() == MatchMode.DINING) {
            return first.getRestaurantId() != null && first.getRestaurantId().equals(second.getRestaurantId());
        }

        return false;
    }

    private MatchMode resolveMode(MatchRequest first, MatchRequest second) {
        if (first.getMode() == MatchMode.DELIVERY && second.getMode() == MatchMode.DELIVERY) {
            return MatchMode.DELIVERY;
        }
        if (first.getMode() == MatchMode.DINING && second.getMode() == MatchMode.DINING) {
            return MatchMode.DINING;
        }
        return MatchMode.QUICK;
    }

    private void publishMatched(MatchRequest first, MatchRequest second, Long matchId, Long roomId) {
        Map<String, Object> firstPayload = Map.of(
                "requestId", first.getId(),
                "status", MatchRequestStatus.MATCHED.name(),
                "matchId", matchId,
                "chatRoomId", roomId,
                "partnerUserId", second.getUser().getId(),
                "partnerNickname", second.getUser().getDisplayName()
        );

        Map<String, Object> secondPayload = Map.of(
                "requestId", second.getId(),
                "status", MatchRequestStatus.MATCHED.name(),
                "matchId", matchId,
                "chatRoomId", roomId,
                "partnerUserId", first.getUser().getId(),
                "partnerNickname", first.getUser().getDisplayName()
        );

        realtimeService.publishMatching(first.getId(), "MATCHED", firstPayload);
        realtimeService.publishMatching(second.getId(), "MATCHED", secondPayload);
        realtimeService.publishUser(first.getUser().getId(), "MATCHED", firstPayload);
        realtimeService.publishUser(second.getUser().getId(), "MATCHED", secondPayload);
    }

    private void publishExpired(MatchRequest request) {
        Map<String, Object> payload = Map.of(
                "requestId", request.getId(),
                "status", MatchRequestStatus.EXPIRED.name()
        );
        realtimeService.publishMatching(request.getId(), "MATCH_EXPIRED", payload);
        realtimeService.publishUser(request.getUser().getId(), "MATCH_EXPIRED", payload);
    }

    private boolean isExpired(MatchRequest request) {
        return request.getExpiresAt().isBefore(now());
    }

    private void assertOwner(MatchRequest request, Long userId) {
        if (!request.getUser().getId().equals(userId)) {
            throw new ApiException(ErrorCode.FORBIDDEN, "This request belongs to another user.");
        }
    }

    private void assertPending(MatchRequest request) {
        if (!request.isPending()) {
            throw new ApiException(ErrorCode.MATCHING_INVALID_STATE, "Request is not in pending state.");
        }
    }

    private MatchRequestResponse toResponse(MatchRequest request) {
        LocalDateTime now = now();
        boolean relaxationSuggested = request.isPending()
                && !request.isRelaxed()
                && request.getMode() != MatchMode.QUICK
                && request.getCreatedAt().plusSeconds(RELAXATION_SUGGESTION_SECONDS).isBefore(now);

        return new MatchRequestResponse(
                request.getId(),
                request.getMode(),
                request.getStatus(),
                request.getTimeSlot(),
                request.getExpiresAt(),
                relaxationSuggested,
                request.isRelaxed(),
                request.getMatchId(),
                request.getChatRoomId()
        );
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
