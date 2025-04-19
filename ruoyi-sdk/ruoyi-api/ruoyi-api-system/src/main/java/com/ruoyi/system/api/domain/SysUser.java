package com.ruoyi.system.api.domain;

import java.io.Serial;
import java.util.Date;
import java.util.List;

import com.alibaba.fastjson2.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.ruoyi.common.core.utils.ip.IpUtils;
import jakarta.validation.constraints.*;
import lombok.*;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import com.ruoyi.common.core.annotation.Excel.Type;
import com.ruoyi.common.core.annotation.Excels;
import com.ruoyi.common.core.web.domain.BaseEntity;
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

    /**
     * 用户基本资料
     */
    @Excel(name = "用户序号", type = Type.EXPORT, cellType = ColumnType.NUMERIC, prompt = "用户编号")
    @TableId(value = "user_id", type = IdType.ASSIGN_ID)
    protected Long userId;
    @Excel(name = "登录名称")
    protected String userName;
    @Excel(name = "用户名称")
    protected String nickName;
    @Excel(name = "用户邮箱")
    protected String email;
    @Excel(name = "手机号码", cellType = ColumnType.TEXT)
    protected String phonenumber;
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    protected String sex;
    protected String avatar;
    protected String remark;

    /**
     * 帐号状态
     */

    protected String password; // 密码
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    protected String status; // 0正常 1停用
    protected String delFlag;  // 0代表存在 2代表删除
    @Excel(name = "最后登录IP", type = Type.EXPORT)
    protected String loginIp;
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
    protected Date loginDate;
    protected Date birthday; // 生日
    protected String volunteer;// 社工认证照片地址
    /**
     * 用户权限
     */
    @TableField(exist = false)
    @Excels({@Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT), @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)})
    protected SysDept dept; // 部门对象
    @Excel(name = "部门编号", type = Type.IMPORT)
    @TableField(exist = false)
    protected Long deptId;
    @TableField(exist = false)
    protected List<String> roleKeys; // 角色keys
    @TableField(exist = false)
    protected List<SysRole> roles; // 角色对象
    @TableField(exist = false)
    protected Long[] roleIds; // 角色id组
    @TableField(exist = false)
    protected Long[] postIds; // 岗位id组
    @TableField(exist = false)
    protected Long roleId; // 角色id

    public SysUser(Long userId) {
        this.userId = userId;
    }

    @JsonIgnore
    public boolean isAdmin() {
        return isAdmin(this.userId);
    }

    @JsonIgnore
    public static boolean isAdmin(Long userId) {
        return userId != null && 1L == userId;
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
                .append("deptId", getDeptId())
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
                .append("dept", getDept())
                .toString();
        return toStringStr;
    }
}
