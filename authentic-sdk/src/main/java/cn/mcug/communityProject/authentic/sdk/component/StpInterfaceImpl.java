package cn.mcug.communityProject.authentic.sdk.component;

import cn.dev33.satoken.stp.StpInterface;
import cn.mcug.communityProject.userService.infrastructure.feignClient.IUserClient;
import cn.mcug.communityProject.userService.interfaces.vo.UserSysInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class StpInterfaceImpl implements StpInterface {

    @Autowired
    IUserClient userClient;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // todo
        return null;
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        UserSysInfoVo userSysInfoVo = Objects.requireNonNull(userClient.getSysInfo((Long) loginId).getBody()).getData();
        return userSysInfoVo.getRoles();
    }
}
