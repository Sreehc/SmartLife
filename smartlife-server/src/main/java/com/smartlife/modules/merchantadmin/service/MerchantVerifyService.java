package com.smartlife.modules.merchantadmin.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.merchantadmin.dto.MerchantOperatorEntity;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyRequest;
import com.smartlife.modules.merchantadmin.dto.MerchantVerifyResponse;
import com.smartlife.modules.merchantadmin.mapper.MerchantAdminMapper;
import com.smartlife.modules.order.dto.OrderRecord;
import com.smartlife.modules.order.mapper.OrderMapper;
import com.smartlife.modules.order.mapper.VerificationRecordMapper;
import com.smartlife.modules.order.entity.VerificationRecordEntity;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MerchantVerifyService {

    private static final Logger log = LoggerFactory.getLogger(MerchantVerifyService.class);

    private final MerchantAdminMapper merchantAdminMapper;
    private final OrderMapper orderMapper;
    private final VerificationRecordMapper verificationRecordMapper;

    public MerchantVerifyService(
            MerchantAdminMapper merchantAdminMapper,
            OrderMapper orderMapper,
            VerificationRecordMapper verificationRecordMapper
    ) {
        this.merchantAdminMapper = merchantAdminMapper;
        this.orderMapper = orderMapper;
        this.verificationRecordMapper = verificationRecordMapper;
    }

    @Transactional
    public MerchantVerifyResponse verify(Long operatorUserId, MerchantVerifyRequest request) {
        MerchantOperatorEntity operator = merchantAdminMapper.findActiveOperatorByUserId(operatorUserId);
        if (operator == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前账号无商家后台权限");
        }

        OrderRecord order = orderMapper.findRecordByVerifyCode(request.verifyCode());
        if (order == null) {
            log.warn("Merchant verify failed invalid-code operatorUserId={} verifyCode={}", operatorUserId, request.verifyCode());
            throw new BusinessException(ErrorCode.VERIFY_CODE_INVALID, "核销码无效");
        }
        if (!order.merchantId().equals(operator.getMerchantId())) {
            writeRecord(order, operator, request.verifyCode(), "FORBIDDEN");
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前商户无权核销该订单");
        }
        if (!"PAID".equals(order.status()) || order.verifiedAt() != null) {
            writeRecord(order, operator, request.verifyCode(), "INVALID_STATUS");
            throw new BusinessException(ErrorCode.VERIFY_CODE_INVALID, "当前订单状态不可核销");
        }

        int updated = orderMapper.markVerified(order.orderNo(), LocalDateTime.now());
        if (updated == 0) {
            writeRecord(order, operator, request.verifyCode(), "FAILED");
            throw new BusinessException(ErrorCode.CONFLICT, "订单核销失败");
        }
        writeRecord(order, operator, request.verifyCode(), "SUCCESS");
        return new MerchantVerifyResponse(request.verifyCode(), order.orderNo(), "VERIFIED", "核销成功");
    }

    private void writeRecord(
            OrderRecord order,
            MerchantOperatorEntity operator,
            String verifyCode,
            String result
    ) {
        if (order == null) {
            return;
        }
        VerificationRecordEntity entity = new VerificationRecordEntity();
        entity.setOrderId(order.id());
        entity.setMerchantId(operator.getMerchantId());
        entity.setOperatorId(operator.getUserId());
        entity.setVerifyCode(verifyCode);
        entity.setVerifyResult(result);
        verificationRecordMapper.insert(entity);
    }
}
