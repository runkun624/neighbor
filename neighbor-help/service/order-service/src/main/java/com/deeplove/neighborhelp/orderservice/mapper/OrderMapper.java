package com.deeplove.neighborhelp.orderservice.mapper;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;

import java.util.List;

public interface OrderMapper {
    int insert(CommunityOrder order);
    CommunityOrder selectById(Long id);
    int update(CommunityOrder order);
    int deleteById(Long id);
    List<CommunityOrder> selectAll();
}
