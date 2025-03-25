package com.deeplove.neighborhelp.ordermatchservice.service;

import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;

import java.util.List;

public interface IOrderMatchService {
    List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash);
}
