package com.deeplove.neighborhelp.recommendService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.deeplove.neighborhelp.recommendService.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.mapper.RecommendMapper;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecommendServiceImpl implements RecommendService {
    @Autowired
    private RecommendMapper collectionMapper;

    @Override
    public List<Recommend> getRecommend(long userId) {
        LambdaQueryWrapper<Recommend> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recommend::getUserId, userId);
        return collectionMapper.selectList(queryWrapper);
    }

    @Override
    public boolean addRecommend(Recommend collection) {
        return 1 == collectionMapper.insert(collection);
    }

    @Override
    public boolean cancelRecommend(Recommend collection) {
        return 1 == collectionMapper.update(collection, new UpdateWrapper<Recommend>().eq("id", collection.getId()));
    }
}
