package com.smartlife.modules.content.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.infrastructure.security.OptionalAuthenticatedUserResolver;
import com.smartlife.modules.content.dto.CheckinRequest;
import com.smartlife.modules.content.dto.ContentCommentRecord;
import com.smartlife.modules.content.dto.ContentDetailRecord;
import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.content.dto.ContentFeedRecord;
import com.smartlife.modules.content.dto.GuideDetailResponse;
import com.smartlife.modules.content.dto.PlaceMarkRequest;
import com.smartlife.modules.content.dto.PostAuthorResponse;
import com.smartlife.modules.content.dto.PostCommentCreateRequest;
import com.smartlife.modules.content.dto.PostCommentResponse;
import com.smartlife.modules.content.dto.PostDetailResponse;
import com.smartlife.modules.content.dto.PostInteractionStateResponse;
import com.smartlife.modules.content.dto.PostMediaRequest;
import com.smartlife.modules.content.dto.PostMediaResponse;
import com.smartlife.modules.content.dto.PostPublishRequest;
import com.smartlife.modules.content.dto.PostPublishResultResponse;
import com.smartlife.modules.content.dto.RelatedMerchantSummaryResponse;
import com.smartlife.modules.content.entity.PostCommentEntity;
import com.smartlife.modules.content.entity.PostEntity;
import com.smartlife.modules.content.entity.PostFavoriteEntity;
import com.smartlife.modules.content.entity.PostLikeEntity;
import com.smartlife.modules.content.entity.PostMediaEntity;
import com.smartlife.modules.content.entity.PostMerchantRelationEntity;
import com.smartlife.modules.content.entity.PostTopicRelationEntity;
import com.smartlife.modules.content.mapper.ContentMapper;
import com.smartlife.modules.creator.mapper.CreatorMapper;
import com.smartlife.modules.home.dto.RankingCardResponse;
import com.smartlife.modules.profile.service.GrowthService;
import com.smartlife.modules.profile.service.ProfileService;
import com.smartlife.modules.ranking.service.RankingService;
import com.smartlife.modules.user.entity.UserEntity;
import com.smartlife.modules.user.mapper.UserMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_PENDING_REVIEW = "PENDING_REVIEW";
    private static final String STATUS_PUBLISHED = "PUBLISHED";

    private final ContentMapper contentMapper;
    private final UserMapper userMapper;
    private final CreatorMapper creatorMapper;
    private final RankingService rankingService;
    private final ContentAssembler contentAssembler;
    private final OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver;
    private final ProfileService profileService;
    private final GrowthService growthService;

    public ContentService(
            ContentMapper contentMapper,
            UserMapper userMapper,
            CreatorMapper creatorMapper,
            RankingService rankingService,
            ContentAssembler contentAssembler,
            OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver,
            ProfileService profileService,
            GrowthService growthService
    ) {
        this.contentMapper = contentMapper;
        this.userMapper = userMapper;
        this.creatorMapper = creatorMapper;
        this.rankingService = rankingService;
        this.contentAssembler = contentAssembler;
        this.optionalAuthenticatedUserResolver = optionalAuthenticatedUserResolver;
        this.profileService = profileService;
        this.growthService = growthService;
    }

    public List<ContentFeedItemResponse> getFeed(
            Long cityId,
            Long districtId,
            Long authorId,
            String postType,
            int pageNo,
            int pageSize,
            String authorizationHeader
    ) {
        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        return contentMapper.findPublishedFeed(cityId, districtId, authorId, postType, (pageNo - 1) * pageSize, pageSize).stream()
                .map(record -> contentAssembler.toFeedItem(record, viewerUserId))
                .toList();
    }

    public PostDetailResponse getPostDetail(Long postId, String authorizationHeader) {
        ContentDetailRecord detail = requirePublishedDetail(postId);
        if ("GUIDE".equals(detail.postType())) {
            throw new BusinessException(ErrorCode.CONFLICT, "该内容请使用攻略详情接口访问");
        }
        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        PostDetailResponse response = buildPostDetail(detail, viewerUserId);
        if (viewerUserId != null) {
            String cover = response.mediaList().isEmpty() ? null : firstCover(response.mediaList());
            profileService.recordBrowse(viewerUserId, "POST", response.id(), firstMerchantId(response.relatedMerchants()), cover, response.title());
        }
        return response;
    }

    public GuideDetailResponse getGuideDetail(Long postId, String authorizationHeader) {
        ContentDetailRecord detail = requirePublishedDetail(postId);
        if (!"GUIDE".equals(detail.postType())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "攻略不存在");
        }

        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        PostDetailResponse postDetail = buildPostDetail(detail, viewerUserId);
        List<String> topicNames = contentMapper.findTopicsByPostId(postId);
        List<Long> rankingIds = contentMapper.findPublishedRankingIdsByAuthorId(detail.authorId());
        List<RankingCardResponse> rankingRefs = rankingService.findCardsByIds(rankingIds);
        if (viewerUserId != null) {
            String cover = postDetail.mediaList().isEmpty() ? null : firstCover(postDetail.mediaList());
            profileService.recordBrowse(viewerUserId, "GUIDE", postDetail.id(), firstMerchantId(postDetail.relatedMerchants()), cover, postDetail.title());
        }

        return new GuideDetailResponse(
                postDetail.id(),
                postDetail.postType(),
                postDetail.title(),
                postDetail.content(),
                postDetail.mediaList(),
                postDetail.author(),
                postDetail.topics(),
                postDetail.relatedMerchants(),
                postDetail.interaction(),
                postDetail.likeCount(),
                postDetail.favoriteCount(),
                postDetail.commentCount(),
                postDetail.publishedAt(),
                postDetail.comments(),
                postDetail.relatedContents(),
                topicNames,
                topicNames.isEmpty() ? "围绕当前城市高热商圈与真实体验整理的实用攻略。" : "围绕 " + String.join(" / ", topicNames) + " 的实用攻略整理。",
                postDetail.relatedMerchants(),
                rankingRefs
        );
    }

    @Transactional
    public PostPublishResultResponse createPost(Long userId, PostPublishRequest request) {
        UserEntity user = requireUser(userId);
        PostEntity entity = toPostEntity(user.getId(), request, null);
        contentMapper.insertPost(entity);
        replaceRelations(entity.getId(), request.mediaList(), request.topicIds(), request.merchantIds(), "PRIMARY");
        growthService.onPostPublished(userId, entity.getId(), entity.getPostType(), entity.getStatus(), false);
        return new PostPublishResultResponse(entity.getId(), entity.getStatus());
    }

    @Transactional
    public PostPublishResultResponse updatePost(Long userId, Long postId, PostPublishRequest request) {
        ContentDetailRecord detail = contentMapper.findDetailById(postId);
        if (detail == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "内容不存在");
        }
        if (!Objects.equals(detail.authorId(), userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "仅作者可编辑内容");
        }
        if (!STATUS_DRAFT.equals(detail.status()) && !STATUS_PENDING_REVIEW.equals(detail.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "仅草稿或待审核内容支持编辑");
        }

        PostEntity entity = toPostEntity(userId, request, postId);
        boolean becamePublished = !STATUS_PUBLISHED.equals(detail.status()) && STATUS_PUBLISHED.equals(entity.getStatus());
        contentMapper.updatePost(entity);
        replaceRelations(postId, request.mediaList(), request.topicIds(), request.merchantIds(), "PRIMARY");
        growthService.onPostPublished(userId, postId, entity.getPostType(), entity.getStatus(), becamePublished);
        return new PostPublishResultResponse(postId, entity.getStatus());
    }

    @Transactional
    public PostInteractionStateResponse toggleLike(Long userId, Long postId) {
        ContentDetailRecord detail = requirePublishedDetail(postId);
        PostLikeEntity existing = contentMapper.findLike(postId, userId);
        if (existing == null) {
            PostLikeEntity entity = new PostLikeEntity();
            entity.setPostId(postId);
            entity.setUserId(userId);
            contentMapper.insertLike(entity);
            contentMapper.updateLikeCount(postId, 1);
            creatorMapper.updateLikeReceivedCount(detail.authorId(), 1);
            growthService.onContentLiked(detail.authorId(), postId);
            return new PostInteractionStateResponse(true, contentMapper.hasUserFavorited(postId, userId) > 0, contentMapper.hasUserFollowedAuthor(detail.authorId(), userId) > 0);
        }

        contentMapper.deleteLike(existing.getId());
        contentMapper.updateLikeCount(postId, -1);
        creatorMapper.updateLikeReceivedCount(detail.authorId(), -1);
        return new PostInteractionStateResponse(false, contentMapper.hasUserFavorited(postId, userId) > 0, contentMapper.hasUserFollowedAuthor(detail.authorId(), userId) > 0);
    }

    @Transactional
    public PostInteractionStateResponse toggleFavorite(Long userId, Long postId) {
        ContentDetailRecord detail = requirePublishedDetail(postId);
        PostFavoriteEntity existing = contentMapper.findFavorite(postId, userId);
        if (existing == null) {
            PostFavoriteEntity entity = new PostFavoriteEntity();
            entity.setPostId(postId);
            entity.setUserId(userId);
            contentMapper.insertFavorite(entity);
            contentMapper.updateFavoriteCount(postId, 1);
            growthService.onContentFavorited(detail.authorId(), postId);
            return new PostInteractionStateResponse(contentMapper.hasUserLiked(postId, userId) > 0, true, contentMapper.hasUserFollowedAuthor(detail.authorId(), userId) > 0);
        }

        contentMapper.deleteFavorite(existing.getId());
        contentMapper.updateFavoriteCount(postId, -1);
        return new PostInteractionStateResponse(contentMapper.hasUserLiked(postId, userId) > 0, false, contentMapper.hasUserFollowedAuthor(detail.authorId(), userId) > 0);
    }

    @Transactional
    public PostCommentResponse comment(Long userId, Long postId, PostCommentCreateRequest request) {
        requirePublishedDetail(postId);
        PostCommentEntity entity = new PostCommentEntity();
        entity.setPostId(postId);
        entity.setUserId(userId);
        entity.setContent(request.content().trim());
        entity.setStatus(STATUS_PUBLISHED);
        contentMapper.insertComment(entity);
        contentMapper.updateCommentCount(postId, 1);

        UserEntity user = requireUser(userId);
        return new PostCommentResponse(entity.getId(), userId, user.getNickname(), user.getAvatar(), entity.getContent(), LocalDateTime.now().toString().replace('T', ' '));
    }

    @Transactional
    public PostPublishResultResponse createCheckin(Long userId, CheckinRequest request) {
        PostPublishRequest publishRequest = new PostPublishRequest(
                "NOTE",
                "打卡 " + request.merchantId(),
                request.content(),
                request.cityId(),
                request.districtId(),
                STATUS_PENDING_REVIEW,
                request.mediaList(),
                List.of(request.merchantId()),
                List.of(),
                "CHECKIN"
        );
        PostEntity entity = toPostEntity(userId, publishRequest, null);
        contentMapper.insertPost(entity);
        replaceRelations(entity.getId(), publishRequest.mediaList(), publishRequest.topicIds(), publishRequest.merchantIds(), "CHECKIN");
        growthService.onCheckinPublished(userId, entity.getId(), entity.getStatus());
        return new PostPublishResultResponse(entity.getId(), entity.getStatus());
    }

    @Transactional
    public PostPublishResultResponse markPlace(Long userId, PlaceMarkRequest request) {
        PostPublishRequest publishRequest = new PostPublishRequest(
                "NOTE",
                request.title(),
                request.content(),
                request.cityId(),
                request.districtId(),
                STATUS_PENDING_REVIEW,
                request.mediaList(),
                List.of(request.merchantId()),
                List.of(),
                "PLACE_MARK"
        );
        PostEntity entity = toPostEntity(userId, publishRequest, null);
        contentMapper.insertPost(entity);
        replaceRelations(entity.getId(), publishRequest.mediaList(), publishRequest.topicIds(), publishRequest.merchantIds(), "PLACE_MARK");
        return new PostPublishResultResponse(entity.getId(), entity.getStatus());
    }

    private PostDetailResponse buildPostDetail(ContentDetailRecord detail, Long viewerUserId) {
        List<PostMediaResponse> mediaList = contentMapper.findMediaByPostId(detail.id()).stream()
                .map(item -> new PostMediaResponse(item.getMediaType(), item.getMediaUrl(), item.getCoverUrl()))
                .toList();
        List<String> topics = contentMapper.findTopicsByPostId(detail.id());
        List<RelatedMerchantSummaryResponse> merchants = buildRelatedMerchants(detail.id());
        List<PostCommentResponse> comments = contentMapper.findCommentsByPostId(detail.id()).stream()
                .map(this::toCommentResponse)
                .toList();
        List<ContentFeedItemResponse> relatedContents = contentMapper.findRelatedPostsByCityId(detail.cityId(), detail.id(), 4).stream()
                .map(record -> contentAssembler.toFeedItem(record, viewerUserId))
                .toList();
        PostInteractionStateResponse interaction = contentAssembler.buildInteraction(detail.id(), detail.authorId(), viewerUserId);
        PostAuthorResponse author = new PostAuthorResponse(
                detail.authorId(),
                detail.authorName(),
                detail.authorAvatar(),
                detail.authorBio(),
                detail.authorLevel(),
                detail.authorGrowthValue(),
                creatorMapper.findBadgesByUserId(detail.authorId()),
                contentMapper.countInteractionsByAuthorId(detail.authorId()).fansCount(),
                contentMapper.countInteractionsByAuthorId(detail.authorId()).followCount()
        );

        return new PostDetailResponse(
                detail.id(),
                detail.postType(),
                detail.title(),
                detail.content(),
                mediaList,
                author,
                topics,
                merchants,
                interaction,
                detail.likeCount(),
                detail.favoriteCount(),
                detail.commentCount(),
                detail.publishedAt(),
                comments,
                relatedContents
        );
    }

    private ContentDetailRecord requirePublishedDetail(Long postId) {
        ContentDetailRecord detail = contentMapper.findDetailById(postId);
        if (detail == null || !STATUS_PUBLISHED.equals(detail.status())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "内容不存在");
        }
        return detail;
    }

    private UserEntity requireUser(Long userId) {
        UserEntity user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private PostEntity toPostEntity(Long userId, PostPublishRequest request, Long postId) {
        PostEntity entity = new PostEntity();
        entity.setId(postId);
        entity.setAuthorId(userId);
        entity.setPostType(request.postType());
        entity.setTitle(request.title().trim());
        entity.setContent(request.content().trim());
        entity.setCityId(request.cityId());
        entity.setDistrictId(request.districtId());
        entity.setStatus(resolveStatus(request.status()));
        entity.setLikeCount(0);
        entity.setFavoriteCount(0);
        entity.setCommentCount(0);
        entity.setShareCount(0);
        entity.setPublishedAt(STATUS_PENDING_REVIEW.equals(entity.getStatus()) || STATUS_PUBLISHED.equals(entity.getStatus()) ? LocalDateTime.now() : null);
        return entity;
    }

    private String resolveStatus(String requestedStatus) {
        if (requestedStatus == null || requestedStatus.isBlank()) {
            return STATUS_DRAFT;
        }
        if (STATUS_DRAFT.equals(requestedStatus) || STATUS_PENDING_REVIEW.equals(requestedStatus)) {
            return requestedStatus;
        }
        throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "仅支持保存草稿或提交审核");
    }

    private void replaceRelations(
            Long postId,
            List<PostMediaRequest> mediaList,
            List<Long> topicIds,
            List<Long> merchantIds,
            String merchantRelationType
    ) {
        contentMapper.deleteMediaByPostId(postId);
        if (mediaList != null && !mediaList.isEmpty()) {
            List<PostMediaEntity> items = new ArrayList<>();
            for (int index = 0; index < mediaList.size(); index++) {
                PostMediaRequest media = mediaList.get(index);
                PostMediaEntity entity = new PostMediaEntity();
                entity.setPostId(postId);
                entity.setMediaType(media.mediaType());
                entity.setMediaUrl(media.mediaUrl());
                entity.setCoverUrl(media.coverUrl());
                entity.setSortOrder(index + 1);
                items.add(entity);
            }
            contentMapper.insertMediaBatch(items);
        }

        contentMapper.deleteTopicRelationsByPostId(postId);
        if (topicIds != null && !topicIds.isEmpty()) {
            List<PostTopicRelationEntity> items = topicIds.stream()
                    .distinct()
                    .map(topicId -> {
                        PostTopicRelationEntity entity = new PostTopicRelationEntity();
                        entity.setPostId(postId);
                        entity.setTopicId(topicId);
                        return entity;
                    })
                    .toList();
            contentMapper.insertTopicRelations(items);
        }

        contentMapper.deleteMerchantRelationsByPostId(postId);
        if (merchantIds != null && !merchantIds.isEmpty()) {
            List<PostMerchantRelationEntity> items = merchantIds.stream()
                    .distinct()
                    .map(merchantId -> {
                        PostMerchantRelationEntity entity = new PostMerchantRelationEntity();
                        entity.setPostId(postId);
                        entity.setMerchantId(merchantId);
                        entity.setRelationType(merchantRelationType);
                        return entity;
                    })
                    .toList();
            contentMapper.insertMerchantRelations(items);
        }
    }

    private List<RelatedMerchantSummaryResponse> buildRelatedMerchants(Long postId) {
        return contentMapper.findMerchantIdsByPostId(postId).stream()
                .distinct()
                .map(merchantId -> new RelatedMerchantSummaryResponse(merchantId, null))
                .toList();
    }

    private PostCommentResponse toCommentResponse(ContentCommentRecord record) {
        return new PostCommentResponse(
                record.id(),
                record.userId(),
                record.userNickname(),
                record.userAvatar(),
                record.content(),
                record.createdAt()
        );
    }

    private String firstCover(List<PostMediaResponse> mediaList) {
        PostMediaResponse first = mediaList.get(0);
        return first.coverUrl() != null && !first.coverUrl().isBlank() ? first.coverUrl() : first.mediaUrl();
    }

    private Long firstMerchantId(List<RelatedMerchantSummaryResponse> merchants) {
        return merchants.isEmpty() ? null : merchants.get(0).id();
    }
}
