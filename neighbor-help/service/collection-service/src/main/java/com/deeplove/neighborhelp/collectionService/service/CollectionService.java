package com.deeplove.neighborhelp.collectionService.service;

import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.vo.CollectionListVo;
import com.ruoyi.common.core.domain.R;


public interface CollectionService {

    R<CollectionListVo> getCollection(long userId);

    R addCollection(Collection collection);

    R cancelCollection(Collection collection);
}
