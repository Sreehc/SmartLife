package com.smartlife.modules.creator.mapper;

import com.smartlife.modules.creator.dto.BadgeInfoResponse;
import com.smartlife.modules.creator.dto.CreatorNetworkItemResponse;
import com.smartlife.modules.creator.dto.CreatorProfileRecord;
import com.smartlife.modules.creator.entity.UserFollowEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CreatorMapper {

    CreatorProfileRecord findProfileByUserId(@Param("userId") Long userId);

    List<BadgeInfoResponse> findBadgesByUserId(@Param("userId") Long userId);

    UserFollowEntity findFollow(@Param("userId") Long userId, @Param("followedUserId") Long followedUserId);

    int insertFollow(UserFollowEntity entity);

    int deleteFollow(@Param("id") Long id);

    int updateFansCount(@Param("userId") Long userId, @Param("delta") int delta);

    int updateFollowCount(@Param("userId") Long userId, @Param("delta") int delta);

    int updateLikeReceivedCount(@Param("userId") Long userId, @Param("delta") int delta);

    int ensureProfile(@Param("userId") Long userId);

    List<CreatorNetworkItemResponse> findFollows(
            @Param("userId") Long userId,
            @Param("viewerUserId") Long viewerUserId
    );

    List<CreatorNetworkItemResponse> findFans(
            @Param("userId") Long userId,
            @Param("viewerUserId") Long viewerUserId
    );
}
