package com.smartlife.modules.home.service;

import com.smartlife.modules.content.dto.ContentCardResponse;
import com.smartlife.modules.content.mapper.ContentMapper;
import com.smartlife.modules.home.dto.BenefitCardResponse;
import com.smartlife.modules.home.dto.CategoryGridItemResponse;
import com.smartlife.modules.home.dto.HomeChannelResponse;
import com.smartlife.modules.home.dto.HomeFeedItemResponse;
import com.smartlife.modules.home.dto.HomeFeedResponse;
import com.smartlife.modules.home.dto.RankingCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.service.MerchantService;
import com.smartlife.modules.ranking.mapper.RankingMapper;
import java.util.ArrayList;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class HomeService {

    private final ContentMapper contentMapper;
    private final RankingMapper rankingMapper;
    private final MerchantService merchantService;

    public HomeService(
            ContentMapper contentMapper,
            RankingMapper rankingMapper,
            MerchantService merchantService
    ) {
        this.contentMapper = contentMapper;
        this.rankingMapper = rankingMapper;
        this.merchantService = merchantService;
    }

    public List<HomeChannelResponse> getChannels(String activeKey) {
        return List.of(
                new HomeChannelResponse("follow", "关注", "follow".equals(activeKey)),
                new HomeChannelResponse("city", "当前城市", "city".equals(activeKey)),
                new HomeChannelResponse("nearby", "附近", "nearby".equals(activeKey)),
                new HomeChannelResponse("hot", "热点", "hot".equals(activeKey)),
                new HomeChannelResponse("food", "美食", "food".equals(activeKey))
        );
    }

    @Cacheable(cacheNames = "home-feed", key = "#cityId + ':' + #pageNo + ':' + #pageSize")
    public HomeFeedResponse getFeed(Long cityId, int pageNo, int pageSize) {
        List<ContentCardResponse> contents = contentMapper.findFeedByCityId(cityId, (pageNo - 1) * pageSize, pageSize);
        List<RankingCardResponse> rankings = rankingMapper.findTopByCityId(cityId);
        List<MerchantCardResponse> merchants = merchantService.search(cityId, null, null, null, null, "recommend", 1, 4);

        List<HomeFeedItemResponse> items = new ArrayList<>();
        if (!rankings.isEmpty()) {
            items.add(new HomeFeedItemResponse("RANKING", "ranking-" + rankings.get(0).id(), null, rankings.get(0), null, null));
        }
        items.add(new HomeFeedItemResponse(
                "BENEFIT",
                "benefit-free-trial",
                null,
                null,
                new BenefitCardResponse(1L, "限时福利", "本周高分店铺免费试吃", "今晚可用", merchants.isEmpty() ? null : String.valueOf(merchants.get(0).getId())),
                null
        ));
        for (ContentCardResponse content : contents) {
            items.add(new HomeFeedItemResponse("CONTENT", "content-" + content.id(), content, null, null, null));
        }
        for (MerchantCardResponse merchant : merchants) {
            items.add(new HomeFeedItemResponse("MERCHANT", "merchant-" + merchant.getId(), null, null, null, merchant));
        }

        return new HomeFeedResponse(
                categoryGrid(),
                rankings,
                List.of(
                        new BenefitCardResponse(1L, "免费试", "附近新店首单福利", "0元抢", merchants.isEmpty() ? null : String.valueOf(merchants.get(0).getId())),
                        new BenefitCardResponse(2L, "限时团", "晚市双人套餐低至 7 折", "今晚可用", merchants.size() > 1 ? String.valueOf(merchants.get(1).getId()) : null)
                ),
                items,
                pageNo,
                pageSize,
                contents.size() >= pageSize
        );
    }

    private List<CategoryGridItemResponse> categoryGrid() {
        return List.of(
                new CategoryGridItemResponse(1L, "美食", "icon-food", "food"),
                new CategoryGridItemResponse(2L, "咖啡", "icon-coffee", "coffee"),
                new CategoryGridItemResponse(3L, "玩乐", "icon-play", "play"),
                new CategoryGridItemResponse(4L, "景点", "icon-spot", "spot"),
                new CategoryGridItemResponse(5L, "夜生活", "icon-night", "night"),
                new CategoryGridItemResponse(6L, "甜品", "icon-dessert", "dessert"),
                new CategoryGridItemResponse(7L, "新店", "icon-new", "new"),
                new CategoryGridItemResponse(8L, "约会", "icon-date", "date")
        );
    }
}
