package cn.mcug.communityProject.authenticService.repository;

import cn.mcug.communityProject.authenticService.api.pojo.Role;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

@Mapper
public interface IRoleRepository {

    boolean isRoleIdExist(String roleId);

    Role getRoleById(String roleId);
}
