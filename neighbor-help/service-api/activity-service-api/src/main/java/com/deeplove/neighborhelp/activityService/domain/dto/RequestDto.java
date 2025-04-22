package com.deeplove.neighborhelp.activityService.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestDto {
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long activityId;
}
