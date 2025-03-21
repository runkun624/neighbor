package cn.mcug.communityProject.userService.domain.aggregate;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import com.ruoyi.system.api.domain.SysUser;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class User extends SysUser {

    /**
     * 用户地址和联系人
     */
    private List<Long> addressIds = new ArrayList<>();
    private List<UserAddress> addresses = new ArrayList<>();
    private List<Long> contactIds = new ArrayList<>();
    private List<UserContact> contacts = new ArrayList<>();

    /**
     * 用户实名资料
     */

    private String realName;
    private String idNumber;

    public static User register(String phone) {
        // todo:初始化用户信息，还差角色
        User user = new User();
        user.setUserId(IdUtils.snowflakeId());
        String userName = IdUtils.randomUUID();
        user.setUserName(userName);
        user.setNickName(userName);
        user.setPhonenumber(phone);
        user.setSex("0");
        user.setStatus("0");
        return user;
    }

    @Override
    public void login(String loginIp) {
        super.login(null);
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
