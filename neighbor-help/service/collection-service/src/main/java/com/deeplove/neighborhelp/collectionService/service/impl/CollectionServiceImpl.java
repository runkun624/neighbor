package com.deeplove.neighborhelp.collectionService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.deeplove.neighborhelp.collectionService.entity.Collection;
import com.deeplove.neighborhelp.collectionService.mapper.CollectionMapper;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollectionServiceImpl implements CollectionService {
    @Autowired
    private CollectionMapper collectionMapper;

    @Override
    public List<Collection> getCollection(long userId) {
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, userId);
        return collectionMapper.selectList(queryWrapper);
    }

    @Override
    public boolean addCollection(Collection collection) {
        return 1 == collectionMapper.insert(collection);
    }

    @Override
    public boolean cancelCollection(Collection collection) {
        return 1 == collectionMapper.update(collection, new UpdateWrapper<Collection>().eq("id", collection.getId()));
    }
}
