package com.bapting.domain.chat.controller;

import com.bapting.common.security.SecurityUtils;
import com.bapting.common.web.ApiResponse;
import com.bapting.domain.chat.dto.ChatMessagePageResponse;
import com.bapting.domain.chat.dto.ChatRoomSummaryResponse;
import com.bapting.domain.chat.dto.ReportRequest;
import com.bapting.domain.chat.service.ChatService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/rooms")
    public ApiResponse<List<ChatRoomSummaryResponse>> getRooms() {
        return ApiResponse.ok(chatService.getRooms(SecurityUtils.currentUserId()));
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ApiResponse<ChatMessagePageResponse> getMessages(
            @PathVariable Long roomId,
            @RequestParam(required = false) Long cursor,
            @RequestParam(defaultValue = "30") int size
    ) {
        return ApiResponse.ok(chatService.getMessages(SecurityUtils.currentUserId(), roomId, cursor, size));
    }

    @PostMapping("/rooms/{roomId}/leave")
    public ApiResponse<Void> leaveRoom(@PathVariable Long roomId) {
        chatService.leaveRoom(SecurityUtils.currentUserId(), roomId);
        return ApiResponse.ok(null);
    }

    @PostMapping("/rooms/{roomId}/reports")
    public ApiResponse<Void> createReport(@PathVariable Long roomId, @RequestBody @Valid ReportRequest request) {
        chatService.createReport(SecurityUtils.currentUserId(), roomId, request);
        return ApiResponse.ok(null);
    }
}
