package com.deeplove.neighborhelp.ordermatchservice.service;

import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;

import java.util.List;
import java.util.Map;

public interface IOrderMatchService {
    List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash);

    Map<String, List<WorkerVo>> getNearbyWorkerList(int level, String centGeoHash);
}
