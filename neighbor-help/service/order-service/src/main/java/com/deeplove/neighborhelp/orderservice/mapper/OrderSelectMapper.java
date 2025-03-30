package com.deeplove.neighborhelp.orderservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.deeplove.neighborhelp.order.service.api.model.OrderSelect;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderSelectMapper extends BaseMapper<OrderSelect> {
}
