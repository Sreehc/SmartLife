package com.smartlife.modules.chat.service;

import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.content.service.ContentService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ContentToolServer {

    private final ContentService contentService;

    public ContentToolServer(ContentService contentService) {
        this.contentService = contentService;
    }

    public ToolExecutionResult searchPosts(ToolExecutionRequest request) {
        Long merchantId = request.context() == null ? null : request.context().merchantId();
        if (merchantId == null) {
            throw new IllegalArgumentException("merchantId is required");
        }
        List<ContentFeedItemResponse> feed = contentService.getFeed(null, null, null, null, 1, 6, null);
        List<ContentFeedItemResponse> related = feed.stream()
                .filter(item -> item.relatedMerchant() != null && merchantId.equals(item.relatedMerchant().id()))
                .limit(3)
                .toList();
        if (related.isEmpty()) {
            return new ToolExecutionResult(
                    "search_posts",
                    "当前暂时没有找到和这家店强相关的公开内容，你可以稍后再试，或先查看评论和榜单。",
                    "TEXT",
                    List.of(),
                    Map.of("merchantId", merchantId, "count", 0),
                    false,
                    null
            );
        }
        List<ChatCardPayload> cards = related.stream()
                .map(item -> new ChatCardPayload("CONTENT", Map.of(
                        "postId", item.id(),
                        "postType", item.postType(),
                        "title", item.title(),
                        "authorName", item.author().nickname(),
                        "cover", item.cover()
                )))
                .toList();
        String content = "我找到了几篇和这家店相关的内容，优先展示图文、攻略和短视频中讨论度更高的内容。";
        return new ToolExecutionResult(
                "search_posts",
                content,
                "TEXT_WITH_CARD",
                cards,
                Map.of("merchantId", merchantId, "count", related.size()),
                false,
                null
        );
    }

    public ToolExecutionResult getGuideSummary(ToolExecutionRequest request) {
        Object postIdRaw = request.arguments() == null ? null : request.arguments().get("postId");
        if (!(postIdRaw instanceof Number number)) {
            throw new IllegalArgumentException("postId is required");
        }
        var guide = contentService.getGuideDetail(number.longValue(), null);
        String content = guide.recommendedReason() + " 适合场景包括 " + String.join("、", guide.sceneTags()) + "。";
        return new ToolExecutionResult(
                "get_guide_summary",
                content,
                "TEXT",
                List.of(),
                Map.of("postId", guide.id(), "sceneTags", guide.sceneTags(), "recommendedReason", guide.recommendedReason()),
                false,
                null
        );
    }
}
