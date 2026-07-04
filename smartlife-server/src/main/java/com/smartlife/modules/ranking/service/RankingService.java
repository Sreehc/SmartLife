package com.smartlife.modules.ranking.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.infrastructure.security.OptionalAuthenticatedUserResolver;
import com.smartlife.modules.content.dto.ContentFeedItemResponse;
import com.smartlife.modules.content.dto.RelatedMerchantSummaryResponse;
import com.smartlife.modules.content.service.ContentAssembler;
import com.smartlife.modules.ranking.dto.RankingBoardRecord;
import com.smartlife.modules.ranking.dto.RankingDetailItemResponse;
import com.smartlife.modules.ranking.dto.RankingListItemResponse;
import com.smartlife.modules.ranking.dto.RankingMerchantRecord;
import com.smartlife.modules.ranking.mapper.RankingMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RankingService {

    private final RankingMapper rankingMapper;
    private final ContentAssembler contentAssembler;
    private final OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver;

    public RankingService(
            RankingMapper rankingMapper,
            ContentAssembler contentAssembler,
            OptionalAuthenticatedUserResolver optionalAuthenticatedUserResolver
    ) {
        this.rankingMapper = rankingMapper;
        this.contentAssembler = contentAssembler;
        this.optionalAuthenticatedUserResolver = optionalAuthenticatedUserResolver;
    }

    public List<RankingListItemResponse> list(Long cityId, String boardType) {
        return rankingMapper.findBoards(cityId, boardType).stream()
                .map(board -> {
                    List<ContentFeedItemResponse> featured = contentAssembler.loadContentItemsByIds(
                            rankingMapper.findTopGuideIdsByBoardId(board.id()),
                            null
                    );
                    ContentFeedItemResponse topGuide = featured.isEmpty() ? null : featured.get(0);
                    return new RankingListItemResponse(
                            board.id(),
                            board.boardType(),
                            board.title(),
                            board.summary(),
                            board.topMerchantId(),
                            board.topMerchantName(),
                            topGuide == null ? null : topGuide.id(),
                            topGuide == null ? null : topGuide.title()
                    );
                })
                .toList();
    }

    public RankingDetailItemResponse detail(Long boardId, String authorizationHeader) {
        RankingBoardRecord board = rankingMapper.findBoardRecordById(boardId);
        if (board == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "榜单不存在");
        }

        Long viewerUserId = optionalAuthenticatedUserResolver.resolveUserId(authorizationHeader);
        List<RelatedMerchantSummaryResponse> topMerchants = rankingMapper.findBoardMerchants(boardId).stream()
                .map(this::toMerchantSummary)
                .toList();
        List<ContentFeedItemResponse> featuredContents = contentAssembler.loadContentItemsByIds(
                rankingMapper.findTopGuideIdsByBoardId(boardId),
                viewerUserId
        );

        return new RankingDetailItemResponse(
                board.id(),
                board.boardType(),
                board.title(),
                board.summary(),
                topMerchants,
                featuredContents
        );
    }

    public List<com.smartlife.modules.home.dto.RankingCardResponse> findCardsByIds(List<Long> boardIds) {
        if (boardIds == null || boardIds.isEmpty()) {
            return List.of();
        }
        return boardIds.stream()
                .map(rankingMapper::findById)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    private RelatedMerchantSummaryResponse toMerchantSummary(RankingMerchantRecord record) {
        return new RelatedMerchantSummaryResponse(record.merchantId(), record.merchantName());
    }
}
