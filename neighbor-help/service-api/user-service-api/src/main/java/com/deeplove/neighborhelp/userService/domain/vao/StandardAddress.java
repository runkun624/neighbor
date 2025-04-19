package com.deeplove.neighborhelp.userService.domain.vao;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StandardAddress {
    @TableField("address_name")
    private String addressName;

    @TableField("address")
    private String address;

    @TableField("latitude")
    private String latitude;

    @TableField("longitude")
    private String longitude;

    @TableField("geohash")
    private String geohash;

    @TableField("province_code")
    private String provinceCode;

    @TableField("city_code")
    private String cityCode;

    @TableField("area_code")
    private String areaCode;

    @TableField("street_code")
    private String streetCode;

    @TableField("village_code")
    private String villageCode;

}
