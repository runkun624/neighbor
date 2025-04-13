package com.deeplove.neighborhelp.collectionService.interfaces.vo;

import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;
import lombok.Data;

import java.util.List;

@Data
public class CollectionDetailListVo {
    List<WorkerIdDetail> divisionDtoList;
}
