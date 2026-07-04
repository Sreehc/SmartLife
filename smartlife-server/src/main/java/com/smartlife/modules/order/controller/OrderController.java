package com.smartlife.modules.order.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.common.AuthenticatedUser;
import com.smartlife.common.annotation.CurrentUser;
import com.smartlife.modules.order.dto.OrderActionResponse;
import com.smartlife.modules.order.dto.OrderAfterSaleRequest;
import com.smartlife.modules.order.dto.OrderCreateRequest;
import com.smartlife.modules.order.dto.OrderDetailResponse;
import com.smartlife.modules.order.dto.OrderPreviewRequest;
import com.smartlife.modules.order.dto.OrderPreviewResponse;
import com.smartlife.modules.order.dto.OrderSummaryResponse;
import com.smartlife.modules.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/preview")
    public ApiResponse<OrderPreviewResponse> preview(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestBody OrderPreviewRequest request
    ) {
        return ApiResponse.success(orderService.preview(authenticatedUser.userId(), request));
    }

    @PostMapping
    public ApiResponse<OrderActionResponse> create(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @Valid @RequestBody OrderCreateRequest request
    ) {
        return ApiResponse.success(orderService.create(authenticatedUser.userId(), request));
    }

    @PostMapping("/{orderNo}/pay")
    public ApiResponse<OrderActionResponse> pay(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable String orderNo
    ) {
        return ApiResponse.success(orderService.pay(authenticatedUser.userId(), orderNo));
    }

    @PostMapping("/{orderNo}/cancel")
    public ApiResponse<OrderActionResponse> cancel(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable String orderNo
    ) {
        return ApiResponse.success(orderService.cancel(authenticatedUser.userId(), orderNo));
    }

    @PostMapping("/{orderNo}/after-sale")
    public ApiResponse<OrderActionResponse> afterSale(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable String orderNo,
            @Valid @RequestBody OrderAfterSaleRequest request
    ) {
        return ApiResponse.success(orderService.applyAfterSale(authenticatedUser.userId(), orderNo, request));
    }

    @GetMapping
    public ApiResponse<List<OrderSummaryResponse>> list(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(orderService.list(authenticatedUser.userId(), status));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<OrderDetailResponse> detail(
            @CurrentUser AuthenticatedUser authenticatedUser,
            @PathVariable String orderNo
    ) {
        return ApiResponse.success(orderService.detail(authenticatedUser.userId(), orderNo));
    }
}
