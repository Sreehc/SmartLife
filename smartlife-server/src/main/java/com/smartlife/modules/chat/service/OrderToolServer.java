package com.smartlife.modules.chat.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.order.dto.OrderActionResponse;
import com.smartlife.modules.order.dto.OrderDetailResponse;
import com.smartlife.modules.order.dto.OrderSummaryResponse;
import com.smartlife.modules.order.service.OrderService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OrderToolServer {

    private final OrderService orderService;

    public OrderToolServer(OrderService orderService) {
        this.orderService = orderService;
    }

    public ToolExecutionResult getOrderStatus(ToolExecutionRequest request) {
        String orderNo = resolveOrderNo(request);
        OrderDetailResponse detail = orderService.detail(request.userId(), orderNo);
        String content = "订单 " + detail.orderNo() + " 当前状态为 " + detail.status()
                + (detail.verifyCode() == null || detail.verifyCode().isBlank() ? "" : "，核销码为 " + detail.verifyCode()) + "。";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("orderNo", detail.orderNo());
        payload.put("status", detail.status());
        payload.put("verifyCode", detail.verifyCode());
        payload.put("payTime", detail.payTime());
        payload.put("afterSaleStatus", detail.afterSaleStatus());
        return new ToolExecutionResult(
                "get_order_status",
                content,
                "TEXT_WITH_CARD",
                List.of(new ChatCardPayload("ORDER_STATUS", payload)),
                payload,
                false,
                null
        );
    }

    public ToolExecutionResult createAfterSaleTicket(ToolExecutionRequest request) {
        String orderNo = resolveOrderNo(request);
        Object reasonObject = request.arguments() == null ? null : request.arguments().get("reason");
        String reason = reasonObject == null ? "客服代填售后申请" : String.valueOf(reasonObject);
        OrderActionResponse response = orderService.applyAfterSale(request.userId(), orderNo, new com.smartlife.modules.order.dto.OrderAfterSaleRequest(reason));
        String content = "已为你提交售后申请，订单 " + response.orderNo() + " 当前状态为 " + response.status() + "。";
        return new ToolExecutionResult(
                "create_after_sale_ticket",
                content,
                "TEXT_WITH_CARD",
                List.of(new ChatCardPayload("ORDER_STATUS", Map.of(
                        "orderNo", response.orderNo(),
                        "status", response.status(),
                        "message", response.message()
                ))),
                Map.of("orderNo", response.orderNo(), "status", response.status()),
                false,
                null
        );
    }

    public boolean canHandle(ChatSessionContext context, Map<String, Object> arguments) {
        return resolveOrderNoQuietly(context, arguments) != null;
    }

    private String resolveOrderNo(ToolExecutionRequest request) {
        String orderNo = resolveOrderNoQuietly(request.context(), request.arguments());
        if (orderNo == null || orderNo.isBlank()) {
            throw new BusinessException(ErrorCode.CHAT_INVALID_ARGUMENT, "缺少订单号");
        }
        return orderNo;
    }

    private String resolveOrderNoQuietly(ChatSessionContext context, Map<String, Object> arguments) {
        Object raw = arguments == null ? null : arguments.get("orderNo");
        if (raw != null && !String.valueOf(raw).isBlank()) {
            return String.valueOf(raw);
        }
        if (context != null && context.orderNo() != null && !context.orderNo().isBlank()) {
            return context.orderNo();
        }
        return null;
    }
}
