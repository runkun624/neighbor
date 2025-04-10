package com.deeplove.neighborhelp.order.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author wangxinran1
 * @Date 2025/4/7 21:58
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DelayOrderDetail {
    private Long id;
    private String orderSn;
    private List<String> tags;
    private LocalDateTime startTime;
}
