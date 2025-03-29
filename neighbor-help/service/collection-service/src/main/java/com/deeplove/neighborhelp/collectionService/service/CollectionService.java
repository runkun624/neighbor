package com.deeplove.neighborhelp.collectionService.service;

import com.deeplove.neighborhelp.collectionService.entity.Collection;

import java.util.List;

public interface CollectionService {

    List<Collection> getCollection(long userId);

    boolean addCollection(Collection collection);

    boolean cancelCollection(Collection collection);
}
