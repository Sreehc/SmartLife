package com.smartlife.modules.order.service;

import com.smartlife.common.ErrorCode;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.coupon.dto.CouponDetailResponse;
import com.smartlife.modules.coupon.mapper.CouponMapper;
import com.smartlife.modules.flashsale.dto.FlashSalePurchaseMessage;
import com.smartlife.modules.flashsale.mapper.FlashSaleTaskMapper;
import com.smartlife.modules.flashsale.service.FlashSaleRedisSupport;
import com.smartlife.modules.order.entity.OrderEntity;
import com.smartlife.modules.order.entity.OrderItemEntity;
import com.smartlife.modules.order.mapper.OrderMapper;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@ConditionalOnProperty(prefix = "smartlife.flashsale", name = "consumer-enabled", havingValue = "true", matchIfMissing = true)
public class FlashSaleOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(FlashSaleOrderConsumer.class);

    private final OrderMapper orderMapper;
    private final CouponMapper couponMapper;
    private final FlashSaleTaskMapper flashSaleTaskMapper;
    private final FlashSaleRedisSupport flashSaleRedisSupport;
    private final SmartLifeProperties properties;

    public FlashSaleOrderConsumer(
            OrderMapper orderMapper,
            CouponMapper couponMapper,
            FlashSaleTaskMapper flashSaleTaskMapper,
            FlashSaleRedisSupport flashSaleRedisSupport,
            SmartLifeProperties properties
    ) {
        this.orderMapper = orderMapper;
        this.couponMapper = couponMapper;
        this.flashSaleTaskMapper = flashSaleTaskMapper;
        this.flashSaleRedisSupport = flashSaleRedisSupport;
        this.properties = properties;
    }

    @RabbitListener(queues = "#{flashSaleQueue.name}")
    @Transactional
    public void consume(FlashSalePurchaseMessage message) {
        try {
            CouponDetailResponse coupon = couponMapper.findDetailById(message.couponId());
            if (coupon == null) {
                fail(message, ErrorCode.NOT_FOUND.getCode(), "秒杀券不存在");
                return;
            }

            OrderEntity order = new OrderEntity();
            order.setOrderNo(buildOrderNo());
            order.setUserId(message.userId());
            order.setMerchantId(message.merchantId());
            order.setCouponId(message.couponId());
            order.setSourceType("FLASH_SALE");
            order.setStatus("PENDING_PAYMENT");
            order.setPayAmount(coupon.salePrice());
            orderMapper.insertOrder(order);

            OrderItemEntity orderItem = new OrderItemEntity();
            orderItem.setOrderId(order.getId());
            orderItem.setCouponSnapshotTitle(coupon.title());
            orderItem.setOriginPrice(coupon.originPrice());
            orderItem.setSalePrice(coupon.salePrice());
            orderItem.setQuantity(1);
            orderMapper.insertOrderItem(orderItem);

            flashSaleTaskMapper.markSuccess(message.taskNo(), order.getId());
            flashSaleRedisSupport.markTaskResult(message.taskNo(), "SUCCESS", "抢购成功", order.getOrderNo());
        } catch (Exception exception) {
            log.error("Flash sale consume failed taskNo={}", message.taskNo(), exception);
            fail(message, ErrorCode.SYSTEM_ERROR.getCode(), "秒杀下单失败，请稍后重试");
        }
    }

    private void fail(FlashSalePurchaseMessage message, int code, String messageText) {
        flashSaleTaskMapper.markFailed(message.taskNo(), code, messageText);
        flashSaleRedisSupport.rollbackReservation(message.couponId(), message.userId(), message.taskNo());
    }

    private String buildOrderNo() {
        return "SL" + System.currentTimeMillis() + Math.abs((int) (System.nanoTime() % 100000));
    }
}
