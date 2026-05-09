package com.bapting.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.bapting.domain.auth.dto.AuthTokenResponse;
import com.bapting.domain.auth.dto.SignupRequest;
import com.bapting.domain.auth.service.AuthService;
import com.bapting.domain.chat.dto.ChatRoomSummaryResponse;
import com.bapting.domain.chat.dto.ReportRequest;
import com.bapting.domain.chat.service.ChatService;
import com.bapting.domain.matching.dto.CreateMatchRequest;
import com.bapting.domain.matching.dto.MatchRequestResponse;
import com.bapting.domain.matching.entity.MatchMode;
import com.bapting.domain.matching.service.MatchingService;
import com.bapting.domain.restaurant.entity.RestaurantCategory;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class BaptingFlowIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private MatchingService matchingService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void signupMatchingChatAndReportFlowWorks() {
        AuthTokenResponse user1 = authService.signup(new SignupRequest("user1@test.com", "Pass1234!", "user1"));
        AuthTokenResponse user2 = authService.signup(new SignupRequest("user2@test.com", "Pass1234!", "user2"));

        LocalDateTime desiredAt = LocalDateTime.now().plusHours(1).withSecond(0).withNano(0);

        MatchRequestResponse firstRequest = matchingService.createRequest(
                user1.userId(),
                new CreateMatchRequest(MatchMode.QUICK, desiredAt, null, null)
        );
        assertThat(firstRequest.status().name()).isEqualTo("PENDING");

        MatchRequestResponse secondRequest = matchingService.createRequest(
                user2.userId(),
                new CreateMatchRequest(MatchMode.QUICK, desiredAt, null, null)
        );
        assertThat(secondRequest.status().name()).isEqualTo("MATCHED");
        assertThat(secondRequest.chatRoomId()).isNotNull();

        List<ChatRoomSummaryResponse> user1Rooms = chatService.getRooms(user1.userId());
        assertThat(user1Rooms).isNotEmpty();
        assertThat(user1Rooms.get(0).roomId()).isEqualTo(secondRequest.chatRoomId());

        chatService.createReport(
                user1.userId(),
                secondRequest.chatRoomId(),
                new ReportRequest(user2.userId(), "bad language", "test report")
        );
    }

    @Test
    void relaxationSuggestionAndExpirationAreReflected() {
        AuthTokenResponse user = authService.signup(new SignupRequest("user3@test.com", "Pass1234!", "user3"));

        LocalDateTime desiredAt = LocalDateTime.now().plusHours(2).withSecond(0).withNano(0);
        MatchRequestResponse request = matchingService.createRequest(
                user.userId(),
                new CreateMatchRequest(MatchMode.DELIVERY, desiredAt, RestaurantCategory.KOREAN, null)
        );

        LocalDateTime olderThanThirtySeconds = LocalDateTime.now().minusSeconds(31);
        jdbcTemplate.update(
                "UPDATE match_requests SET created_at = ?, updated_at = ? WHERE id = ?",
                Timestamp.valueOf(olderThanThirtySeconds),
                Timestamp.valueOf(olderThanThirtySeconds),
                request.requestId()
        );

        MatchRequestResponse suggested = matchingService.getRequest(user.userId(), request.requestId());
        assertThat(suggested.relaxationSuggested()).isTrue();

        jdbcTemplate.update(
                "UPDATE match_requests SET expires_at = ? WHERE id = ?",
                Timestamp.valueOf(LocalDateTime.now().minusSeconds(1)),
                request.requestId()
        );

        matchingService.expirePendingRequests();

        MatchRequestResponse expired = matchingService.getRequest(user.userId(), request.requestId());
        assertThat(expired.status().name()).isEqualTo("EXPIRED");
    }
}
