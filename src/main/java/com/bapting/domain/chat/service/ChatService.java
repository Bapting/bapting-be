package com.bapting.domain.chat.service;

import com.bapting.common.error.ApiException;
import com.bapting.common.error.ErrorCode;
import com.bapting.domain.chat.dto.ChatMessagePageResponse;
import com.bapting.domain.chat.dto.ChatMessageResponse;
import com.bapting.domain.chat.dto.ChatRoomSummaryResponse;
import com.bapting.domain.chat.dto.ReportRequest;
import com.bapting.domain.chat.entity.ChatMessage;
import com.bapting.domain.chat.entity.ChatMessageType;
import com.bapting.domain.chat.entity.ChatRoom;
import com.bapting.domain.chat.entity.ChatRoomMember;
import com.bapting.domain.chat.entity.ChatRoomStatus;
import com.bapting.domain.chat.entity.Report;
import com.bapting.domain.chat.repository.ChatMessageRepository;
import com.bapting.domain.chat.repository.ChatRoomMemberRepository;
import com.bapting.domain.chat.repository.ChatRoomRepository;
import com.bapting.domain.chat.repository.ReportRepository;
import com.bapting.domain.user.entity.User;
import com.bapting.domain.user.repository.UserRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public ChatService(
            ChatRoomRepository chatRoomRepository,
            ChatRoomMemberRepository chatRoomMemberRepository,
            ChatMessageRepository chatMessageRepository,
            ReportRepository reportRepository,
            UserRepository userRepository,
            Clock clock
    ) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatRoomMemberRepository = chatRoomMemberRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional
    public ChatRoom createRoomForMatchParticipants(List<User> participants) {
        ChatRoom room = chatRoomRepository.save(new ChatRoom(ChatRoomStatus.ACTIVE));
        participants.forEach(user -> chatRoomMemberRepository.save(new ChatRoomMember(room, user)));
        chatMessageRepository.save(new ChatMessage(room, null, ChatMessageType.SYSTEM, "매칭이 완료되어 채팅방이 생성되었습니다."));
        return room;
    }

    @Transactional(readOnly = true)
    public List<ChatRoomSummaryResponse> getRooms(Long userId) {
        List<ChatRoomMember> memberships = chatRoomMemberRepository.findActiveRoomsByUserId(userId);
        List<ChatRoomSummaryResponse> response = new ArrayList<>();

        for (ChatRoomMember membership : memberships) {
            ChatRoom room = membership.getChatRoom();
            ChatMessage latest = chatMessageRepository.findTopByChatRoom_IdOrderByIdDesc(room.getId()).orElse(null);
            response.add(new ChatRoomSummaryResponse(
                    room.getId(),
                    chatRoomMemberRepository.countByChatRoom_IdAndLeftAtIsNull(room.getId()),
                    latest != null ? latest.getContent() : null,
                    latest != null ? latest.getCreatedAt() : null
            ));
        }

        return response;
    }

    @Transactional(readOnly = true)
    public ChatMessagePageResponse getMessages(Long userId, Long roomId, Long cursor, int size) {
        assertActiveMember(userId, roomId);
        List<ChatMessage> messages = chatMessageRepository.findHistory(roomId, cursor, PageRequest.of(0, size));
        messages.sort(Comparator.comparing(ChatMessage::getId));

        List<ChatMessageResponse> items = messages.stream()
                .map(this::toResponse)
                .toList();

        Long nextCursor = messages.isEmpty() ? null : messages.get(0).getId();
        if (messages.size() < size) {
            nextCursor = null;
        }

        return new ChatMessagePageResponse(items, nextCursor);
    }

    @Transactional
    public ChatMessageResponse sendUserMessage(Long userId, Long roomId, String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found."));
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Chat room not found."));

        assertActiveMember(userId, roomId);

        ChatMessage message = chatMessageRepository.save(new ChatMessage(room, user, ChatMessageType.USER, content));
        return toResponse(message);
    }

    @Transactional
    public ChatMessageResponse leaveRoom(Long userId, Long roomId) {
        ChatRoomMember member = chatRoomMemberRepository.findByChatRoom_IdAndUser_Id(roomId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Chat room member was not found."));

        if (!member.isActive()) {
            throw new ApiException(ErrorCode.MATCHING_INVALID_STATE, "You already left this room.");
        }

        member.leave(LocalDateTime.now(clock));
        chatRoomMemberRepository.save(member);

        ChatMessage systemMessage = chatMessageRepository.save(
                new ChatMessage(member.getChatRoom(), null, ChatMessageType.SYSTEM, member.getUser().getDisplayName() + " 님이 나갔습니다.")
        );
        return toResponse(systemMessage);
    }

    @Transactional
    public void createReport(Long userId, Long roomId, ReportRequest request) {
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found."));
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Chat room not found."));
        assertActiveMember(userId, roomId);

        reportRepository.save(new Report(room, reporter, request.targetUserId(), request.reason(), request.details()));
    }

    @Transactional(readOnly = true)
    public void assertActiveMember(Long userId, Long roomId) {
        boolean active = chatRoomMemberRepository.existsByChatRoom_IdAndUser_IdAndLeftAtIsNull(roomId, userId);
        if (!active) {
            throw new ApiException(ErrorCode.FORBIDDEN, "You are not an active participant of this room.");
        }
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getSender() == null ? null : message.getSender().getId(),
                message.getType(),
                message.getContent(),
                message.getCreatedAt()
        );
    }
}
