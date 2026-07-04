package com.smartlife.modules.message.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.message.dto.MessageListItemResponse;
import com.smartlife.modules.message.dto.MessageReadActionResponse;
import com.smartlife.modules.message.dto.SocialMessageSummaryResponse;
import com.smartlife.modules.message.service.MessageService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/social-summary")
    public ApiResponse<SocialMessageSummaryResponse> socialSummary(@CurrentUser AuthenticatedUser authenticatedUser) {
        return ApiResponse.success(messageService.getSocialSummary(authenticatedUser.userId()));
    }

    @GetMapping
    public ApiResponse<List<MessageListItemResponse>> list(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestParam String category,
            @RequestParam(required = false) String subType,
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "20") int pageSize
    ) {
        return ApiResponse.success(messageService.list(authenticatedUser.userId(), category, subType, pageNo, pageSize));
    }

    @PostMapping("/{messageId}/read")
    public ApiResponse<MessageReadActionResponse> markRead(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long messageId
    ) {
        return ApiResponse.success(messageService.markRead(authenticatedUser.userId(), messageId));
    }

    @PostMapping("/read")
    public ApiResponse<Void> markCategoryRead(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestParam String category
    ) {
        messageService.markCategoryRead(authenticatedUser.userId(), category);
        return ApiResponse.success();
    }
}
