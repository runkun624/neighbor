package com.deeplove.neighborhelp.userService.domain.entity;

import java.io.Serial;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deeplove.community.common.core.web.domain.BaseEntity;
import com.ruoyi.common.core.utils.ip.IpUtils;
import jakarta.validation.constraints.*;
import lombok.*;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.xss.Xss;

/**
 * 用户对象 sys_user
 *
 * @author ruoyi
 */
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@TableName("sys_user")
public class SysUser extends BaseEntity {
    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "user_id", type = IdType.ASSIGN_ID)
    protected Long userId;

    protected String userName;

    protected String nickName;

    protected String email;

    protected String phonenumber;
    protected String sex;
    protected String avatar;
    protected Long deptID;
    /**
     * 帐号状态
     */

    protected String password; // 密码

    protected String status; // 0正常 1停用
    protected String delFlag;  // 0代表存在 2代表删除

    protected String loginIp;

    protected Date loginDate;
    protected Date birthday; // 生日

    public SysUser(Long userId) {
        this.userId = userId;
    }

    public void login(String ip) {
        this.loginIp = IpUtils.getHostIp();
        this.loginDate = new Date();
    }

    @Xss(message = "用户昵称不能包含脚本字符")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    public String getNickName() {
        return nickName;
    }

    @Xss(message = "用户账号不能包含脚本字符")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    public String getUserName() {
        return userName;
    }

    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    public String getEmail() {
        return email;
    }

    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    public String getPhonenumber() {
        return phonenumber;
    }

    @Override
    public String toString() {
        String toStringStr = new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("userId", getUserId())
                .append("deptId", getDeptID())
                .append("userName", getUserName())
                .append("nickName", getNickName())
                .append("email", getEmail())
                .append("phonenumber", getPhonenumber())
                .append("sex", getSex())
                .append("avatar", getAvatar())
                .append("password", getPassword())
                .append("status", getStatus())
                .append("delFlag", getDelFlag())
                .append("loginIp", getLoginIp())
                .append("loginDate", getLoginDate())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
        return toStringStr;
    }
}
