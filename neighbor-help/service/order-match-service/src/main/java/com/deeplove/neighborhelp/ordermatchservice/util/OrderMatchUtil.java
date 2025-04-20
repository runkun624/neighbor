package com.deeplove.neighborhelp.ordermatchservice.util;

import ch.hsr.geohash.BoundingBox;
import ch.hsr.geohash.GeoHash;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * @Author wangxinran1
 * @Date 2025/4/20 14:11
 **/
public class OrderMatchUtil {

    public static Double[] getDistanceByGeo(String geoHash) {
        if (StringUtils.isEmpty(geoHash) || geoHash.length() != 12) {
            return new Double[2];
        }
        // 1. 解码GeoHash
        GeoHash geoHash1 = GeoHash.fromGeohashString(geoHash);

        // 2. 获取边界框
        BoundingBox bbox = geoHash1.getBoundingBox();

        // 3. 计算中心点经纬度
        double latitude = (bbox.getSouthLatitude() + bbox.getNorthLatitude()) / 2;
        double longitude = (bbox.getWestLongitude() + bbox.getEastLongitude()) / 2;

        return new Double[] {latitude, longitude};
    }

    public static CommunityOrderVo getCommunityOrderVo(OrderDetail orderDetail) {
        return CommunityOrderVo.builder()
                .orderId(orderDetail.getId())
                .distance(getDistanceByGeo(orderDetail.getGeoHash()))
                .orderAddress(orderDetail.getOrderAddress())
                .orderPrice(orderDetail.getPrice())
                .orderStatus(orderDetail.getOrderStatus())
                .orderTag(orderDetail.getTags())
                .userAvatar(orderDetail.getUserAvatar())
                .userName(orderDetail.getUserName())
                .build();
    }
}
