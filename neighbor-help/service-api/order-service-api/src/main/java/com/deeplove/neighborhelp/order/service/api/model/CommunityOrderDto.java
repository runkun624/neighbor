package com.deeplove.neighborhelp.order.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author wangxinran1
 * @Date 2025/3/30 11:24
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommunityOrderDto extends CommunityOrder {
    // 纬度
    private double latitude;
    // 经度
    private double longitude;

    // 技能列表
    private List<String> skillIds;
}
