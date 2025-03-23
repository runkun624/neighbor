package com.deeplove.neighborhelp.orderservice.service.impl;

import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * order服务接口实现
 **/
@Service
public class OrderServiceImpl implements IOrderService {
    @Override
    public List<CommunityOrder> getDirectOrderListByWorkerId(long workerId) {
        return null;
    }
}
