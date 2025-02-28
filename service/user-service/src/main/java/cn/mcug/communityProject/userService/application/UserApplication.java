package cn.mcug.communityProject.userService.application;

import cn.mcug.communityProject.userService.domain.IRepository.ISysUserRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserAddressRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserContactsRepository;
import cn.mcug.communityProject.userService.domain.aggregate.SysUser;
import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import cn.mcug.communityProject.userService.domain.service.UserProfileService;
import cn.mcug.communityProject.userService.interfaces.dto.BaseDto;
import cn.mcug.communityProject.userService.interfaces.dto.UserPhoneEditDto;
import cn.mcug.communityProject.userService.interfaces.dto.UserProfileEditDto;
import cn.mcug.communityProject.userService.interfaces.dto.UserRealProfileEditDto;
import cn.mcug.communityProject.utils.GenericConverter;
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

    public Long login(String phone) {
        if (phone == null) {
            return null;
        }
        SysUser sysUser = sysUserRepository.getSysUserByPhone(phone);
        if (sysUser == null) {
            sysUser = SysUser.register(phone);
        }
        sysUser.login("");
        return sysUserRepository.save(sysUser);
    }

    public SysUser getUserPublicProfile(Long userId) {
        SysUser sysUser = sysUserRepository.getSysUserById(userId);
        if (sysUser == null) return null;
        sysUser.desensitize();
        return sysUser;
    }

    public SysUser getUserEditableProfile(Long id) {
        SysUser sysUser = sysUserRepository.getSysUserById(id);
        if (sysUser == null) {
            return null;
        }
        List<UserContact> userContacts = userContactsRepository.getUserContactsByUserId(id);
        List<UserAddress> userAddresses = userAddressRepository.getUserAddressesByUserId(id);
        sysUser.setAddresses(userAddresses);
        sysUser.setContacts(userContacts);
        return sysUser;
    }

    public boolean deleteUser(Long loginId) {
        SysUser user = sysUserRepository.getSysUserById(loginId);
        if (user == null) {
            return false;
        }
        user.delete();
        return sysUserRepository.updateOnly(user);
    }

    public String getWxUserPhone(String code) {
        return null;
    }

    public SysUser updateUserCompleteProfile(UserProfileEditDto userProfileEditDto) {
        SysUser sysUser = this.<UserProfileEditDto>updateUserProfile(userProfileEditDto);
        // 更新用户地址
        userProfileService.updateUserAddress(sysUser);
        // 更新用户联系人
        userProfileService.updateUserContact(sysUser);
        return sysUser;
    }

    public <T extends BaseDto> SysUser updateUserProfile(T dto) {
        if (dto.getUserId() == null) return null;
        SysUser sysUser = GenericConverter.of(SysUser.class).convert(dto);
        return sysUserRepository.updateOnly(sysUser) ? sysUser : null;
    }
}
