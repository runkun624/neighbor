package com.deeplove.neighborhelp.orderservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.orderservice.mapper.OrderMapper;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * order服务接口实现
 **/
@Service
public class OrderServiceImpl implements IOrderService {
    @Autowired
    OrderMapper orderMapper;

    @Override
    public List<CommunityOrder> getDirectOrderListByWorkerId(long workerId) {
        LambdaQueryWrapper<CommunityOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityOrder::getBroadcast, false)
                .eq(CommunityOrder::getWorkerId, workerId);
        List<CommunityOrder> result = orderMapper.selectList(wrapper);
        return result;
    }

    @Override
    public List<CommunityOrder> getNearbyOrderList(String geohash, int level) {
        if (geohash == null || geohash.length() != 12 || level <= 0 || level > 3) {
            throw new IllegalArgumentException("Invalid geohash or level");
        }
        // 获取前level位的前缀
        String prefix = geohash.substring(0, level);
        QueryWrapper<CommunityOrder> wrapper = new QueryWrapper<>();
        wrapper.likeRight("lat_lon", prefix);
        // 前缀匹配个数排序返回
        List<CommunityOrder> result = orderMapper.selectList(wrapper);
        result.sort(Comparator.comparingInt(order ->
                getMatchLength(order.getLatLon(), geohash)));
        Collections.reverse(result);
        return result;
    }

    private int getMatchLength(String orderGeo, String geohash) {
        if (StringUtils.isEmpty(orderGeo) || StringUtils.isEmpty(geohash)) {
            return 0;
        }
        return getCommonPrefix(orderGeo, geohash).length();
    }

    private String getCommonPrefix(String str1, String str2) {
        int minLength = Math.min(str1.length(), str2.length());
        for (int i = 0; i < minLength; i++) {
            if (str1.charAt(i) != str2.charAt(i)) {
                return str1.substring(0, i);
            }
        }
        return str1.substring(0, minLength);
    }
}
