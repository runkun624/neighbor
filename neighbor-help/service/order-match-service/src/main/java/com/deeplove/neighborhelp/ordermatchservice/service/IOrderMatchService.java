package com.deeplove.neighborhelp.ordermatchservice.service;

import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.deeplove.neighborhelp.ordermatch.service.api.model.MatchWorkerInput;
import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;

import java.util.List;
import java.util.Map;

public interface IOrderMatchService {
    /**
     * 邻工获取附近订单
     *
     * @param level 缩放级别
     * @param centGeoHash geohash
     * @return 附近订单列表，未要求分页
     */
    List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash);

    /**
     * 获取附近邻工，按照geohash区域分组返回
     *
     * @param level 缩放级别
     * @param centGeoHash geohash
     * @return key- geohash, value-本区域邻工列表
     */
    Map<String, List<WorkerVo>> getNearbyWorkerList(int level, String centGeoHash);

    /**
     * 根据输入获取匹配的邻工
     *
     * @param matchInput 输入
     * @return 匹配的邻工
     */
    List<WorkerVo> getMatchWorkerList(MatchWorkerInput matchInput);

    Map<Long, WorkerVo> getWorkerVo(List<Long> id);
}
