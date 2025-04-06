package com.deeplove.neighborhelp.pricingService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.pricing.serivce.api.domain.PriceSetting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface PriceSettingMapper extends BaseMapper<PriceSetting> {

    BigDecimal getAvgPriceByGeohashAndTag(@Param("geohash") String geohash,
                                          @Param("tagId") Long tagId,
                                          @Param("days") int days);
}
