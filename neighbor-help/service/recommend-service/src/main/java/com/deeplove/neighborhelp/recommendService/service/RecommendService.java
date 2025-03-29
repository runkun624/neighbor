package com.deeplove.neighborhelp.recommendService.service;


import com.deeplove.neighborhelp.recommendService.entity.Recommend;

import java.util.List;

public interface RecommendService {

    List<Recommend> getRecommend(long userId);

    boolean addRecommend(Recommend collection);

    boolean cancelRecommend(Recommend collection);
}
