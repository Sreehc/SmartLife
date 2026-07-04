package com.smartlife.modules.order.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.coupon.dto.CouponDetailResponse;
import com.smartlife.modules.coupon.entity.CouponClaimEntity;
import com.smartlife.modules.coupon.mapper.CouponMapper;
import com.smartlife.modules.flashsale.entity.FlashSaleTaskEntity;
import com.smartlife.modules.flashsale.mapper.FlashSaleTaskMapper;
import com.smartlife.modules.merchant.dto.CouponCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.mapper.MerchantMapper;
import com.smartlife.modules.order.dto.OrderActionResponse;
import com.smartlife.modules.order.dto.OrderAfterSaleRequest;
import com.smartlife.modules.order.dto.OrderCreateRequest;
import com.smartlife.modules.order.dto.OrderDetailResponse;
import com.smartlife.modules.order.dto.OrderPreviewRequest;
import com.smartlife.modules.order.dto.OrderPreviewResponse;
import com.smartlife.modules.order.dto.OrderRecord;
import com.smartlife.modules.order.dto.OrderSummaryResponse;
import com.smartlife.modules.order.entity.OrderEntity;
import com.smartlife.modules.order.entity.OrderItemEntity;
import com.smartlife.modules.order.mapper.OrderMapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String CLAIM_STATUS_CLAIMED = "CLAIMED";
    private static final String CLAIM_STATUS_ORDERED = "ORDERED";
    private static final String ORDER_STATUS_PENDING_PAYMENT = "PENDING_PAYMENT";
    private static final String ORDER_STATUS_PAID = "PAID";
    private static final String ORDER_STATUS_CANCELLED = "CANCELLED";
    private static final String ORDER_STATUS_VERIFIED = "VERIFIED";
    private static final String ORDER_STATUS_REFUND_PENDING = "REFUND_PENDING";

    private final OrderMapper orderMapper;
    private final CouponMapper couponMapper;
    private final MerchantMapper merchantMapper;
    private final FlashSaleTaskMapper flashSaleTaskMapper;

    public OrderService(
            OrderMapper orderMapper,
            CouponMapper couponMapper,
            MerchantMapper merchantMapper,
            FlashSaleTaskMapper flashSaleTaskMapper
    ) {
        this.orderMapper = orderMapper;
        this.couponMapper = couponMapper;
        this.merchantMapper = merchantMapper;
        this.flashSaleTaskMapper = flashSaleTaskMapper;
    }

    public OrderPreviewResponse preview(Long userId, OrderPreviewRequest request) {
        if (request.claimId() != null) {
            CouponClaimEntity claim = validateClaim(request.claimId(), userId, CLAIM_STATUS_CLAIMED);
            CouponDetailResponse coupon = requireCoupon(claim.getCouponId());
            MerchantCardResponse merchant = requireMerchant(coupon.merchantId());
            return new OrderPreviewResponse(
                    "NORMAL",
                    claim.getId(),
                    null,
                    null,
                    merchant,
                    toCouponCard(coupon),
                    coupon.salePrice(),
                    "普通券下单后可在订单详情完成模拟支付"
            );
        }

        if (request.taskNo() != null && !request.taskNo().isBlank()) {
            FlashSaleTaskEntity task = flashSaleTaskMapper.findByTaskNo(request.taskNo());
            if (task == null || !Objects.equals(task.getUserId(), userId)) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "秒杀任务不存在");
            }
            if ("FAILED".equals(task.getStatus())) {
                throw new BusinessException(ErrorCode.CONFLICT, task.getFailureMessage() == null ? "秒杀下单失败" : task.getFailureMessage());
            }
            if (!"SUCCESS".equals(task.getStatus())) {
                throw new BusinessException(ErrorCode.ORDER_PROCESSING, "秒杀订单处理中，请稍后再试");
            }

            OrderRecord order = orderMapper.findRecordByOrderNo(task.getOrderNo());
            if (order == null) {
                throw new BusinessException(ErrorCode.ORDER_PROCESSING, "秒杀订单处理中，请稍后再试");
            }
            CouponDetailResponse coupon = requireCoupon(order.couponId());
            MerchantCardResponse merchant = requireMerchant(order.merchantId());
            return new OrderPreviewResponse(
                    "FLASH_SALE",
                    null,
                    task.getTaskNo(),
                    order.orderNo(),
                    merchant,
                    toCouponCard(coupon),
                    order.payAmount(),
                    "秒杀订单已生成，请尽快完成支付"
            );
        }

        throw new BusinessException(ErrorCode.INVALID_ARGUMENT, "claimId 或 taskNo 至少传一个");
    }

    @Transactional
    public OrderActionResponse create(Long userId, OrderCreateRequest request) {
        CouponClaimEntity claim = validateClaim(request.claimId(), userId, CLAIM_STATUS_CLAIMED);
        OrderRecord existing = orderMapper.findRecordByClaimId(claim.getId());
        if (existing != null && !ORDER_STATUS_CANCELLED.equals(existing.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "该券已生成订单，请勿重复提交");
        }

        CouponDetailResponse coupon = requireCoupon(claim.getCouponId());
        OrderEntity order = new OrderEntity();
        order.setOrderNo(buildOrderNo());
        order.setUserId(userId);
        order.setMerchantId(claim.getMerchantId());
        order.setCouponId(claim.getCouponId());
        order.setClaimId(claim.getId());
        order.setSourceType("NORMAL");
        order.setStatus(ORDER_STATUS_PENDING_PAYMENT);
        order.setPayAmount(coupon.salePrice());
        orderMapper.insertOrder(order);

        OrderItemEntity orderItem = new OrderItemEntity();
        orderItem.setOrderId(order.getId());
        orderItem.setCouponSnapshotTitle(coupon.title());
        orderItem.setOriginPrice(coupon.originPrice());
        orderItem.setSalePrice(coupon.salePrice());
        orderItem.setQuantity(1);
        orderMapper.insertOrderItem(orderItem);
        couponMapper.updateClaimStatus(claim.getId(), CLAIM_STATUS_ORDERED, CLAIM_STATUS_CLAIMED);

        return new OrderActionResponse(order.getOrderNo(), ORDER_STATUS_PENDING_PAYMENT, "订单创建成功");
    }

    @Transactional
    public OrderActionResponse pay(Long userId, String orderNo) {
        OrderRecord order = requireUserOrder(orderNo, userId);
        if (!ORDER_STATUS_PENDING_PAYMENT.equals(order.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前订单状态不可支付");
        }

        String verifyCode = buildVerifyCode(order.id());
        LocalDateTime payTime = LocalDateTime.now();
        int updated = orderMapper.markPaid(orderNo, payTime, verifyCode);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "订单支付状态更新失败");
        }
        return new OrderActionResponse(orderNo, ORDER_STATUS_PAID, "模拟支付成功");
    }

    @Transactional
    public OrderActionResponse cancel(Long userId, String orderNo) {
        OrderRecord order = requireUserOrder(orderNo, userId);
        if (!ORDER_STATUS_PENDING_PAYMENT.equals(order.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前订单不可取消");
        }

        int updated = orderMapper.cancel(orderNo);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "订单取消失败");
        }

        if ("NORMAL".equals(order.sourceType()) && order.claimId() != null) {
            couponMapper.updateClaimStatus(order.claimId(), CLAIM_STATUS_CLAIMED, CLAIM_STATUS_ORDERED);
        } else if ("FLASH_SALE".equals(order.sourceType())) {
            couponMapper.increaseStock(order.couponId());
        }

        return new OrderActionResponse(orderNo, ORDER_STATUS_CANCELLED, "订单已取消");
    }

    @Transactional
    public OrderActionResponse applyAfterSale(Long userId, String orderNo, OrderAfterSaleRequest request) {
        OrderRecord order = requireUserOrder(orderNo, userId);
        if (!ORDER_STATUS_PAID.equals(order.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "仅已支付未核销订单可申请售后");
        }
        if (order.verifiedAt() != null || ORDER_STATUS_VERIFIED.equals(order.status())) {
            throw new BusinessException(ErrorCode.CONFLICT, "已核销订单不可申请售后");
        }
        if (order.afterSaleStatus() != null && !order.afterSaleStatus().isBlank()) {
            throw new BusinessException(ErrorCode.CONFLICT, "该订单已提交售后申请");
        }

        int updated = orderMapper.applyAfterSale(orderNo, request.reason(), LocalDateTime.now());
        if (updated == 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "售后申请提交失败");
        }
        return new OrderActionResponse(orderNo, ORDER_STATUS_REFUND_PENDING, "售后申请已提交");
    }

    public List<OrderSummaryResponse> list(Long userId, String status) {
        return orderMapper.findRecordsByUserId(userId, status).stream()
                .map(this::toOrderSummary)
                .toList();
    }

    public OrderDetailResponse detail(Long userId, String orderNo) {
        OrderRecord order = requireUserOrder(orderNo, userId);
        MerchantCardResponse merchant = requireMerchant(order.merchantId());
        CouponCardResponse coupon = toCouponCard(requireCoupon(order.couponId()));
        return new OrderDetailResponse(
                order.id(),
                order.orderNo(),
                order.status(),
                order.sourceType(),
                merchant,
                coupon,
                order.payAmount(),
                order.verifyCode(),
                formatDateTime(order.payTime()),
                formatDateTime(order.verifiedAt()),
                order.afterSaleStatus(),
                order.afterSaleReason()
        );
    }

    private OrderSummaryResponse toOrderSummary(OrderRecord order) {
        return new OrderSummaryResponse(
                order.orderNo(),
                order.status(),
                order.sourceType(),
                requireMerchant(order.merchantId()),
                toCouponCard(requireCoupon(order.couponId())),
                order.payAmount(),
                order.verifyCode(),
                formatDateTime(order.payTime())
        );
    }

    private CouponClaimEntity validateClaim(Long claimId, Long userId, String expectedStatus) {
        CouponClaimEntity claim = couponMapper.findClaimById(claimId);
        if (claim == null || !Objects.equals(claim.getUserId(), userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "领券记录不存在");
        }
        if (!expectedStatus.equals(claim.getStatus())) {
            throw new BusinessException(ErrorCode.CONFLICT, "当前领券状态不可下单");
        }
        if (claim.getExpireAt() != null && claim.getExpireAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.CONFLICT, "优惠券已过期");
        }
        return claim;
    }

    private OrderRecord requireUserOrder(String orderNo, Long userId) {
        OrderRecord order = orderMapper.findRecordByOrderNo(orderNo);
        if (order == null || !Objects.equals(order.userId(), userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        return order;
    }

    private CouponDetailResponse requireCoupon(Long couponId) {
        CouponDetailResponse coupon = couponMapper.findDetailById(couponId);
        if (coupon == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "优惠券不存在");
        }
        return coupon;
    }

    private MerchantCardResponse requireMerchant(Long merchantId) {
        MerchantCardResponse merchant = merchantMapper.findCardById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        return merchant;
    }

    private CouponCardResponse toCouponCard(CouponDetailResponse coupon) {
        return new CouponCardResponse(
                coupon.id(),
                coupon.title(),
                coupon.couponType(),
                coupon.originPrice(),
                coupon.salePrice(),
                coupon.startTime(),
                coupon.endTime(),
                coupon.status(),
                coupon.availableStock()
        );
    }

    private String buildOrderNo() {
        return "SL" + System.currentTimeMillis() + Math.abs(UUID.randomUUID().hashCode() % 100000);
    }

    private String buildVerifyCode(Long orderId) {
        return "SL" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + String.format("%06d", orderId % 1000000);
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? null : value.format(FORMATTER);
    }
}
