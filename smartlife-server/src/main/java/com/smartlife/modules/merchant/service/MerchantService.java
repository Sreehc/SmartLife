package com.smartlife.modules.merchant.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.content.dto.ContentCardResponse;
import com.smartlife.modules.content.mapper.ContentMapper;
import com.smartlife.modules.home.dto.RankingCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.dto.MerchantDetailBaseData;
import com.smartlife.modules.merchant.dto.MerchantDetailResponse;
import com.smartlife.modules.merchant.dto.MerchantReviewKeywordResponse;
import com.smartlife.modules.merchant.dto.MerchantReviewResponse;
import com.smartlife.modules.merchant.dto.MerchantReviewSummaryResponse;
import com.smartlife.modules.merchant.mapper.MerchantMapper;
import com.smartlife.modules.profile.service.ProfileService;
import com.smartlife.modules.ranking.mapper.RankingMapper;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class MerchantService {

    private final MerchantMapper merchantMapper;
    private final ContentMapper contentMapper;
    private final RankingMapper rankingMapper;
    private final ProfileService profileService;

    public MerchantService(
            MerchantMapper merchantMapper,
            ContentMapper contentMapper,
            RankingMapper rankingMapper,
            ProfileService profileService
    ) {
        this.merchantMapper = merchantMapper;
        this.contentMapper = contentMapper;
        this.rankingMapper = rankingMapper;
        this.profileService = profileService;
    }

    public List<MerchantCardResponse> search(
            Long cityId,
            String keyword,
            Long districtId,
            Long categoryId,
            String priceRange,
            String sort,
            int pageNo,
            int pageSize
    ) {
        return merchantMapper.search(
                cityId,
                keyword,
                districtId,
                categoryId,
                priceRange,
                sort,
                (pageNo - 1) * pageSize,
                pageSize
        );
    }

    @Cacheable(cacheNames = "merchant-detail", key = "#merchantId")
    public MerchantDetailResponse getDetail(Long merchantId, Long viewerUserId) {
        MerchantDetailBaseData detailBase = merchantMapper.findDetailBaseById(merchantId);
        MerchantCardResponse merchantCard = merchantMapper.findCardById(merchantId);
        if (detailBase == null || merchantCard == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }

        MerchantReviewSummaryResponse reviewSummary = getReviewSummary(merchantId);
        List<ContentCardResponse> relatedContents = contentMapper.findByMerchantId(merchantId);
        List<MerchantReviewResponse> reviews = merchantMapper.findReviewsByMerchantId(merchantId);
        List<MerchantCardResponse> similarMerchants = merchantMapper.findSimilarByMerchantId(merchantId);
        List<RankingCardResponse> rankings = rankingMapper.findTopByCityId(extractCityId(relatedContents));

        MerchantDetailResponse response = new MerchantDetailResponse(
                detailBase.id(),
                detailBase.name(),
                List.of(
                        detailBase.cover(),
                        detailBase.cover().replace("cover", "scene"),
                        detailBase.cover().replace("cover", "night")
                ),
                detailBase.rating(),
                detailBase.saleCount(),
                detailBase.avgPrice(),
                detailBase.distanceText(),
                detailBase.businessStatus(),
                detailBase.address(),
                merchantCard.getTags(),
                merchantMapper.findCouponsByMerchantId(merchantId),
                reviewSummary,
                relatedContents,
                reviews,
                similarMerchants,
                rankings
        );
        if (viewerUserId != null) {
            profileService.recordBrowse(viewerUserId, "MERCHANT", detailBase.id(), detailBase.id(), detailBase.cover(), detailBase.name());
        }
        return response;
    }

    @Cacheable(cacheNames = "merchant-review-summary", key = "#merchantId")
    public MerchantReviewSummaryResponse getReviewSummary(Long merchantId) {
        MerchantCardResponse merchant = merchantMapper.findCardById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }

        List<MerchantReviewResponse> reviews = merchantMapper.findReviewsByMerchantId(merchantId);
        return new MerchantReviewSummaryResponse(
                merchant.getName() + " 的环境氛围和出品稳定度反馈较好，适合朋友聚餐或轻约会。",
                List.of(
                        new MerchantReviewKeywordResponse("环境好", 46),
                        new MerchantReviewKeywordResponse("适合拍照", 31),
                        new MerchantReviewKeywordResponse("性价比高", 28)
                ),
                reviews.size()
        );
    }

    public List<MerchantReviewResponse> getReviews(Long merchantId) {
        MerchantCardResponse merchant = merchantMapper.findCardById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        return merchantMapper.findReviewsByMerchantId(merchantId);
    }

    private Long extractCityId(List<ContentCardResponse> relatedContents) {
        if (!relatedContents.isEmpty()) {
            return 1L;
        }
        return 1L;
    }
}
