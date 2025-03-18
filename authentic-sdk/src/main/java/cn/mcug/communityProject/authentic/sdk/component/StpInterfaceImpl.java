package cn.mcug.communityProject.authentic.sdk.component;

import cn.dev33.satoken.stp.StpInterface;
import cn.mcug.communityProject.userService.infrastructure.feignClient.IUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    IUserClient userClient;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return null;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        // todo
        return null;
    }
}
