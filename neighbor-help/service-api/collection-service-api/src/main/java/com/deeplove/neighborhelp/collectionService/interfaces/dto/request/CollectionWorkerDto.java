package com.deeplove.neighborhelp.collectionService.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CollectionWorkerDto {
    @NotBlank(message = "收藏的邻工id不能为空")
    private long workerId;
}
