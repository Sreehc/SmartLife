package com.smartlife.modules.chat.service;

import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.coupon.service.CouponService;
import com.smartlife.modules.merchant.dto.CouponCardResponse;
import com.smartlife.modules.merchant.dto.MerchantDetailResponse;
import com.smartlife.modules.merchant.service.MerchantService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class MerchantToolServer {

    private final MerchantService merchantService;
    private final CouponService couponService;

    public MerchantToolServer(MerchantService merchantService, CouponService couponService) {
        this.merchantService = merchantService;
        this.couponService = couponService;
    }

    public ToolExecutionResult queryMerchant(ToolExecutionRequest request) {
        Long merchantId = requireMerchantId(request.context(), request.arguments());
        MerchantDetailResponse detail = merchantService.getDetail(merchantId, request.userId());
        String content = detail.name() + " 当前评分 " + detail.rating() + "，人均 ¥" + detail.avgPrice()
                + "，营业状态为 " + detail.businessStatus() + "，适合先看优惠和评论摘要再做决策。";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("merchantId", detail.id());
        payload.put("name", detail.name());
        payload.put("rating", detail.rating());
        payload.put("avgPrice", detail.avgPrice());
        payload.put("distanceText", detail.distanceText());
        payload.put("tags", detail.tags());
        return new ToolExecutionResult(
                "query_merchant",
                content,
                "TEXT_WITH_CARD",
                List.of(new ChatCardPayload("MERCHANT", payload)),
                payload,
                false,
                null
        );
    }

    public ToolExecutionResult listCoupons(ToolExecutionRequest request) {
        Long merchantId = requireMerchantId(request.context(), request.arguments());
        List<CouponCardResponse> coupons = couponService.getMerchantCoupons(merchantId);
        if (coupons.isEmpty()) {
            return new ToolExecutionResult(
                    "list_coupons",
                    "当前这家店暂时没有可用优惠券，你也可以继续看看商户详情或稍后刷新。",
                    "TEXT",
                    List.of(),
                    Map.of("merchantId", merchantId, "count", 0),
                    false,
                    null
            );
        }

        List<ChatCardPayload> cards = coupons.stream()
                .limit(3)
                .map(coupon -> new ChatCardPayload("COUPON", Map.of(
                        "couponId", coupon.id(),
                        "title", coupon.title(),
                        "couponType", coupon.couponType(),
                        "originPrice", coupon.originPrice(),
                        "salePrice", coupon.salePrice(),
                        "status", coupon.status(),
                        "availableStock", coupon.availableStock()
                )))
                .toList();
        String content = "当前这家店有 " + coupons.size() + " 张可查看的优惠券，优先推荐价格更明确、库存仍可用的券。";
        return new ToolExecutionResult(
                "list_coupons",
                content,
                "TEXT_WITH_CARD",
                cards,
                Map.of("merchantId", merchantId, "count", coupons.size()),
                false,
                null
        );
    }

    public ToolExecutionResult summarizeReviews(ToolExecutionRequest request) {
        Long merchantId = requireMerchantId(request.context(), request.arguments());
        MerchantDetailResponse detail = merchantService.getDetail(merchantId, request.userId());
        String content = detail.reviewSummary().summary();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("merchantId", merchantId);
        payload.put("summary", detail.reviewSummary().summary());
        payload.put("keywords", detail.reviewSummary().keywords());
        return new ToolExecutionResult(
                "summarize_reviews",
                content,
                "TEXT",
                List.of(),
                payload,
                false,
                null
        );
    }

    public ToolExecutionResult searchReviews(ToolExecutionRequest request) {
        Long merchantId = requireMerchantId(request.context(), request.arguments());
        MerchantDetailResponse detail = merchantService.getDetail(merchantId, request.userId());
        String content = "这家店近期评论关键词主要集中在 " +
                detail.reviewSummary().keywords().stream().map(keyword -> keyword.label()).limit(3).reduce((a, b) -> a + "、" + b).orElse("环境和出品") +
                "，你可以结合评论摘要继续判断是否适合当前场景。";
        return new ToolExecutionResult(
                "search_reviews",
                content,
                "TEXT",
                List.of(),
                Map.of("merchantId", merchantId, "keywords", detail.reviewSummary().keywords()),
                false,
                null
        );
    }

    private Long requireMerchantId(ChatSessionContext context, Map<String, Object> arguments) {
        Object raw = arguments == null ? null : arguments.get("merchantId");
        if (raw instanceof Number number) {
            return number.longValue();
        }
        if (context != null && context.merchantId() != null) {
            return context.merchantId();
        }
        throw new IllegalArgumentException("merchantId is required");
    }
}
