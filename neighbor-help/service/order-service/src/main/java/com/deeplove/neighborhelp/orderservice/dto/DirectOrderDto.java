package com.deeplove.neighborhelp.orderservice.dto;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author wangxinran1
 * @Date 2025/3/27 21:36
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DirectOrderDto {
    private CommunityOrder orderDto;
    private List<Long> workerIdList;
}
