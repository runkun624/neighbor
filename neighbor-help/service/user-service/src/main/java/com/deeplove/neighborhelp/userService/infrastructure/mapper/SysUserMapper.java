package com.deeplove.neighborhelp.userService.infrastructure.mapper;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<User> {
}
