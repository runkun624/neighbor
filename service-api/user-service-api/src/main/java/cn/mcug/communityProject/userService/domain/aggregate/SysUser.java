package cn.mcug.communityProject.userService.domain.aggregate;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.vao.SysDept;
import cn.mcug.communityProject.userService.domain.vao.SysRole;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SysUser {

    /**
     * 用户基本资料
     */

    @TableId(type = IdType.ASSIGN_ID)
    private Long userId;
    private String userName; // not null, 账户名
    private String nickName; // not null, 账户昵称
    private String email;
    private String phonenumber;
    private String sex;
    private String avatar;

    /**
     * 用户实名资料
     */

    private String realName;
    private String idNumber;

    /**
     * 用户地址和联系人
     */

    private List<Long> addressIds = new ArrayList<>();
    private List<UserAddress> addresses = new ArrayList<>();
    private List<Long> contactIds = new ArrayList<>();
    private List<UserContact> contacts = new ArrayList<>();

    /**
     * 帐号状态
     */

    private String status; // 0正常 1停用
    private String delFlag; // 0代表存在 2代表删除
    private String password;
    private String loginIp;
    private Date loginDate;

    /**
     * 用户权限
     */

    private Long deptId;
    private SysDept dept;
    private List<SysRole> roles = new ArrayList<>(); // 角色对象
    private Long[] roleIds; // 角色组
    private Long[] postIds; // 岗位组
    private Long roleId; // 角色ID

    public static SysUser register(String phone) {
        String userName = UUID.randomUUID().toString();
        return SysUser.builder()
                .userId(null)
                .userName(userName)
                .nickName(userName)
                .phonenumber(phone)
                .sex("2")
                .avatar("")
                .status("0")
                .build();
    }

    public void login(String loginIp) {
        this.loginDate = Date.from(Instant.now());
        this.loginIp = loginIp;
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
        this.idNumber = null;
        this.password = null;
    }
}
