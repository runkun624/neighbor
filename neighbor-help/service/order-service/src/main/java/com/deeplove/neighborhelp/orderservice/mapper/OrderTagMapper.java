package com.deeplove.neighborhelp.orderservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderTagMapper extends BaseMapper<OrderTag> {
}
