package cn.mcug.communityProject.userService.domain.service;

import cn.mcug.communityProject.userService.domain.IRepository.ISysUserRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserAddressRepository;
import cn.mcug.communityProject.userService.domain.IRepository.IUserContactsRepository;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import cn.mcug.communityProject.userService.domain.entity.UserAddress;
import cn.mcug.communityProject.userService.domain.entity.UserContact;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserProfileService {

    private ISysUserRepository sysUserRepository;
    private IUserAddressRepository userAddressRepository;
    private IUserContactsRepository userContactsRepository;

    public boolean updateUserProfile(User user) {
        // 更新用户基本资料
        return sysUserRepository.updateOnly(user);
    }

    public void updateUserAddress(User user) {
        List<UserAddress> addresses = user.getAddresses();
        addresses.forEach(address -> address.setUserId(user.getUserId()));
        userAddressRepository.saveUserAddresses(addresses);
        //修改
        userAddressRepository.deleteUserAddresses(user.getAddressIds());
    }

    public void updateUserContact(User user) {
        List<UserContact> contacts = user.getContacts();
        contacts.forEach(contact -> contact.setUserId(user.getUserId()));
        userContactsRepository.saveUserContacts(user.getContacts());
        userContactsRepository.deleteUserContacts(user.getContactIds());
    }
}
