package com.deeplove.neighborhelp.recommendService.interfaces.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RecommendWorkerDto {
    @NotBlank(message = "推荐的邻工id不能为空")
    private long workerId;
}
