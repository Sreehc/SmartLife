package com.smartlife.modules.map.service;

import com.smartlife.common.BusinessException;
import com.smartlife.common.ErrorCode;
import com.smartlife.modules.map.dto.MapMerchantDrawerResponse;
import com.smartlife.modules.map.dto.MapPoiResponse;
import com.smartlife.modules.merchant.dto.MerchantCardResponse;
import com.smartlife.modules.merchant.mapper.MerchantMapper;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class MapService {

    private final MerchantMapper merchantMapper;

    public MapService(MerchantMapper merchantMapper) {
        this.merchantMapper = merchantMapper;
    }

    public List<MapPoiResponse> getPois(Long cityId, String category) {
        return merchantMapper.findPois(cityId, category);
    }

    @Cacheable(cacheNames = "map-drawer", key = "#merchantId")
    public MapMerchantDrawerResponse getDrawer(Long merchantId) {
        MerchantCardResponse merchant = merchantMapper.findCardById(merchantId);
        if (merchant == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "商户不存在");
        }
        return new MapMerchantDrawerResponse(
                merchant,
                merchant.getDistanceText(),
                merchant.getRating(),
                merchant.getAvgPrice(),
                merchant.getCouponBrief()
        );
    }
}
