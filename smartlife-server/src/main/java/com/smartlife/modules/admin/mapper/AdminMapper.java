package com.smartlife.modules.admin.mapper;

import com.smartlife.modules.admin.dto.AdminCouponItemResponse;
import com.smartlife.modules.admin.dto.AdminPostReviewItemResponse;
import com.smartlife.modules.admin.dto.AdminRankingConfigItemResponse;
import com.smartlife.modules.admin.dto.AdminReviewAuditItemResponse;
import com.smartlife.modules.admin.dto.AdminUserItemResponse;
import com.smartlife.modules.admin.entity.AdminChatConfigEntity;
import com.smartlife.modules.admin.entity.AdminGrowthConfigEntity;
import com.smartlife.modules.admin.entity.AdminOperatorEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface AdminMapper {

    AdminOperatorEntity findActiveAdminByUserId(@Param("userId") Long userId);

    List<AdminUserItemResponse> findUsers();

    List<AdminCouponItemResponse> findCoupons();

    int updateCouponStatus(@Param("couponId") Long couponId, @Param("status") String status);

    List<AdminReviewAuditItemResponse> findReviews();

    int updateReviewStatus(@Param("reviewId") Long reviewId, @Param("status") String status);

    List<AdminPostReviewItemResponse> findPostsForAudit();

    int updatePostStatus(@Param("postId") Long postId, @Param("status") String status);

    List<AdminRankingConfigItemResponse> findRankings();

    int updateRanking(
            @Param("boardId") Long boardId,
            @Param("title") String title,
            @Param("summary") String summary,
            @Param("status") String status
    );

    AdminGrowthConfigEntity findGrowthConfig();

    int updateGrowthConfig(AdminGrowthConfigEntity entity);

    AdminChatConfigEntity findChatConfig();

    int updateChatConfig(AdminChatConfigEntity entity);
}
