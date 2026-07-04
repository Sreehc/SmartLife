package com.smartlife.modules.chat.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.chat.dto.ChatReplyResponse;
import com.smartlife.modules.chat.dto.ChatSessionResponse;
import com.smartlife.modules.chat.dto.CloseChatSessionRequest;
import com.smartlife.modules.chat.dto.CreateChatSessionRequest;
import com.smartlife.modules.chat.dto.SendChatMessageRequest;
import com.smartlife.modules.chat.dto.TransferChatSessionRequest;
import com.smartlife.modules.chat.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/chat/sessions")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ApiResponse<ChatSessionResponse> createSession(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestBody(required = false) CreateChatSessionRequest request
    ) {
        CreateChatSessionRequest actualRequest = request == null ? new CreateChatSessionRequest(null, null, "APP", null) : request;
        return ApiResponse.success(chatService.createSession(authenticatedUser.userId(), actualRequest));
    }

    @GetMapping("/{sessionId}/messages")
    public ApiResponse<ChatSessionResponse> getMessages(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long sessionId
    ) {
        return ApiResponse.success(chatService.getSession(authenticatedUser.userId(), sessionId));
    }

    @PostMapping("/{sessionId}/messages")
    public ApiResponse<ChatReplyResponse> sendMessage(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long sessionId,
            @Valid @RequestBody SendChatMessageRequest request
    ) {
        return ApiResponse.success(chatService.sendMessage(authenticatedUser.userId(), sessionId, request));
    }

    @PostMapping("/{sessionId}/transfer")
    public ApiResponse<ChatSessionResponse> transfer(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long sessionId,
            @RequestBody(required = false) TransferChatSessionRequest request
    ) {
        return ApiResponse.success(chatService.transfer(authenticatedUser.userId(), sessionId, request));
    }

    @PostMapping("/{sessionId}/close")
    public ApiResponse<ChatSessionResponse> close(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long sessionId,
            @RequestBody(required = false) CloseChatSessionRequest request
    ) {
        return ApiResponse.success(chatService.close(authenticatedUser.userId(), sessionId, request));
    }
}
