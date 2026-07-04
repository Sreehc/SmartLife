package com.smartlife.modules.flashsale.mapper;

import com.smartlife.modules.flashsale.entity.FlashSaleTaskEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FlashSaleTaskMapper {

    int insert(FlashSaleTaskEntity entity);

    FlashSaleTaskEntity findByTaskNo(@Param("taskNo") String taskNo);

    FlashSaleTaskEntity findByCouponAndUser(@Param("couponId") Long couponId, @Param("userId") Long userId);

    int retryTask(
            @Param("id") Long id,
            @Param("taskNo") String taskNo,
            @Param("requestNo") String requestNo
    );

    int markSuccess(@Param("taskNo") String taskNo, @Param("orderId") Long orderId);

    int markFailed(
            @Param("taskNo") String taskNo,
            @Param("failureCode") Integer failureCode,
            @Param("failureMessage") String failureMessage
    );
}
