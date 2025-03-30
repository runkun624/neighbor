package com.deeplove.neighborhelp.collectionService.interfaces.vo;

import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import lombok.Data;

import java.util.List;

@Data
public class CollectionListVo {
    List<Collection> divisionDtoList;
}
