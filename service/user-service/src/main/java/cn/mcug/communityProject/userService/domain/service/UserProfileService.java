package cn.mcug.communityProject.userService.domain.service;

import cn.mcug.communityProject.userService.domain.IRepository.ISysUserRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserAddressRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserContactsRepository;
import cn.mcug.communityProject.userService.domain.aggregate.SysUser;
import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserProfileService {

    private ISysUserRepository sysUserRepository;
    private IUserAddressRepository userAddressRepository;
    private IUserContactsRepository userContactsRepository;

    public boolean updateUserProfile(SysUser sysUser) {
        // 更新用户基本资料
        return sysUserRepository.updateOnly(sysUser);
    }

    public void updateUserAddress(SysUser sysUser) {
        List<UserAddress> addresses = sysUser.getAddresses();
        addresses.forEach(address -> address.setUserId(sysUser.getUserId()));
        userAddressRepository.saveUserAddresses(addresses);
        userAddressRepository.deleteUserAddresses(sysUser.getAddressIds());
    }

    public void updateUserContact(SysUser sysUser) {
        List<UserContact> contacts = sysUser.getContacts();
        contacts.forEach(contact -> contact.setUserId(sysUser.getUserId()));
        userContactsRepository.saveUserContacts(sysUser.getContacts());
        userContactsRepository.deleteUserContacts(sysUser.getContactIds());
    }
}
