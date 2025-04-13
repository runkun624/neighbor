package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserContactsRepository;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.UserContactMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("neighbor")
public class UserContactsRepository implements IUserContactsRepository {
    @Autowired
    private UserContactMapper userContactMapper;

    @Override
    public void deleteUserContacts(List<Long> deletedContacts) {
        userContactMapper.deleteByIds(deletedContacts);
    }

    @Override
    public void saveUserContacts(List<UserContact> editContactList) {
        userContactMapper.insertOrUpdate(editContactList);
    }

    @Override
    public List<UserContact> getUserContactsByUserId(Long id) {
        return userContactMapper.selectList(Wrappers.<UserContact>lambdaQuery()
                .eq(UserContact::getUserId, id));
    }
}
