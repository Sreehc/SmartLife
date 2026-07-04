package com.smartlife.modules.content.service;

import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.content.dto.ContentFeedRecord;
import com.smartlife.modules.content.dto.PostAuthorResponse;
import com.smartlife.modules.content.dto.PostInteractionStateResponse;
import com.smartlife.modules.content.dto.RelatedMerchantSummaryResponse;
import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import com.smartlife.modules.creator.mapper.CreatorMapper;
import com.smartlife.modules.content.mapper.ContentMapper;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ContentAssembler {

    private final ContentMapper contentMapper;
    private final CreatorMapper creatorMapper;

    public ContentAssembler(ContentMapper contentMapper, CreatorMapper creatorMapper) {
        this.contentMapper = contentMapper;
        this.creatorMapper = creatorMapper;
    }

    public ContentFeedItemResponse toFeedItem(ContentFeedRecord record, Long viewerUserId) {
        return new ContentFeedItemResponse(
                record.id(),
                record.postType(),
                record.title(),
                record.cover(),
                new PostAuthorResponse(
                        record.authorId(),
                        record.authorName(),
                        record.authorAvatar(),
                        record.authorBio(),
                        record.authorLevel(),
                        record.authorGrowthValue(),
                        creatorMapper.findBadgesByUserId(record.authorId()),
                        null,
                        null
                ),
                record.likeCount(),
                record.favoriteCount(),
                record.commentCount(),
                record.merchantId() == null ? null : new RelatedMerchantSummaryResponse(record.merchantId(), record.merchantName()),
                buildInteraction(record.id(), record.authorId(), viewerUserId)
        );
    }

    public List<ContentFeedItemResponse> loadContentItemsByIds(List<Long> postIds, Long viewerUserId) {
        if (postIds == null || postIds.isEmpty()) {
            return List.of();
        }
        return postIds.stream()
                .map(contentMapper::findDetailById)
                .filter(java.util.Objects::nonNull)
                .map(detail -> new ContentFeedRecord(
                        detail.id(),
                        detail.postType(),
                        detail.title(),
                        contentMapper.findMediaByPostId(detail.id()).stream()
                                .findFirst()
                                .map(item -> item.getCoverUrl() != null ? item.getCoverUrl() : item.getMediaUrl())
                                .orElse(""),
                        detail.authorId(),
                        detail.authorName(),
                        detail.authorAvatar(),
                        detail.authorBio(),
                        detail.authorLevel(),
                        detail.authorGrowthValue(),
                        detail.likeCount(),
                        detail.favoriteCount(),
                        detail.commentCount(),
                        detail.cityId(),
                        detail.districtId(),
                        detail.status(),
                        detail.publishedAt(),
                        contentMapper.findMerchantIdsByPostId(detail.id()).stream().findFirst().orElse(null),
                        null
                ))
                .map(record -> toFeedItem(record, viewerUserId))
                .toList();
    }

    public PostInteractionStateResponse buildInteraction(Long postId, Long authorId, Long viewerUserId) {
        if (viewerUserId == null) {
            return new PostInteractionStateResponse(false, false, false);
        }
        boolean liked = contentMapper.hasUserLiked(postId, viewerUserId) > 0;
        boolean favorited = contentMapper.hasUserFavorited(postId, viewerUserId) > 0;
        boolean followedAuthor = contentMapper.hasUserFollowedAuthor(authorId, viewerUserId) > 0;
        return new PostInteractionStateResponse(liked, favorited, followedAuthor);
    }
}
