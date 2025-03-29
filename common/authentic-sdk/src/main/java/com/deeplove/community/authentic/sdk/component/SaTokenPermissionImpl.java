package com.deeplove.community.authentic.sdk.component;

import cn.dev33.satoken.stp.StpInterface;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * SaToken权限验证接口实现
 * <br/>获取权限、角色接口
 * <br/>权限或角色鉴权接口必引入
 */
@Component
public class SaTokenPermissionImpl implements StpInterface {
    @Autowired
    private RemoteUserService remoteUserService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        LoginUser loginUser = remoteUserService.infoByUserId((Long) loginId).getData();
        if (loginUser == null) {
            return List.of();
        }
        return loginUser.getPermissions().stream().toList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        LoginUser loginUser = remoteUserService.infoByUserId((Long) loginId).getData();
        if (loginUser == null) {
            return List.of();
        }
        return loginUser.getRoles().stream().toList();
    }
}

