package com.smartlife.modules.flashsale.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.flashsale.dto.FlashSaleCouponRecord;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

@Component
public class FlashSaleRedisSupport {

    public static final String LUA_RESULT_SUCCESS = "0";
    public static final String LUA_RESULT_NOT_STARTED = "40913_NOT_STARTED";
    public static final String LUA_RESULT_ENDED = "40913_ENDED";
    public static final String LUA_RESULT_STOCK_EMPTY = "40912";
    public static final String LUA_RESULT_DUPLICATE = "40911";
    public static final String LUA_RESULT_BUSY = "50001";

    private final SmartLifeProperties properties;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final DefaultRedisScript<String> purchaseScript;

    public FlashSaleRedisSupport(
            SmartLifeProperties properties,
            StringRedisTemplate stringRedisTemplate,
            ObjectMapper objectMapper
    ) {
        this.properties = properties;
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        DefaultRedisScript<String> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/flashsale_purchase.lua"));
        script.setResultType(String.class);
        this.purchaseScript = script;
    }

    public void ensureCouponMeta(FlashSaleCouponRecord coupon) {
        String metaKey = metaKey(coupon.couponId());
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(metaKey))) {
            return;
        }
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "couponId", coupon.couponId(),
                    "merchantId", coupon.merchantId(),
                    "title", coupon.title(),
                    "status", coupon.status(),
                    "startTime", coupon.startTime(),
                    "endTime", coupon.endTime(),
                    "limitPerUser", coupon.limitPerUser(),
                    "originPrice", coupon.originPrice(),
                    "salePrice", coupon.salePrice()
            ));
            stringRedisTemplate.opsForValue().set(metaKey, payload, Duration.ofSeconds(properties.getFlashsale().getTaskExpireSeconds()));
            stringRedisTemplate.opsForValue().set(stockKey(coupon.couponId()), String.valueOf(coupon.availableStock()), Duration.ofDays(7));
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "秒杀元数据缓存失败");
        }
    }

    public String executePurchaseLua(
            Long couponId,
            Long userId,
            String taskNo,
            String requestNo,
            String startEpochSeconds,
            String endEpochSeconds
    ) {
        List<String> keys = List.of(
                stockKey(couponId),
                buyersKey(couponId),
                taskKey(taskNo),
                userTaskKey(couponId, userId),
                metaKey(couponId)
        );
        return stringRedisTemplate.execute(
                purchaseScript,
                keys,
                String.valueOf(userId),
                taskNo,
                requestNo,
                startEpochSeconds,
                endEpochSeconds,
                String.valueOf(properties.getFlashsale().getTaskExpireSeconds())
        );
    }

    public void markTaskResult(String taskNo, String status, String message, String orderNo) {
        try {
            stringRedisTemplate.opsForValue().set(
                    taskKey(taskNo),
                    objectMapper.writeValueAsString(Map.of(
                            "status", status,
                            "message", message,
                            "orderNo", orderNo == null ? "" : orderNo
                    )),
                    Duration.ofSeconds(properties.getFlashsale().getTaskExpireSeconds())
            );
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "秒杀任务结果缓存失败");
        }
    }

    public Map<String, String> readTaskResult(String taskNo) {
        String payload = stringRedisTemplate.opsForValue().get(taskKey(taskNo));
        if (payload == null || payload.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(payload.getBytes(StandardCharsets.UTF_8), objectMapper.getTypeFactory()
                    .constructMapType(Map.class, String.class, String.class));
        } catch (Exception exception) {
            return Map.of();
        }
    }

    public void rollbackReservation(Long couponId, Long userId, String taskNo) {
        stringRedisTemplate.opsForValue().increment(stockKey(couponId));
        stringRedisTemplate.opsForSet().remove(buyersKey(couponId), String.valueOf(userId));
        stringRedisTemplate.delete(userTaskKey(couponId, userId));
        markTaskResult(taskNo, "FAILED", "秒杀下单失败，请重试", "");
    }

    public boolean hasPurchased(Long couponId, Long userId) {
        Boolean member = stringRedisTemplate.opsForSet().isMember(buyersKey(couponId), String.valueOf(userId));
        return Boolean.TRUE.equals(member);
    }

    public int readAvailableStock(Long couponId, int fallback) {
        String value = stringRedisTemplate.opsForValue().get(stockKey(couponId));
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    public String stockKey(Long couponId) {
        return prefix() + ":stock:" + couponId;
    }

    public String buyersKey(Long couponId) {
        return prefix() + ":buyers:" + couponId;
    }

    public String taskKey(String taskNo) {
        return prefix() + ":task:" + taskNo;
    }

    public String userTaskKey(Long couponId, Long userId) {
        return prefix() + ":user-task:" + couponId + ":" + userId;
    }

    public String metaKey(Long couponId) {
        return prefix() + ":meta:" + couponId;
    }

    private String prefix() {
        return properties.getFlashsale().getRedisPrefix();
    }
}
