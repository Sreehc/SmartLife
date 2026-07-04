package com.smartlife.modules.profile.mapper;

import com.smartlife.modules.profile.dto.FavoriteMerchantItemResponse;
import com.smartlife.modules.profile.dto.FavoritePostItemResponse;
import com.smartlife.modules.profile.dto.GrowthRecordItemResponse;
import com.smartlife.modules.profile.dto.RecentBrowseRecord;
import com.smartlife.modules.profile.dto.UserReviewRecord;
import com.smartlife.modules.profile.entity.RecentBrowseEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProfileMapper {

    List<FavoriteMerchantItemResponse> findFavoriteMerchants(@Param("userId") Long userId);

    List<FavoritePostItemResponse> findFavoritePosts(@Param("userId") Long userId);

    int countFavoriteMerchants(@Param("userId") Long userId);

    int countFavoritePosts(@Param("userId") Long userId);

    int countPendingReviews(@Param("userId") Long userId);

    int countAvailableCoupons(@Param("userId") Long userId);

    int countPublishedContents(@Param("userId") Long userId);

    int countPublishedNotes(@Param("userId") Long userId);

    int countCheckins(@Param("userId") Long userId);

    int countDistinctBrowsedCities(@Param("userId") Long userId);

    int countRecentBrowse(@Param("userId") Long userId);

    List<RecentBrowseRecord> findRecentBrowse(@Param("userId") Long userId, @Param("limit") int limit);

    int upsertRecentBrowse(RecentBrowseEntity entity);

    List<UserReviewRecord> findUserReviews(@Param("userId") Long userId);

    List<GrowthRecordItemResponse> findGrowthRecords(@Param("userId") Long userId, @Param("limit") int limit);

    int hasGrowthEvent(
            @Param("userId") Long userId,
            @Param("eventType") String eventType,
            @Param("bizId") Long bizId
    );

    int insertGrowthRecord(
            @Param("userId") Long userId,
            @Param("eventType") String eventType,
            @Param("growthValue") int growthValue,
            @Param("bizId") Long bizId
    );

    int sumGrowthValue(@Param("userId") Long userId);

    int updateCreatorGrowthAndLevel(
            @Param("userId") Long userId,
            @Param("growthValue") int growthValue,
            @Param("level") int level
    );

    int countUserBadge(@Param("userId") Long userId, @Param("badgeId") Long badgeId);

    Long findBadgeIdByName(@Param("name") String name);

    int awardBadge(@Param("userId") Long userId, @Param("badgeId") Long badgeId);

    int countPublishGrowthEvents(@Param("userId") Long userId);

    int countCheckinGrowthEvents(@Param("userId") Long userId);
}
