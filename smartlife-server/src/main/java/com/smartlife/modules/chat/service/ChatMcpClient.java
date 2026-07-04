package com.smartlife.modules.chat.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ChatMcpClient {

    private final MerchantToolServer merchantToolServer;
    private final OrderToolServer orderToolServer;
    private final ContentToolServer contentToolServer;
    private final RankingToolServer rankingToolServer;

    public ChatMcpClient(
            MerchantToolServer merchantToolServer,
            OrderToolServer orderToolServer,
            ContentToolServer contentToolServer,
            RankingToolServer rankingToolServer
    ) {
        this.merchantToolServer = merchantToolServer;
        this.orderToolServer = orderToolServer;
        this.contentToolServer = contentToolServer;
        this.rankingToolServer = rankingToolServer;
    }

    public ToolExecutionResult execute(ToolExecutionRequest request) {
        ensureWhitelistedArguments(request.toolName(), request.arguments());
        return switch (request.toolName()) {
            case "query_merchant" -> merchantToolServer.queryMerchant(request);
            case "list_coupons" -> merchantToolServer.listCoupons(request);
            case "search_reviews", "summarize_reviews" -> {
                if ("search_reviews".equals(request.toolName())) {
                    yield merchantToolServer.searchReviews(request);
                }
                yield merchantToolServer.summarizeReviews(request);
            }
            case "get_order_status" -> orderToolServer.getOrderStatus(request);
            case "create_after_sale_ticket" -> orderToolServer.createAfterSaleTicket(request);
            case "search_posts" -> contentToolServer.searchPosts(request);
            case "get_guide_summary" -> contentToolServer.getGuideSummary(request);
            case "list_rankings" -> rankingToolServer.listRankings(request);
            default -> throw new BusinessException(ErrorCode.CHAT_INVALID_ARGUMENT, "不支持的客服工具");
        };
    }

    private void ensureWhitelistedArguments(String toolName, Map<String, Object> arguments) {
        if (arguments == null || arguments.isEmpty()) {
            return;
        }
        for (String key : arguments.keySet()) {
            boolean allowed = switch (toolName) {
                case "query_merchant", "list_coupons", "search_reviews", "summarize_reviews", "search_posts" ->
                        "merchantId".equals(key) || "keyword".equals(key) || "cityId".equals(key);
                case "get_order_status" -> "orderNo".equals(key);
                case "create_after_sale_ticket" -> "orderNo".equals(key) || "reason".equals(key);
                case "get_guide_summary" -> "postId".equals(key) || "merchantId".equals(key);
                case "list_rankings" -> "boardType".equals(key) || "cityId".equals(key) || "categoryId".equals(key);
                default -> false;
            };
            if (!allowed) {
                throw new BusinessException(ErrorCode.CHAT_INVALID_ARGUMENT, "客服工具参数不合法");
            }
        }
    }
}
