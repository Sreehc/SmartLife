package com.smartlife.modules.profile.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import com.smartlife.modules.creator.dto.CreatorProfileRecord;
import com.smartlife.modules.creator.mapper.CreatorMapper;
import com.smartlife.modules.profile.dto.FavoriteMerchantItemResponse;
import com.smartlife.modules.profile.dto.FavoritePostItemResponse;
import com.smartlife.modules.profile.dto.FootprintStatsResponse;
import com.smartlife.modules.profile.dto.ProfileDashboardResponse;
import com.smartlife.modules.profile.dto.ProfileInsightsResponse;
import com.smartlife.modules.profile.dto.ProfileQuickActionResponse;
import com.smartlife.modules.profile.dto.RecentBrowseItemResponse;
import com.smartlife.modules.profile.dto.RecentBrowseRecord;
import com.smartlife.modules.profile.dto.TasteProfileResponse;
import com.smartlife.modules.profile.dto.UserGrowthInfoResponse;
import com.smartlife.modules.profile.dto.UserReviewItemResponse;
import com.smartlife.modules.profile.entity.RecentBrowseEntity;
import com.smartlife.modules.profile.mapper.ProfileMapper;
import com.smartlife.modules.user.dto.UserProfileResponse;
import com.smartlife.modules.user.service.UserService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final ProfileMapper profileMapper;
    private final CreatorMapper creatorMapper;
    private final UserService userService;

    public ProfileService(
            ProfileMapper profileMapper,
            CreatorMapper creatorMapper,
            UserService userService
    ) {
        this.profileMapper = profileMapper;
        this.creatorMapper = creatorMapper;
        this.userService = userService;
    }

    public List<FavoriteMerchantItemResponse> getFavoriteMerchants(Long userId) {
        return profileMapper.findFavoriteMerchants(userId);
    }

    public List<FavoritePostItemResponse> getFavoritePosts(Long userId) {
        return profileMapper.findFavoritePosts(userId);
    }

    public ProfileDashboardResponse getDashboard(Long userId) {
        UserProfileResponse user = userService.getCurrentUser(userId);
        CreatorProfileRecord creator = requireCreatorProfile(userId);
        List<BadgeInfoResponse> badges = creatorMapper.findBadgesByUserId(userId);
        FootprintStatsResponse footprintStats = buildFootprintStats(userId);

        return new ProfileDashboardResponse(
                user,
                creator.level(),
                creator.growthValue(),
                nextLevelValue(creator.level()),
                badges,
                creator.fansCount(),
                creator.followCount(),
                creator.likeReceivedCount(),
                footprintStats,
                creator.tasteProfileSummary(),
                profileMapper.countFavoriteMerchants(userId),
                profileMapper.countFavoritePosts(userId),
                profileMapper.countPendingReviews(userId),
                profileMapper.countRecentBrowse(userId),
                profileMapper.countAvailableCoupons(userId),
                profileMapper.countPublishedContents(userId),
                profileMapper.countPublishedNotes(userId),
                profileMapper.findUserReviews(userId).size(),
                buildQuickActions(userId)
        );
    }

    public ProfileInsightsResponse getInsights(Long userId) {
        FootprintStatsResponse footprintStats = buildFootprintStats(userId);
        CreatorProfileRecord creator = requireCreatorProfile(userId);
        List<RecentBrowseItemResponse> recentBrowse = profileMapper.findRecentBrowse(userId, 8).stream()
                .map(this::toRecentBrowseItem)
                .toList();

        return new ProfileInsightsResponse(
                footprintStats,
                buildTasteProfile(creator),
                profileMapper.countCheckins(userId),
                recentBrowse,
                profileMapper.countPendingReviews(userId)
        );
    }

    public UserGrowthInfoResponse getGrowth(Long userId) {
        CreatorProfileRecord creator = requireCreatorProfile(userId);
        int nextLevelValue = nextLevelValue(creator.level());
        double progress = nextLevelValue <= 0 ? 1 : Math.min(1D, creator.growthValue() / (double) nextLevelValue);
        return new UserGrowthInfoResponse(
                creator.level(),
                creator.growthValue(),
                nextLevelValue,
                progress,
                creatorMapper.findBadgesByUserId(userId),
                profileMapper.findGrowthRecords(userId, 20),
                List.of(
                        "发布内容可获得成长值",
                        "发布攻略可获得更多成长值",
                        "完成打卡可累计成长值",
                        "内容被点赞和收藏后作者可获得成长值"
                )
        );
    }

    public List<UserReviewItemResponse> getMyReviews(Long userId) {
        return profileMapper.findUserReviews(userId).stream()
                .map(record -> new UserReviewItemResponse(
                        record.reviewId(),
                        record.orderId(),
                        record.merchantId(),
                        record.merchantName(),
                        record.score(),
                        record.content(),
                        record.likeCount(),
                        record.createdAt()
                ))
                .toList();
    }

    @Transactional
    public void recordBrowse(Long userId, String targetType, Long targetId, Long merchantId, String cover, String title) {
        if (userId == null || targetType == null || targetId == null) {
            return;
        }
        RecentBrowseEntity entity = new RecentBrowseEntity();
        entity.setUserId(userId);
        entity.setTargetType(targetType.toUpperCase(Locale.ROOT));
        entity.setTargetId(targetId);
        entity.setMerchantId(merchantId);
        entity.setCover(cover);
        entity.setTitle(title);
        entity.setBrowsedAt(LocalDateTime.now());
        profileMapper.upsertRecentBrowse(entity);
    }

    private FootprintStatsResponse buildFootprintStats(Long userId) {
        int checkinCount = profileMapper.countCheckins(userId);
        int cityCount = Math.max(profileMapper.countDistinctBrowsedCities(userId), 1);
        return new FootprintStatsResponse(1, cityCount, checkinCount);
    }

    private TasteProfileResponse buildTasteProfile(CreatorProfileRecord creator) {
        int mealCount = profileMapper.countFavoriteMerchants(creator.userId()) + profileMapper.findUserReviews(creator.userId()).size();
        int categoryUnlockedCount = Math.max(1, Math.min(8, creator.followCount() + 2));
        return new TasteProfileResponse(mealCount, categoryUnlockedCount, creator.tasteProfileSummary());
    }

    private RecentBrowseItemResponse toRecentBrowseItem(RecentBrowseRecord record) {
        return new RecentBrowseItemResponse(
                record.id(),
                record.targetType(),
                record.targetId(),
                record.merchantId(),
                record.cover(),
                record.title(),
                record.browsedAt()
        );
    }

    private CreatorProfileRecord requireCreatorProfile(Long userId) {
        CreatorProfileRecord profile = creatorMapper.findProfileByUserId(userId);
        if (profile == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户资料不存在");
        }
        return profile;
    }

    private int nextLevelValue(int level) {
        return Math.max(level, 1) * 100;
    }

    private List<ProfileQuickActionResponse> buildQuickActions(Long userId) {
        return List.of(
                new ProfileQuickActionResponse("orders", "订单", "单", "/orders", 0),
                new ProfileQuickActionResponse("favorites", "收藏", "藏", "/profile/favorites", profileMapper.countFavoriteMerchants(userId) + profileMapper.countFavoritePosts(userId)),
                new ProfileQuickActionResponse("pending-reviews", "待评价", "评", "/profile/pending-reviews", profileMapper.countPendingReviews(userId)),
                new ProfileQuickActionResponse("recent-browse", "最近浏览", "逛", "/profile/recent-browse", profileMapper.countRecentBrowse(userId)),
                new ProfileQuickActionResponse("coupons", "卡券", "券", "/profile/coupons", profileMapper.countAvailableCoupons(userId))
        );
    }
}
