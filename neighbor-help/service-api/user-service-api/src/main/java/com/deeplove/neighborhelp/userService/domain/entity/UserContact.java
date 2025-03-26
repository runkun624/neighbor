package com.deeplove.neighborhelp.userService.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.deeplove.community.common.core.type.CRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserContact {
    @TableId
    private Long contactId;
    private Long userId;
    private String Name;
    private String Phone;
    private CRole crole;
    private Data createTime;
    private Data updateTime;
}
