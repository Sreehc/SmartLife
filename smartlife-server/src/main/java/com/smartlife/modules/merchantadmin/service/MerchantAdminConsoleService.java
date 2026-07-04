package com.smartlife.modules.merchantadmin.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminActionResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminCouponCreateRequest;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminCouponItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminPostItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantAdminReviewItemResponse;
import com.smartlife.modules.merchantadmin.dto.MerchantOperatorEntity;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyRecordItemResponse;
import com.smartlife.modules.merchantadmin.mapper.MerchantAdminMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MerchantAdminConsoleService {

    private final MerchantAdminMapper merchantAdminMapper;

    public MerchantAdminConsoleService(MerchantAdminMapper merchantAdminMapper) {
        this.merchantAdminMapper = merchantAdminMapper;
    }

    public List<MerchantAdminCouponItemResponse> listCoupons(Long operatorUserId) {
        return merchantAdminMapper.findCouponsByMerchantId(requireOperator(operatorUserId).getMerchantId());
    }

    @Transactional
    public MerchantAdminActionResponse createCoupon(Long operatorUserId, MerchantAdminCouponCreateRequest request) {
        MerchantOperatorEntity operator = requireOperator(operatorUserId);
        merchantAdminMapper.insertCoupon(
                operator.getMerchantId(),
                request.title(),
                request.couponType(),
                request.originPrice(),
                request.salePrice(),
                request.startTime(),
                request.endTime(),
                "DRAFT",
                request.limitPerUser(),
                request.description()
        );
        Long couponId = merchantAdminMapper.findLastCouponIdByMerchantId(operator.getMerchantId());
        merchantAdminMapper.insertCouponStock(couponId, request.totalStock());
        return new MerchantAdminActionResponse(couponId, "DRAFT", "活动创建成功");
    }

    @Transactional
    public MerchantAdminActionResponse updateCouponStatus(Long operatorUserId, Long couponId, String status) {
        MerchantOperatorEntity operator = requireOperator(operatorUserId);
        int updated = merchantAdminMapper.updateCouponStatus(couponId, operator.getMerchantId(), status);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "活动不存在");
        }
        return new MerchantAdminActionResponse(couponId, status, "活动状态已更新");
    }

    public List<MerchantAdminReviewItemResponse> listReviews(Long operatorUserId) {
        return merchantAdminMapper.findReviewsByMerchantId(requireOperator(operatorUserId).getMerchantId());
    }

    public List<MerchantAdminPostItemResponse> listPosts(Long operatorUserId) {
        return merchantAdminMapper.findPostsByMerchantId(requireOperator(operatorUserId).getMerchantId());
    }

    public List<MerchantVerifyRecordItemResponse> listVerifyRecords(Long operatorUserId) {
        return merchantAdminMapper.findVerifyRecordsByMerchantId(requireOperator(operatorUserId).getMerchantId());
    }

    private MerchantOperatorEntity requireOperator(Long operatorUserId) {
        MerchantOperatorEntity operator = merchantAdminMapper.findActiveOperatorByUserId(operatorUserId);
        if (operator == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前账号无商家后台权限");
        }
        return operator;
    }
}
