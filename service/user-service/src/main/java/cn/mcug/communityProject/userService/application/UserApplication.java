package cn.mcug.communityProject.userService.application;

import cn.mcug.communityProject.userService.domain.IRepository.ISysUserRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserAddressRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserContactsRepository;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.service.PhoneVerifyService;
import cn.mcug.communityProject.userService.domain.service.UserProfileService;
import cn.mcug.communityProject.userService.interfaces.dto.BaseDto;
import cn.mcug.communityProject.userService.interfaces.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.interfaces.vo.UserSysInfoVo;
import cn.mcug.communityProject.utils.GenericConverter;
import com.ruoyi.system.api.model.LoginUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserApplication {
    private ISysUserRepository sysUserRepository;
    private IUserAddressRepository userAddressRepository;
    private IUserContactsRepository userContactsRepository;

    @Autowired
    UserProfileService userProfileService;
    @Autowired
    PhoneVerifyService phoneVerifyService;

    public Long login(String phone, String accessCode) {
        // 校验参数
        if (phone == null || accessCode == null) {
            return null;
        }

        // 检查手机号和验证码
        if(!phoneVerifyService.checkPhoneCode(phone,accessCode)) {
            return null;
        }

        // 获取或新建用户
        User user = sysUserRepository.getSysUserByPhone(phone);
        if (user == null) {
            user = User.register(phone);
        }

        // 登录并保存该用户
        user.login("");
        sysUserRepository.save(user);
        return user.getUserId();
    }

    public User getUserPublicProfile(Long userId) {
        User user = sysUserRepository.getSysUserById(userId);
        if (user == null) return null;
        user.desensitize();
        return user;
    }

    public User getUserEditableProfile(Long id) {
        User user = sysUserRepository.getSysUserById(id);
        if (user == null) {
            return null;
        }
        List<UserContact> userContacts = userContactsRepository.getUserContactsByUserId(id);
        List<UserAddress> userAddresses = userAddressRepository.getUserAddressesByUserId(id);
        user.setAddresses(userAddresses);
        user.setContacts(userContacts);
        return user;
    }

    public boolean deleteUser(Long loginId) {
        User user = sysUserRepository.getSysUserById(loginId);
        if (user == null) {
            return false;
        }
        user.delete();
        return sysUserRepository.updateOnly(user);
    }


    public void loginByWxCode(String code) {
        // 调用微信sdk获取phone
        String phone = "";

    }

    public User updateUserCompleteProfile(UserProfileEditDto userProfileEditDto) {
        User user = this.<UserProfileEditDto>updateUserProfile(userProfileEditDto);
        // 更新用户地址
        userProfileService.updateUserAddress(user);
        // 更新用户联系人
        userProfileService.updateUserContact(user);
        return user;
    }

    public <T extends BaseDto> User updateUserProfile(T dto) {
        if (dto.getUserId() == null) return null;
        User user = GenericConverter.of(User.class).convert(dto);
        return sysUserRepository.updateOnly(user) ? user : null;
    }

    public UserSysInfoVo getUserSysInfo(Long userId) {
        User user = sysUserRepository.getUserSysInfo(userId);
        return UserSysInfoVo.builder()
                .userId(user.getUserId())
                .loginTime(user.getLoginDate().getTime())
                .roles(user.getRoleKeys())
                .build();
    }

}
