package com.smartlife.modules.content.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.content.dto.CheckinRequest;
import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.content.dto.GuideDetailResponse;
import com.smartlife.modules.content.dto.PlaceMarkRequest;
import com.smartlife.modules.content.dto.PostCommentCreateRequest;
import com.smartlife.modules.content.dto.PostCommentResponse;
import com.smartlife.modules.content.dto.PostDetailResponse;
import com.smartlife.modules.content.dto.PostPublishRequest;
import com.smartlife.modules.content.dto.PostPublishResultResponse;
import com.smartlife.modules.content.dto.PostInteractionStateResponse;
import com.smartlife.modules.content.service.ContentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    @GetMapping("/content/feed")
    public ApiResponse<List<ContentFeedItemResponse>> feed(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) Long districtId,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) String postType,
            @RequestParam(required = false, defaultValue = "1") int pageNo,
            @RequestParam(required = false, defaultValue = "10") int pageSize,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(contentService.getFeed(cityId, districtId, authorId, postType, pageNo, pageSize, authorization));
    }

    @GetMapping("/posts/{postId}")
    public ApiResponse<PostDetailResponse> detail(
            @PathVariable Long postId,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(contentService.getPostDetail(postId, authorization));
    }

    @GetMapping("/guides/{postId}")
    public ApiResponse<GuideDetailResponse> guideDetail(
            @PathVariable Long postId,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(contentService.getGuideDetail(postId, authorization));
    }

    @PostMapping("/posts")
    public ApiResponse<PostPublishResultResponse> create(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @Valid @RequestBody PostPublishRequest request
    ) {
        return ApiResponse.success(contentService.createPost(authenticatedUser.userId(), request));
    }

    @PutMapping("/posts/{postId}")
    public ApiResponse<PostPublishResultResponse> update(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long postId,
            @Valid @RequestBody PostPublishRequest request
    ) {
        return ApiResponse.success(contentService.updatePost(authenticatedUser.userId(), postId, request));
    }

    @PostMapping("/posts/{postId}/like")
    public ApiResponse<PostInteractionStateResponse> like(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long postId
    ) {
        return ApiResponse.success(contentService.toggleLike(authenticatedUser.userId(), postId));
    }

    @PostMapping("/posts/{postId}/favorite")
    public ApiResponse<PostInteractionStateResponse> favorite(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long postId
    ) {
        return ApiResponse.success(contentService.toggleFavorite(authenticatedUser.userId(), postId));
    }

    @PostMapping("/posts/{postId}/comments")
    public ApiResponse<PostCommentResponse> comment(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable Long postId,
            @Valid @RequestBody PostCommentCreateRequest request
    ) {
        return ApiResponse.success(contentService.comment(authenticatedUser.userId(), postId, request));
    }

    @PostMapping("/checkins")
    public ApiResponse<PostPublishResultResponse> checkin(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @Valid @RequestBody CheckinRequest request
    ) {
        return ApiResponse.success(contentService.createCheckin(authenticatedUser.userId(), request));
    }

    @PostMapping("/places/mark")
    public ApiResponse<PostPublishResultResponse> markPlace(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @Valid @RequestBody PlaceMarkRequest request
    ) {
        return ApiResponse.success(contentService.markPlace(authenticatedUser.userId(), request));
    }
}
