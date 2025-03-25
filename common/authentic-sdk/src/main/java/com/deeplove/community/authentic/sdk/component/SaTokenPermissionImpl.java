package com.deeplove.community.authentic.sdk.component;

import cn.dev33.satoken.stp.StpInterface;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * satoken相关的角色权限获取
 */
@Component
public class SaTokenPermissionImpl implements StpInterface {

    @Autowired
    RemoteUserService userClient;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // todo
        return null;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        LoginUser userSysInfoVo = Objects.requireNonNull(userClient.infoByUserId((Long) loginId).getData());
        return userSysInfoVo.getSysUser().getRoleKeys();
    }
}
