package com.deeplove.neighborhelp.userService.domain.vao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StandardAddress {
    private String addressName;
    private String address;
    private String latitude;
    private String longitude;
    private String geohash;
    private String provinceCode;
    private String cityCode;
    private String areaCode;
    private String streetCode;
    private String villageCode;
}
