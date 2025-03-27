package com.deeplove.neighborhelp.userService.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.deeplove.community.common.core.type.CRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserContact  {
    @TableId
    private Long contactId;
    private Long userId;
    private String name;
    private String phone;
    private CRole crole;
    private Date createTime;
    private Date updateTime;
}
