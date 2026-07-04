package com.smartlife.modules.merchant.mapper;

import com.smartlife.modules.map.dto.MapPoiResponse;
import com.smartlife.modules.merchant.dto.CouponCardResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.dto.MerchantDetailBaseData;
import com.smartlife.modules.merchant.dto.MerchantReviewResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MerchantMapper {

    List<MerchantCardResponse> search(
            @Param("cityId") Long cityId,
            @Param("keyword") String keyword,
            @Param("districtId") Long districtId,
            @Param("categoryId") Long categoryId,
            @Param("priceRange") String priceRange,
            @Param("sort") String sort,
            @Param("offset") int offset,
            @Param("limit") int limit
    );

    MerchantCardResponse findCardById(@Param("merchantId") Long merchantId);

    MerchantDetailBaseData findDetailBaseById(@Param("merchantId") Long merchantId);

    List<MerchantCardResponse> findSimilarByMerchantId(@Param("merchantId") Long merchantId);

    List<MerchantCardResponse> findCardsByIds(@Param("merchantIds") List<Long> merchantIds);

    List<String> findTagsByMerchantId(@Param("merchantId") Long merchantId);

    List<CouponCardResponse> findCouponsByMerchantId(@Param("merchantId") Long merchantId);

    List<MerchantReviewResponse> findReviewsByMerchantId(@Param("merchantId") Long merchantId);

    List<MapPoiResponse> findPois(
            @Param("cityId") Long cityId,
            @Param("category") String category
    );
}
