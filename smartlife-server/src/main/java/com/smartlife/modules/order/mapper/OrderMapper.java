package com.smartlife.modules.order.mapper;

import com.smartlife.modules.order.dto.OrderRecord;
import com.smartlife.modules.order.entity.OrderEntity;
import com.smartlife.modules.order.entity.OrderItemEntity;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderMapper {

    int insertOrder(OrderEntity entity);

    int insertOrderItem(OrderItemEntity entity);

    OrderEntity findById(@Param("orderId") Long orderId);

    OrderRecord findRecordByOrderNo(@Param("orderNo") String orderNo);

    OrderRecord findRecordByClaimId(@Param("claimId") Long claimId);

    OrderRecord findRecordByVerifyCode(@Param("verifyCode") String verifyCode);

    List<OrderRecord> findRecordsByUserId(@Param("userId") Long userId, @Param("status") String status);

    int markPaid(
            @Param("orderNo") String orderNo,
            @Param("payTime") LocalDateTime payTime,
            @Param("verifyCode") String verifyCode
    );

    int markVerified(@Param("orderNo") String orderNo, @Param("verifiedAt") LocalDateTime verifiedAt);

    int cancel(@Param("orderNo") String orderNo);

    int applyAfterSale(
            @Param("orderNo") String orderNo,
            @Param("reason") String reason,
            @Param("appliedAt") LocalDateTime appliedAt
    );
}
