package com.smartlife.modules.ranking.controller;

import com.smartlife.common.ApiResponse;
import com.smartlife.modules.ranking.dto.RankingDetailItemResponse;
import com.smartlife.modules.ranking.dto.RankingListItemResponse;
import com.smartlife.modules.ranking.service.RankingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/rankings")
public class RankingController {

    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping
    public ApiResponse<List<RankingListItemResponse>> list(
            @RequestParam(required = false) Long cityId,
            @RequestParam(required = false) String boardType
    ) {
        return ApiResponse.success(rankingService.list(cityId, boardType));
    }

    @GetMapping("/{boardId}")
    public ApiResponse<RankingDetailItemResponse> detail(
            @PathVariable Long boardId,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.success(rankingService.detail(boardId, authorization));
    }
}
