package com.smartlife.modules.chat.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlife.config.SmartLifeProperties;
import com.smartlife.modules.chat.dto.ChatSessionContext;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.chat.entity.AiToolCallLogEntity;
import com.smartlife.modules.chat.mapper.ChatMapper;
import com.smartlife.modules.chat.service.ChatHostService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * SmartLifeAiChatDelegate 降级链路单元测试（M1-B，验证约束 C4/C5/C6）。
 *
 * <p>纯 JVM 测试，用 Mockito mock 掉 client / chatHostService / chatMapper，
 * 不依赖真实 smartlife-ai、DB 或网络。
 */
class SmartLifeAiChatDelegateTest {

    private SmartLifeAiClient client;
    private ChatHostService chatHostService;
    private ChatMapper chatMapper;
    private SmartLifeProperties properties;
    private SmartLifeAiChatDelegate delegate;

    private final ChatSessionContext context =
            new ChatSessionContext(55L, "楠火锅", 4021L, "SO20260704", "ORDER_DETAIL");

    @BeforeEach
    void setUp() {
        client = Mockito.mock(SmartLifeAiClient.class);
        chatHostService = Mockito.mock(ChatHostService.class);
        chatMapper = Mockito.mock(ChatMapper.class);
        properties = new SmartLifeProperties();
        properties.getSmartlifeAi().setEnabled(true);
        delegate = new SmartLifeAiChatDelegate(
                client, chatHostService, chatMapper, properties, new ObjectMapper());
    }

    private ToolExecutionResult ruleResult() {
        return new ToolExecutionResult(
                "get_order_status", "规则客服回复", "TEXT",
                List.of(), Map.of("source", "RULE"), false, null);
    }

    @Test
    void aiSuccess_usesAiResponse_andLogsSuccess() {
        SmartLifeAiChatResponse aiResp = new SmartLifeAiChatResponse(
                "42", "AI 智能回复", "get_order_status", "billing",
                false, 120.0, true, Map.of("orderNo", "SO20260704", "status", "PAID"));
        when(client.chat(any())).thenReturn(aiResp);

        AiReplyOutcome outcome = delegate.reply(42L, 10086L, context, "我的订单到哪了");

        assertThat(outcome.callStatus()).isEqualTo("SUCCESS");
        assertThat(outcome.result().content()).isEqualTo("AI 智能回复");
        // 方案 2：structured_data → ORDER_STATUS 卡片
        assertThat(outcome.result().messageType()).isEqualTo("TEXT_WITH_CARD");
        assertThat(outcome.result().cards()).hasSize(1);
        assertThat(outcome.result().cards().get(0).cardType()).isEqualTo("ORDER_STATUS");
        // 成功时不走规则客服（C5：仅在不可用时降级）
        verify(chatHostService, never()).reply(anyLong(), anyLong(), any(), any());
        // 审计写入 SUCCESS
        ArgumentCaptor<AiToolCallLogEntity> captor = ArgumentCaptor.forClass(AiToolCallLogEntity.class);
        verify(chatMapper).insertToolCallLog(captor.capture());
        assertThat(captor.getValue().getCallStatus()).isEqualTo("SUCCESS");
        assertThat(captor.getValue().isFallbackUsed()).isFalse();
    }

    @Test
    void aiUnavailable_degradesToRuleBased_andLogsDegraded() {
        when(client.chat(any()))
                .thenThrow(new SmartLifeAiUnavailableException("超时"));
        when(chatHostService.reply(anyLong(), anyLong(), any(), any()))
                .thenReturn(ruleResult());

        AiReplyOutcome outcome = delegate.reply(42L, 10086L, context, "我的订单到哪了");

        // C5：AI 不可用无感回落规则客服
        assertThat(outcome.result().content()).isEqualTo("规则客服回复");
        // C6：降级记 DEGRADED
        assertThat(outcome.callStatus()).isEqualTo("DEGRADED");
        verify(chatHostService).reply(eq(42L), eq(10086L), any(), eq("我的订单到哪了"));
        ArgumentCaptor<AiToolCallLogEntity> captor = ArgumentCaptor.forClass(AiToolCallLogEntity.class);
        verify(chatMapper).insertToolCallLog(captor.capture());
        assertThat(captor.getValue().getCallStatus()).isEqualTo("DEGRADED");
        assertThat(captor.getValue().isFallbackUsed()).isTrue();
    }

    @Test
    void disabled_skipsAi_usesRuleBased_noAiLog() {
        properties.getSmartlifeAi().setEnabled(false);
        when(chatHostService.reply(anyLong(), anyLong(), any(), any()))
                .thenReturn(ruleResult());

        AiReplyOutcome outcome = delegate.reply(42L, 10086L, context, "你好");

        assertThat(outcome.callStatus()).isEqualTo("SUCCESS");
        assertThat(outcome.result().content()).isEqualTo("规则客服回复");
        // enabled=false：完全不调用 AI（等同今天的纯规则客服）
        verify(client, never()).chat(any());
        // 关闭态不写 AI 审计
        verify(chatMapper, never()).insertToolCallLog(any());
    }
}
