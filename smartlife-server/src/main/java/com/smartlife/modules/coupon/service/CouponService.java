package com.smartlife.modules.coupon.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.coupon.dto.CouponClaimResponse;
import com.smartlife.modules.coupon.dto.CouponDetailResponse;
import com.smartlife.modules.coupon.entity.CouponClaimEntity;
import com.smartlife.modules.coupon.mapper.CouponMapper;
import com.smartlife.modules.merchant.dto.CouponCardResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {

    private static final String COUPON_TYPE_FLASH_SALE = "FLASH_SALE";
    private static final String CLAIM_STATUS_CLAIMED = "CLAIMED";

    private final CouponMapper couponMapper;

    public CouponService(CouponMapper couponMapper) {
        this.couponMapper = couponMapper;
    }

    public List<CouponCardResponse> getMerchantCoupons(Long merchantId) {
        return couponMapper.findByMerchantId(merchantId);
    }

    public CouponDetailResponse getCouponDetail(Long couponId) {
        CouponDetailResponse coupon = couponMapper.findDetailById(couponId);
        if (coupon == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "优惠券不存在");
        }
        return coupon;
    }

    @Transactional
    public CouponClaimResponse claimCoupon(Long couponId, Long userId) {
        CouponDetailResponse coupon = getCouponDetail(couponId);
        if (COUPON_TYPE_FLASH_SALE.equals(coupon.couponType())) {
            throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "秒杀券请通过抢购流程下单");
        }

        validateClaimable(coupon, userId);

        int updated = couponMapper.decreaseStock(couponId);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.STOCK_INSUFFICIENT, "优惠券库存不足");
        }

        CouponClaimEntity entity = new CouponClaimEntity();
        entity.setCouponId(couponId);
        entity.setUserId(userId);
        entity.setMerchantId(coupon.merchantId());
        entity.setClaimType("DIRECT");
        entity.setStatus(CLAIM_STATUS_CLAIMED);
        entity.setExpireAt(parseDateTime(coupon.endTime()));
        couponMapper.insertClaim(entity);

        return new CouponClaimResponse(entity.getId(), couponId, CLAIM_STATUS_CLAIMED, "领取成功");
    }

    private void validateClaimable(CouponDetailResponse coupon, Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = parseDateTime(coupon.startTime());
        LocalDateTime endTime = parseDateTime(coupon.endTime());
        if (startTime.isAfter(now) || endTime.isBefore(now) || !"ONGOING".equals(coupon.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前优惠券不可领取");
        }

        if (coupon.availableStock() <= 0) {
            throw new BusinessException(ErrorCode.STOCK_INSUFFICIENT, "优惠券库存不足");
        }

        int claimCount = couponMapper.countClaimsByCouponAndUser(coupon.id(), userId);
        if (claimCount >= coupon.limitPerUser()) {
            throw new BusinessException(ErrorCode.CONFLICT, "已达到该券限领次数");
        }
    }

    private LocalDateTime parseDateTime(String value) {
        return LocalDateTime.parse(value.replace(" ", "T"));
    }
}
