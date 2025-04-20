package com.deeplove.neighborhelp.ordermatch.service.api.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * 匹配接口输出的邻工类型
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkerVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String userName;
    private List<String> skills;
    private String sex;
    private String age;
    private String avatar;
    private BigDecimal finalScore;
    // 经纬度
    private Double[] distance;
    private String geoHash;
    private String phone;
}
