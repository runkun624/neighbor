package com.deeplove.neighborhelp.userService.util;

import ch.hsr.geohash.GeoHash;
import com.deeplove.neighborhelp.userService.constant.UserMatchConstant;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import org.springframework.stereotype.Component;

@Component
public class GeoHashUtil {
    /**
     * 根据经纬度获取GeoHash
     * @param userAddress
     * @return
     */
    public String getGeoHash(UserAddress userAddress) {

        Double lat = Double.parseDouble(userAddress.getLatitude()); // 纬度坐标
        Double lon = Double.parseDouble(userAddress.getLongitude()); // 经度坐标

        int precision = UserMatchConstant.GEO_HASH_LENGTH; // Geohash编码字符的长度（最大为12）
        GeoHash geoHash = GeoHash.withCharacterPrecision(lat, lon, precision);
        return geoHash.toBase32();
    }
}
