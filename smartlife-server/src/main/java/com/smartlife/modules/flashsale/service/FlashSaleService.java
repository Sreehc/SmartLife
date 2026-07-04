package com.smartlife.modules.flashsale.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.coupon.mapper.CouponMapper;
import com.smartlife.modules.flashsale.dto.FlashSaleCouponRecord;
import com.smartlife.modules.flashsale.dto.FlashSalePurchaseMessage;
import com.smartlife.modules.flashsale.dto.FlashSalePurchaseResponse;
import com.smartlife.modules.flashsale.dto.FlashSaleStockResponse;
import com.smartlife.modules.flashsale.dto.FlashSaleTaskResultResponse;
import com.smartlife.modules.flashsale.entity.FlashSaleTaskEntity;
import com.smartlife.modules.flashsale.mapper.FlashSaleTaskMapper;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlashSaleService {

    private final CouponMapper couponMapper;
    private final FlashSaleTaskMapper flashSaleTaskMapper;
    private final FlashSaleRedisSupport flashSaleRedisSupport;
    private final FlashSaleMqProducer flashSaleMqProducer;

    public FlashSaleService(
            CouponMapper couponMapper,
            FlashSaleTaskMapper flashSaleTaskMapper,
            FlashSaleRedisSupport flashSaleRedisSupport,
            FlashSaleMqProducer flashSaleMqProducer
    ) {
        this.couponMapper = couponMapper;
        this.flashSaleTaskMapper = flashSaleTaskMapper;
        this.flashSaleRedisSupport = flashSaleRedisSupport;
        this.flashSaleMqProducer = flashSaleMqProducer;
    }

    public FlashSaleStockResponse getStockStatus(Long couponId, Long userId) {
        FlashSaleCouponRecord coupon = getFlashSaleCoupon(couponId);
        flashSaleRedisSupport.ensureCouponMeta(coupon);
        int availableStock = flashSaleRedisSupport.readAvailableStock(couponId, coupon.availableStock());
        boolean purchased = userId != null
                && (flashSaleRedisSupport.hasPurchased(couponId, userId)
                || flashSaleTaskMapper.findByCouponAndUser(couponId, userId) != null);
        return new FlashSaleStockResponse(couponId, coupon.status(), availableStock, purchased);
    }

    @Transactional
    public FlashSalePurchaseResponse purchase(Long couponId, Long userId) {
        FlashSaleCouponRecord coupon = getFlashSaleCoupon(couponId);
        flashSaleRedisSupport.ensureCouponMeta(coupon);

        FlashSaleTaskEntity existingTask = flashSaleTaskMapper.findByCouponAndUser(couponId, userId);
        if (existingTask != null && !"FAILED".equals(existingTask.getStatus())) {
            if ("SUCCESS".equals(existingTask.getStatus())) {
                return new FlashSalePurchaseResponse(existingTask.getTaskNo(), "SUCCESS", "抢购成功");
            }
            return new FlashSalePurchaseResponse(existingTask.getTaskNo(), "PROCESSING", "抢购成功，订单处理中");
        }

        String taskNo = "FS" + System.currentTimeMillis() + Math.abs(UUID.randomUUID().hashCode());
        String requestNo = UUID.randomUUID().toString();
        String result = flashSaleRedisSupport.executePurchaseLua(
                couponId,
                userId,
                taskNo,
                requestNo,
                String.valueOf(toEpochSeconds(coupon.startTime())),
                String.valueOf(toEpochSeconds(coupon.endTime()))
        );

        if (!FlashSaleRedisSupport.LUA_RESULT_SUCCESS.equals(result)) {
            throw mapLuaResult(result);
        }

        if (existingTask != null && "FAILED".equals(existingTask.getStatus())) {
            flashSaleTaskMapper.retryTask(existingTask.getId(), taskNo, requestNo);
        } else {
            FlashSaleTaskEntity task = new FlashSaleTaskEntity();
            task.setTaskNo(taskNo);
            task.setCouponId(couponId);
            task.setUserId(userId);
            task.setMerchantId(coupon.merchantId());
            task.setStatus("PROCESSING");
            task.setRequestNo(requestNo);
            flashSaleTaskMapper.insert(task);
        }
        flashSaleMqProducer.sendPurchaseMessage(new FlashSalePurchaseMessage(taskNo, requestNo, couponId, coupon.merchantId(), userId));
        return new FlashSalePurchaseResponse(taskNo, "PROCESSING", "抢购成功，订单处理中");
    }

    public FlashSaleTaskResultResponse getTaskResult(String taskNo, Long userId) {
        FlashSaleTaskEntity task = flashSaleTaskMapper.findByTaskNo(taskNo);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "秒杀任务不存在");
        }

        Map<String, String> cacheResult = flashSaleRedisSupport.readTaskResult(taskNo);
        String status = cacheResult.getOrDefault("status", task.getStatus());
        String message = cacheResult.getOrDefault("message", statusMessage(status, task.getFailureMessage()));
        String orderNo = cacheResult.getOrDefault("orderNo", task.getOrderNo() == null ? "" : task.getOrderNo());
        return new FlashSaleTaskResultResponse(taskNo, status, message, orderNo.isBlank() ? null : orderNo);
    }

    private FlashSaleCouponRecord getFlashSaleCoupon(Long couponId) {
        FlashSaleCouponRecord coupon = couponMapper.findFlashSaleCouponById(couponId);
        if (coupon == null || !"FLASH_SALE".equals(coupon.couponType())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "秒杀券不存在");
        }
        return coupon;
    }

    private long toEpochSeconds(String value) {
        return LocalDateTime.parse(value.replace(" ", "T"))
                .atZone(ZoneId.systemDefault())
                .toEpochSecond();
    }

    private BusinessException mapLuaResult(String result) {
        return switch (result) {
            case FlashSaleRedisSupport.LUA_RESULT_NOT_STARTED ->
                    new BusinessException(ErrorCode.FLASH_SALE_NOT_AVAILABLE, "秒杀尚未开始");
            case FlashSaleRedisSupport.LUA_RESULT_ENDED ->
                    new BusinessException(ErrorCode.FLASH_SALE_NOT_AVAILABLE, "秒杀已结束");
            case FlashSaleRedisSupport.LUA_RESULT_STOCK_EMPTY ->
                    new BusinessException(ErrorCode.FLASH_SALE_STOCK_INSUFFICIENT, "秒杀库存不足");
            case FlashSaleRedisSupport.LUA_RESULT_DUPLICATE ->
                    new BusinessException(ErrorCode.FLASH_SALE_DUPLICATED, "请勿重复抢购");
            default -> new BusinessException(ErrorCode.SYSTEM_ERROR, "秒杀系统繁忙，请稍后重试");
        };
    }

    private String statusMessage(String status, String failureMessage) {
        return switch (status) {
            case "SUCCESS" -> "抢购成功";
            case "FAILED" -> failureMessage == null ? "抢购失败，请重试" : failureMessage;
            default -> "抢购成功，订单处理中";
        };
    }
}
