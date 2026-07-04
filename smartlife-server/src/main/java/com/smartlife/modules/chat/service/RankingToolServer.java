package com.smartlife.modules.chat.service;

import com.smartlife.modules.chat.dto.ChatCardPayload;
import com.smartlife.modules.chat.dto.ToolExecutionRequest;
import com.smartlife.modules.chat.dto.ToolExecutionResult;
import com.smartlife.modules.ranking.dto.RankingListItemResponse;
import com.smartlife.modules.ranking.service.RankingService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class RankingToolServer {

    private final RankingService rankingService;

    public RankingToolServer(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    public ToolExecutionResult listRankings(ToolExecutionRequest request) {
        Long cityId = request.context() == null ? null : 1L;
        String boardType = request.arguments() == null ? null : (String) request.arguments().get("boardType");
        List<RankingListItemResponse> boards = rankingService.list(cityId, boardType).stream().limit(3).toList();
        if (boards.isEmpty()) {
            return new ToolExecutionResult(
                    "list_rankings",
                    "当前城市暂时没有可展示的榜单信息。",
                    "TEXT",
                    List.of(),
                    Map.of("count", 0),
                    false,
                    null
            );
        }
        List<ChatCardPayload> cards = boards.stream()
                .map(board -> new ChatCardPayload("RANKING", Map.of(
                        "boardId", board.id(),
                        "boardType", board.boardType(),
                        "title", board.title(),
                        "summary", board.summary(),
                        "topMerchantName", board.topMerchantName()
                )))
                .toList();
        String content = "我整理了当前可参考的榜单，优先展示热度和口碑更高的榜单入口。";
        return new ToolExecutionResult(
                "list_rankings",
                content,
                "TEXT_WITH_CARD",
                cards,
                Map.of("count", boards.size()),
                false,
                null
        );
    }
}
