package com.deeplove.neighborhelp.userService.domain.aggregate;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.neighborhelp.userService.domain.entity.SysRole;
import com.deeplove.neighborhelp.userService.domain.entity.SysUser;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.deeplove.neighborhelp.userService.domain.enums.Gender;
import com.deeplove.neighborhelp.userService.domain.enums.UserRole;
import com.deeplove.neighborhelp.userService.domain.enums.UserStatus;
import com.ruoyi.common.core.utils.uuid.IdUtils;

import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@TableName("sys_user")
public class User extends SysUser {

    /**
     * 用户地址和联系人
     */
    @TableField(exist = false)
    private List<Long> addressIds = new ArrayList<>();
    @TableField(exist = false)
    private List<UserAddress> addresses = new ArrayList<>();
    @TableField(exist = false)
    private List<Long> contactIds = new ArrayList<>();
    @TableField(exist = false)
    private List<UserContact> contacts = new ArrayList<>();
    @TableField(exist = false)
    protected List<String> roleKeys; // 角色keys
    @TableField(exist = false)
    protected List<SysRole> roles; // 角色对象
    @TableField(exist = false)
    protected Long[] roleIds; // 角色id组
    @TableField(exist = false)
    protected Long roleId; // 角色id
    /**
     * 用户实名资料
     */

    private String realName;
    private String idNumber;

    public static User register(String phone) {
        User user = new User();
        user.setUserId(IdUtils.snowflakeId());
        String userName = IdUtils.randomUUID();
        user.setUserName(userName);
        user.setNickName("");
        user.setPhonenumber(phone);
        user.setSex(Gender.UNDETERMINED.getCode());
        user.setStatus(UserStatus.OK.getCode());
        List<String> roleKeys = new ArrayList<>();
        roleKeys.add(UserRole.USER.getInfo());
        user.setRoleKeys(roleKeys);
        // todo:初始化用户信息，角色id 初始值暂未定 2替代-user
        user.setRoleId(UserRole.USER.getCode());
        return user;
    }

    @Override
    public void login(String loginIp) {
        // todo: 鉴权管理
        super.login("");
    }

    public void delete() {
        this.status = "1";
    }

    /**
     * 数据脱敏:
     * 1. 手机号，保留尾号4位
     * 2. 身份证信息，保留姓氏，删除其他信息
     * 3. 密码，隐藏
     */
    public void desensitize() {
        this.phonenumber = (this.phonenumber != null && this.phonenumber.length() > 5)
                ? this.phonenumber.substring(phonenumber.length() - 5)
                : "****";
        this.realName = (this.realName != null && this.realName.length() > 1)
                ? this.realName.charAt(0) + "**"
                : "***";
        this.idNumber = "***************";
        this.password = "***************";
    }
}
