package com.smartlife.modules.chat.integration;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.chat.service.ChatMcpClient;
import java.util.Map;
import java.util.UUID;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 供 smartlife-ai 回调的内部工具接口（集成设计 §5.2）。
 *
 * <p>前缀 {@code /internal/chat-tools}，由 InternalTokenInterceptor 强制 X-Internal-Token
 * 校验、且不加 @CurrentUser 从而绕过 JWT（约束 C1/C2）。每个端点复用 ChatMcpClient，
 * 后者按工具名分发到各 ToolServer 并做参数白名单校验；涉及私有数据的工具（订单/售后）
 * 在 OrderService 内做 userId 归属校验（约束 C1）。
 */
@RestController
@RequestMapping("/internal/chat-tools")
public class ChatToolInternalController {

    private final ChatMcpClient chatMcpClient;

    public ChatToolInternalController(ChatMcpClient chatMcpClient) {
        this.chatMcpClient = chatMcpClient;
    }

    @PostMapping("/order-status")
    public ApiResponse<Map<String, Object>> orderStatus(@RequestBody InternalToolRequest request) {
        return execute("get_order_status", request);
    }

    @PostMapping("/after-sale")
    public ApiResponse<Map<String, Object>> afterSale(@RequestBody InternalToolRequest request) {
        return execute("create_after_sale_ticket", request);
    }

    @PostMapping("/coupons")
    public ApiResponse<Map<String, Object>> coupons(@RequestBody InternalToolRequest request) {
        return execute("list_coupons", request);
    }

    @PostMapping("/merchant")
    public ApiResponse<Map<String, Object>> merchant(@RequestBody InternalToolRequest request) {
        return execute("query_merchant", request);
    }

    @PostMapping("/reviews-summary")
    public ApiResponse<Map<String, Object>> reviewsSummary(@RequestBody InternalToolRequest request) {
        return execute("summarize_reviews", request);
    }

    @PostMapping("/posts")
    public ApiResponse<Map<String, Object>> posts(@RequestBody InternalToolRequest request) {
        return execute("search_posts", request);
    }

    @PostMapping("/guide-summary")
    public ApiResponse<Map<String, Object>> guideSummary(@RequestBody InternalToolRequest request) {
        return execute("get_guide_summary", request);
    }

    @PostMapping("/rankings")
    public ApiResponse<Map<String, Object>> rankings(@RequestBody InternalToolRequest request) {
        return execute("list_rankings", request);
    }

    private ApiResponse<Map<String, Object>> execute(String toolName, InternalToolRequest request) {
        ToolExecutionRequest toolRequest = new ToolExecutionRequest(
                null,
                request.userId(),
                "internal-" + UUID.randomUUID(),
                toolName,
                request.arguments(),
                null
        );
        ToolExecutionResult result = chatMcpClient.execute(toolRequest);
        return ApiResponse.success(result.rawResult());
    }
}
