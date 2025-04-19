package com.deeplove.neighborhelp.userService.domain.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserAddressRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserContactsRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserProfileService {
    @Autowired
    private ISysUserRepository sysUserRepository;
    @Autowired
    private IUserAddressRepository userAddressRepository;
    @Autowired
    private IUserContactsRepository userContactsRepository;

    /**
     * 更新用户资料
     * @param user
     * @return
     */
    public boolean updateUserProfile(User user) {
        // 更新用户基本资料
        return sysUserRepository.updateOnly(user);
    }

    /**
     * 更新用户地址
     * 保证多源数据可以执行transaction操作
     * @param user
     */
    @DS("neighbor")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public void updateUserAddress(User user) {
        List<UserAddress> addresses = user.getAddresses();
        // 给新增的地址项目添加id
        if(addresses!=null&&!addresses.isEmpty()){
            addresses.forEach(address -> address.setUserId(user.getUserId()));
            // 新增和修改
            userAddressRepository.saveUserAddresses(addresses);
        }
        //删除
        userAddressRepository.deleteUserAddresses(user.getDeletedAddresses());
    }

    /**
     * 更新用户联系人信息
     * 操作 ruoyi 数据源的子方法
     * @param user
     */
    @DS("neighbor")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public void updateUserContact(User user) {
        List<UserContact> contacts = user.getContacts();
        if(contacts!=null&&!contacts.isEmpty()){
            contacts.forEach(contact -> {
                contact.setUserId(user.getUserId());
                contact.setContactId(IdUtils.snowflakeId());
            });
            userContactsRepository.saveUserContacts(user.getContacts());
        }
        userContactsRepository.deleteUserContacts(user.getDeletedContacts());
    }

}
