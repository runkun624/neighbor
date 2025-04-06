package com.deeplove.neighborhelp.pricing.serivce.api.vo;

import lombok.Data;
import java.util.List;

/**
 * 地理位置 + 技能标签 请求 VO
 */
@Data
public class PricingRequestVo {
    
    /**
     * GeoHash 编码
     */
    private String geohash;

    /**
     * 技能标签 ID 列表
     */
    private List<Long> tagIds;
}
