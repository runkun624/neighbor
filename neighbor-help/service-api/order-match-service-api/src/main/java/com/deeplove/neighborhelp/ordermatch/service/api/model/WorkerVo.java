package com.deeplove.neighborhelp.ordermatch.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 匹配接口输出的邻工类型
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WorkerVo {
    private Long userId;
    private Set<Integer> skills;
    private String sex;
    private String age;
    private String avatar;
    private Double comment;
    private Double[] distance;
    private String geoHash;
}
