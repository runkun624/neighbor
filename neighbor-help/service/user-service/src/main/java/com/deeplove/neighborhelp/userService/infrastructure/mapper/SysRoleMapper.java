package com.deeplove.neighborhelp.userService.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


@Mapper
/**
 * 角色表 数据层
 * 
 * @author ruoyi
 */
public interface SysRoleMapper extends BaseMapper<SysRole>
{

    /**
     * 通过角色ID查询角色
     * 
     * @param roleKey 角色ID
     * @return 角色对象信息
     */
    public SysRole selectRoleByRoleKey(String roleKey);


    /**
     * 校验角色名称是否唯一
     * 
     * @param roleName 角色名称
     * @return 角色信息
     */
    public SysRole checkRoleNameUnique(String roleName);

    /**
     * 新增角色信息
     * 
     * @param role 角色信息
     * @return 结果
     */
    public int insertRole(SysRole role);

    /**
     * 根据角色ID列表批量查询 role_key
     *
     * @param roleIds 角色ID列表
     * @return role_key 列表
     */
    List<String> selectRoleKeysByRoleIds(@Param("roleIds") List<Long> roleIds);
}
