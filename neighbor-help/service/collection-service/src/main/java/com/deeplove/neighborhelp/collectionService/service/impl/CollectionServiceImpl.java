package com.deeplove.neighborhelp.collectionService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.vo.CollectionListVo;
import com.deeplove.neighborhelp.collectionService.mapper.CollectionMapper;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CollectionServiceImpl implements CollectionService {
    @Autowired
    private CollectionMapper collectionMapper;

    @Override
    public R<CollectionListVo> getCollection(long userId) {
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, userId);
        CollectionListVo collectionListVo = new CollectionListVo();
        collectionListVo.setDivisionDtoList(collectionMapper.selectList(queryWrapper));
        return R.ok(collectionListVo);
    }

    @Override
    public R addCollection(Collection collection) {
        if (1 == collectionMapper.insert(collection)) {
            return R.ok();
        } else {
            return R.fail();
        }
    }

    @Override
    public R cancelCollection(Collection collection) {
        if (1 == collectionMapper.update(collection, new UpdateWrapper<Collection>().eq("id", collection.getId()))) {
            return R.ok();
        } else {
            return R.fail();
        }
    }
}
