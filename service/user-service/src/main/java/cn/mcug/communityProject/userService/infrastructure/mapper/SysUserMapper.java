package cn.mcug.communityProject.userService.infrastructure.mapper;

import cn.mcug.communityProject.userService.domain.aggregate.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}
