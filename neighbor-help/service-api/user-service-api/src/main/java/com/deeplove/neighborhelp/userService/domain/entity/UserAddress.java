package com.deeplove.neighborhelp.userService.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.deeplove.neighborhelp.userService.domain.vao.StandardAddress;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAddress extends StandardAddress  {
    @TableId
    @JsonSerialize(using = ToStringSerializer.class)
    private Long addressId;

    @JsonSerialize(using = ToStringSerializer.class)
    @TableField("user_id")
    private Long userId;

    @TableField("user_address")
    private String userAddress;

    /**
     * 用户身份(1-业主,2-租户,3-访客，4-其他)
     */
    @TableField("urole")
    private Integer urole;

    @TableField("is_default")
    private Integer isDefault;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;

    @TableField("remark")
    private String remark;
}
