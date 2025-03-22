package com.deeplove.neighborhelp.ordermatch.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 匹配接口入参
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchWorkerInput {
    private Set<Integer> skills;
    private long distance;
    private String geoHash;
}
