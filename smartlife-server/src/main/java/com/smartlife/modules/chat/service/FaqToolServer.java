package com.smartlife.modules.chat.service;

import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class FaqToolServer {

    public ToolExecutionResult fallback(String toolName, String question) {
        String normalized = question == null ? "" : question.trim();
        String answer;
        if (normalized.contains("退款") || normalized.contains("售后")) {
            answer = "如订单已支付且尚未核销，可以在订单详情里发起售后申请；如果已核销，当前不支持线上直接退款，建议转人工继续处理。";
        } else if (normalized.contains("核销")) {
            answer = "支付成功后会在订单详情生成核销码，到店后向商家出示即可完成核销。";
        } else if (normalized.contains("优惠") || normalized.contains("券")) {
            answer = "当前暂时无法获取实时优惠信息，你可以先查看商户详情中的优惠区，或稍后重试客服查询。";
        } else {
            answer = "暂时无法获取实时信息，你可以换个问法继续咨询，或者选择转人工处理。";
        }
        return new ToolExecutionResult(
                toolName == null ? "faq_fallback" : toolName,
                answer,
                "TEXT",
                List.of(),
                Map.of("source", "FAQ"),
                true,
                "FAQ_FALLBACK"
        );
    }

    public ToolExecutionResult unsupported(String question) {
        String content = "这个问题当前超出客服的可回答范围，我可以继续帮你查询商户、优惠券、订单、评论、榜单和内容推荐；如果需要更复杂处理，建议转人工。";
        return new ToolExecutionResult(
                "faq_fallback",
                content,
                "TEXT",
                List.of(),
                Map.of("source", "BOUNDARY", "question", question),
                true,
                "OUT_OF_SCOPE"
        );
    }
}
