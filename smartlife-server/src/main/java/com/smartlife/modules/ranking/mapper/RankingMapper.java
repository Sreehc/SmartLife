package com.smartlife.modules.ranking.mapper;

import com.smartlife.modules.home.dto.RankingCardResponse;
import com.smartlife.modules.ranking.dto.RankingBoardRecord;
import com.smartlife.modules.ranking.dto.RankingMerchantRecord;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RankingMapper {

    List<RankingCardResponse> findTopByCityId(@Param("cityId") Long cityId);

    RankingCardResponse findById(@Param("boardId") Long boardId);

    List<RankingBoardRecord> findBoards(
            @Param("cityId") Long cityId,
            @Param("boardType") String boardType
    );

    RankingBoardRecord findBoardRecordById(@Param("boardId") Long boardId);

    List<RankingMerchantRecord> findBoardMerchants(@Param("boardId") Long boardId);

    List<Long> findTopGuideIdsByBoardId(@Param("boardId") Long boardId);
}
