package com.deeplove.neighborhelp.pricingService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.pricing.serivce.api.domain.PriceSetting;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PriceSettingMapper extends BaseMapper<PriceSetting> {
}
