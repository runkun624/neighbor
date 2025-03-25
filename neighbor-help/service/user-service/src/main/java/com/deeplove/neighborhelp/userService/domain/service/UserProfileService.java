package com.deeplove.neighborhelp.userService.domain.service;

import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserAddressRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserContactsRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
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
        // 给新增的地址项目添加id
        addresses.forEach(address -> address.setUserId(user.getUserId()));
        // 新增和修改
        userAddressRepository.saveUserAddresses(addresses);
        //删除
        userAddressRepository.deleteUserAddresses(user.getAddressIds());
    }

    public void updateUserContact(User user) {
        List<UserContact> contacts = user.getContacts();
        contacts.forEach(contact -> contact.setUserId(user.getUserId()));
        userContactsRepository.saveUserContacts(user.getContacts());
        userContactsRepository.deleteUserContacts(user.getContactIds());
    }

}
