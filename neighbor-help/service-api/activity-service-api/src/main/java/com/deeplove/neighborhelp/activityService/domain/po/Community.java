package com.deeplove.neighborhelp.activityService.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * <p>
 * 小区表
 * </p>
 *
 * @author 邹璞
 * @since 2025-04-14
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("community")
@ApiModel(value="Community对象", description="小区表")
public class Community implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private String province;

    private String city;

    private String area;

    private String address;
    @ApiModelProperty(value = "纬度")
    private Double latitude;
    @ApiModelProperty(value = "经度")
    private Double longitude;

    private Double latitudeGps;

    private Double longitudeGps;

    private String type;

    private String managementFee;

    private String size;

    private String roomNum;

    private String buildYear;

    private String pakingNum;

    private String plot;

    private String greening;

    private String producer;

    private String management;

    private String school;

    private String info;


}
