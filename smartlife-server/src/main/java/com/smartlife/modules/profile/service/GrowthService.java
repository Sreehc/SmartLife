package com.smartlife.modules.profile.service;

import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import com.smartlife.modules.creator.dto.CreatorProfileRecord;
import com.smartlife.modules.creator.mapper.CreatorMapper;
import com.smartlife.modules.profile.mapper.ProfileMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GrowthService {

    private static final int NOTE_GROWTH = 20;
    private static final int GUIDE_GROWTH = 30;
    private static final int CHECKIN_GROWTH = 15;
    private static final int LIKE_GROWTH = 5;
    private static final int FAVORITE_GROWTH = 8;

    private final ProfileMapper profileMapper;
    private final CreatorMapper creatorMapper;

    public GrowthService(ProfileMapper profileMapper, CreatorMapper creatorMapper) {
        this.profileMapper = profileMapper;
        this.creatorMapper = creatorMapper;
    }

    @Transactional
    public void onPostPublished(Long userId, Long postId, String postType, String status, boolean becamePublished) {
        if ("DRAFT".equals(status)) {
            return;
        }
        if (!"PUBLISHED".equals(status) && !"PENDING_REVIEW".equals(status)) {
            return;
        }
        if (profileMapper.hasGrowthEvent(userId, eventTypeForPost(postType), postId) > 0) {
            return;
        }
        int growthValue = "GUIDE".equals(postType) ? GUIDE_GROWTH : NOTE_GROWTH;
        appendGrowth(userId, eventTypeForPost(postType), growthValue, postId);
        awardPublishBadges(userId, postType);
    }

    @Transactional
    public void onCheckinPublished(Long userId, Long postId, String status) {
        if (!"PUBLISHED".equals(status) && !"PENDING_REVIEW".equals(status)) {
            return;
        }
        if (profileMapper.hasGrowthEvent(userId, "CHECKIN", postId) > 0) {
            return;
        }
        appendGrowth(userId, "CHECKIN", CHECKIN_GROWTH, postId);
        maybeAwardBadge(userId, "打卡达人", profileMapper.countCheckinGrowthEvents(userId) >= 1);
    }

    @Transactional
    public void onContentLiked(Long authorId, Long postId) {
        if (profileMapper.hasGrowthEvent(authorId, "CONTENT_LIKED", postId) > 0) {
            return;
        }
        appendGrowth(authorId, "CONTENT_LIKED", LIKE_GROWTH, postId);
    }

    @Transactional
    public void onContentFavorited(Long authorId, Long postId) {
        if (profileMapper.hasGrowthEvent(authorId, "CONTENT_FAVORITED", postId) > 0) {
            return;
        }
        appendGrowth(authorId, "CONTENT_FAVORITED", FAVORITE_GROWTH, postId);
        maybeAwardBadge(authorId, "高分推荐官", true);
    }

    private void appendGrowth(Long userId, String eventType, int growthValue, Long bizId) {
        creatorMapper.ensureProfile(userId);
        profileMapper.insertGrowthRecord(userId, eventType, growthValue, bizId);
        int totalGrowthValue = profileMapper.sumGrowthValue(userId);
        int level = Math.max(1, (totalGrowthValue / 100) + 1);
        profileMapper.updateCreatorGrowthAndLevel(userId, totalGrowthValue, level);
    }

    private void awardPublishBadges(Long userId, String postType) {
        maybeAwardBadge(userId, "城市探路者", profileMapper.countPublishGrowthEvents(userId) >= 1);
        if ("GUIDE".equals(postType)) {
            maybeAwardBadge(userId, "攻略创作者", true);
        }
    }

    private void maybeAwardBadge(Long userId, String badgeName, boolean condition) {
        if (!condition) {
            return;
        }
        Long badgeId = profileMapper.findBadgeIdByName(badgeName);
        if (badgeId == null) {
            return;
        }
        if (profileMapper.countUserBadge(userId, badgeId) > 0) {
            return;
        }
        profileMapper.awardBadge(userId, badgeId);
    }

    private String eventTypeForPost(String postType) {
        return "GUIDE".equals(postType) ? "PUBLISH_GUIDE" : "PUBLISH_NOTE";
    }
}
