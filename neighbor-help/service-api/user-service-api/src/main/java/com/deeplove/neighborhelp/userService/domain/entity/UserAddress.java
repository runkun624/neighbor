package com.deeplove.neighborhelp.userService.domain.entity;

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
    private Long userId;
    private String userAddress;
    /**
     * 用户身份(1-业主,2-租户,3-访客，4-其他)
     */
    private Integer urole;
    private Integer isDefault;
    private Date createTime;
    private Date updateTime;
    private String remark;
}
