package com.deeplove.neighborhelp.orderservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderMapper extends BaseMapper<CommunityOrder> {
    OrderStatusStats selectOrderStatusStats(@Param("id") Long userId);
    OrderStatusStats selectOrderStatusStatsForWorker(@Param("id") Long workerId);
}
