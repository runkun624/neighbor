package com.deeplove.neighborhelp.pricingService.service;

import com.deeplove.neighborhelp.pricing.serivce.api.domain.PriceSetting;
import com.deeplove.neighborhelp.pricing.serivce.api.vo.PricingRequestVo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;


public interface IPricingService{


    Integer getMinFeeByCityCode(int cityCode);

    Long getPriceByGeohashAndTag(PricingRequestVo pricingRequestVo);

    List<PriceSetting> getAllPriceSettings();

    void addPriceSetting(PriceSetting priceSetting);

    void updatePriceSettingByCityCode(int cityCode, Integer minFee);

    void deletePriceSettingByCityCode(int cityCode);
}
