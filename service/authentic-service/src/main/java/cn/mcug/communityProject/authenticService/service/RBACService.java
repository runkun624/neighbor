package cn.mcug.communityProject.authenticService.service;

import cn.mcug.communityProject.authenticService.api.IController.IRBAController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RBACService {
    @Autowired
    IRBAController rbacController;

    public void createRole(String roleId, String roleName, String roleDesc) {
    }
}
