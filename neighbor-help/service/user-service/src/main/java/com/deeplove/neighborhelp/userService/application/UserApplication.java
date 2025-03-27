package com.deeplove.neighborhelp.userService.application;

import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserAddressRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserContactsRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.deeplove.neighborhelp.userService.domain.service.PhoneVerifyService;
import com.deeplove.neighborhelp.userService.domain.service.UserProfileService;
import com.deeplove.neighborhelp.userService.interfaces.dto.BaseDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.utils.GenericConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class UserApplication {
    @Autowired
    private ISysUserRepository sysUserRepository;
    @Autowired
    private IUserAddressRepository userAddressRepository;
    @Autowired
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

    /**
     * 获取其他用户的个人资料
     * @param userId
     * @return
     */
    public UserProfileVo getUserPublicProfile(Long userId) {
        User user = sysUserRepository.getSysUserById(userId);
        if (user == null) {
            return null;
        }
        Integer age=calculateAge(user.getBirthday());
        List<UserContact> userContacts = userContactsRepository.getUserContactsByUserId(userId);
        UserAddress userAddress = userAddressRepository.getUserAddressesByDeauft(userId);
        //处理用户敏感信息
        user.desensitize();
        UserProfileVo userProfileVo=new UserProfileVo().builder()
                .userId(user.getUserId())
                .phone(user.getPhonenumber())
                .sex(user.getSex())
                .age(age)
                .avatar(user.getAvatar())
                .realName(user.getRealName())
                .idNumber(user.getIdNumber())
                .addresses(userAddress)
                .contacts(userContacts)
                .build();

        return userProfileVo;
    }

    /**
     * 获取用户自己的个人资料
     * @param id
     * @return
     */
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

    /**
     * 更新用户表信息
     * @param dto
     * @return
     * @param <T>
     */
    public <T extends BaseDto> User updateUserProfile(T dto) {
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

    /**
     * 根据生日计算年龄
     * @param birthday 生日
     * @return 年龄
     */
    private Integer calculateAge(Date birthday) {
        if (birthday == null) {
            return null;
        }
        LocalDate birthDate = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate currentDate = LocalDate.now();
        return Period.between(birthDate, currentDate).getYears();
    }

}
