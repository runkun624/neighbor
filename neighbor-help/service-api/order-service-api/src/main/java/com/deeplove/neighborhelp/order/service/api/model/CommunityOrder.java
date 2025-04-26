package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 通用订单详情类
 *
 **/
@Data
@TableName("`order`") // 注意原表名为 SQL 关键字需要反引号
public class CommunityOrder extends BaseCommunityOrder {

    @TableField("province_code")
    private String provinceCode;

    @TableField("city_code")
    private String cityCode;

    @TableField("district_code")
    private String districtCode;

    @TableField("street_code")
    private String streetCode;

    @TableField("village_code")
    private String villageCode;

    private Boolean editing;

    // 用户姓名
    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String userAvatar;

    @TableField(exist = false)
    private Integer orderPrice;
}
