package com.deeplove.neighborhelp.pricingService.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.neighborhelp.pricing.serivce.api.domain.PriceSetting;
import com.deeplove.neighborhelp.pricingService.mapper.PriceSettingMapper;
import com.deeplove.neighborhelp.pricingService.service.IPricingService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class PricingServiceImpl implements IPricingService {

    @Resource
    private PriceSettingMapper priceSettingMapper;

    @Override
    public Integer getMinFeeByCityCode(int cityCode) {
        LambdaQueryWrapper<PriceSetting> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PriceSetting::getCityCode, cityCode);
        PriceSetting priceSetting = priceSettingMapper.selectOne(queryWrapper);
        return priceSetting.getMinFee();
    }
    //order表 获取geohash字段，orderId
    //order_tag表orderId和tagId
    //work_service_evidence 表 获取geohash 字段，orderId
    //user_transaction_record 表 获取money 字段,orderId
    //(geohash,tag)->money


}
