package com.smartlife.modules.merchantadmin.mapper;

import com.smartlife.modules.merchantadmin.dto.MerchantOperatorEntity;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminCouponItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminPostItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminReviewItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyRecordItemResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MerchantAdminMapper {

    MerchantOperatorEntity findActiveOperatorByUserId(@Param("userId") Long userId);

    List<MerchantAdminCouponItemResponse> findCouponsByMerchantId(@Param("merchantId") Long merchantId);

    int insertCoupon(
            @Param("merchantId") Long merchantId,
            @Param("title") String title,
            @Param("couponType") String couponType,
            @Param("originPrice") double originPrice,
            @Param("salePrice") double salePrice,
            @Param("startTime") String startTime,
            @Param("endTime") String endTime,
            @Param("status") String status,
            @Param("limitPerUser") int limitPerUser,
            @Param("description") String description
    );

    Long findLastCouponIdByMerchantId(@Param("merchantId") Long merchantId);

    int insertCouponStock(@Param("couponId") Long couponId, @Param("totalStock") int totalStock);

    int updateCouponStatus(
            @Param("couponId") Long couponId,
            @Param("merchantId") Long merchantId,
            @Param("status") String status
    );

    List<MerchantAdminReviewItemResponse> findReviewsByMerchantId(@Param("merchantId") Long merchantId);

    List<MerchantAdminPostItemResponse> findPostsByMerchantId(@Param("merchantId") Long merchantId);

    List<MerchantVerifyRecordItemResponse> findVerifyRecordsByMerchantId(@Param("merchantId") Long merchantId);
}
