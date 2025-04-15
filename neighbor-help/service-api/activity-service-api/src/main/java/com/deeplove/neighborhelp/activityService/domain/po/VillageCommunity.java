package com.deeplove.neighborhelp.activityService.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author 邹璞
 * @since 2025-04-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("village_community")
@ApiModel(value="VillageCommunity对象", description="")
public class VillageCommunity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "社区code")
    private String villageCode;

    @ApiModelProperty(value = "小区id")
    private Long communityId;


}
