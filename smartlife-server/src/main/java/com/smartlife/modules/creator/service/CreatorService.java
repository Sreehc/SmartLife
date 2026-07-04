package com.smartlife.modules.creator.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.infrastructure.security.OptionalAuthenticatedUserResolver;
import com.smartlife.modules.content.service.ContentAssembler;
import com.smartlife.modules.content.mapper.ContentMapper;
import com.smartlife.modules.creator.dto.CreatorNetworkItemResponse;
import com.smartlife.modules.creator.dto.CreatorProfileDetailResponse;
import com.smartlife.modules.creator.dto.CreatorProfileRecord;
import com.smartlife.modules.creator.dto.FollowActionResponse;
import com.smartlife.modules.creator.entity.UserFollowEntity;
import com.smartlife.modules.creator.mapper.CreatorMapper;
import com.smartlife.modules.ranking.service.RankingService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreatorService {

    private final CreatorMapper creatorMapper;
    private final ContentMapper contentMapper;
    private final ContentAssembler contentAssembler;
    private final RankingService rankingService;
    private final OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver;

    public CreatorService(
            CreatorMapper creatorMapper,
            ContentMapper contentMapper,
            ContentAssembler contentAssembler,
            RankingService rankingService,
            OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver
    ) {
        this.creatorMapper = creatorMapper;
        this.contentMapper = contentMapper;
        this.contentAssembler = contentAssembler;
        this.rankingService = rankingService;
        this.optionalAuthenticatedUserResolver = optionalAuthenticatedUserResolver;
    }

    @Transactional
    public FollowActionResponse toggleFollow(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new BusinessException(ErrorCode.CONFLICT, "不能关注自己");
        }
        CreatorProfileRecord target = creatorMapper.findProfileByUserId(targetUserId);
        if (target == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "达人不存在");
        }

        UserFollowEntity existing = creatorMapper.findFollow(userId, targetUserId);
        if (existing == null) {
            UserFollowEntity entity = new UserFollowEntity();
            entity.setUserId(userId);
            entity.setFollowedUserId(targetUserId);
            creatorMapper.insertFollow(entity);
            creatorMapper.updateFollowCount(userId, 1);
            creatorMapper.updateFansCount(targetUserId, 1);
            return new FollowActionResponse(true);
        }

        creatorMapper.deleteFollow(existing.getId());
        creatorMapper.updateFollowCount(userId, -1);
        creatorMapper.updateFansCount(targetUserId, -1);
        return new FollowActionResponse(false);
    }

    public CreatorProfileDetailResponse getProfile(Long userId, String authorizationHeader) {
        CreatorProfileRecord profile = creatorMapper.findProfileByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "达人不存在");
        }

        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        boolean isFollowing = viewerUserId != null && creatorMapper.findFollow(viewerUserId, userId) != null;
        return new CreatorProfileDetailResponse(
                profile.userId(),
                profile.nickname(),
                profile.avatar(),
                profile.bio(),
                profile.backgroundImage(),
                profile.level(),
                profile.growthValue(),
                profile.fansCount(),
                profile.followCount(),
                profile.likeReceivedCount(),
                profile.tasteProfileSummary(),
                creatorMapper.findBadgesByUserId(userId),
                contentMapper.findPostsByAuthorId(userId, "PUBLISHED", 6).stream()
                        .map(record -> contentAssembler.toFeedItem(record, viewerUserId))
                        .toList(),
                contentMapper.findGuidesByAuthorId(userId, "PUBLISHED", 4).stream()
                        .map(record -> contentAssembler.toFeedItem(record, viewerUserId))
                        .toList(),
                rankingService.findCardsByIds(contentMapper.findPublishedRankingIdsByAuthorId(userId)),
                isFollowing
        );
    }

    public List<CreatorNetworkItemResponse> getFollows(Long userId, String authorizationHeader) {
        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        return creatorMapper.findFollows(userId, viewerUserId);
    }

    public List<CreatorNetworkItemResponse> getFans(Long userId, String authorizationHeader) {
        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        return creatorMapper.findFans(userId, viewerUserId);
    }
}
