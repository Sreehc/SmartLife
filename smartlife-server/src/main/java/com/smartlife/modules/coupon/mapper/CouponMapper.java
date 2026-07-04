package com.smartlife.modules.coupon.mapper;

import com.smartlife.modules.coupon.dto.CouponDetailResponse;
import com.smartlife.modules.coupon.entity.CouponClaimEntity;
import com.smartlife.modules.flashsale.dto.FlashSaleCouponRecord;
import com.smartlife.modules.merchant.dto.CouponCardResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CouponMapper {

    List<CouponCardResponse> findByMerchantId(@Param("merchantId") Long merchantId);

    CouponDetailResponse findDetailById(@Param("couponId") Long couponId);

    FlashSaleCouponRecord findFlashSaleCouponById(@Param("couponId") Long couponId);

    int decreaseStock(@Param("couponId") Long couponId);

    int increaseStock(@Param("couponId") Long couponId);

    int countClaimsByCouponAndUser(@Param("couponId") Long couponId, @Param("userId") Long userId);

    CouponClaimEntity findClaimById(@Param("claimId") Long claimId);

    int updateClaimStatus(
            @Param("claimId") Long claimId,
            @Param("status") String status,
            @Param("expectedStatus") String expectedStatus
    );

    int insertClaim(CouponClaimEntity entity);
}
