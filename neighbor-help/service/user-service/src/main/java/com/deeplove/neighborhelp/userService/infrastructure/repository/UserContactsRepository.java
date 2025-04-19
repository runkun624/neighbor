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

    /**
     * 根据提供的联系人ID列表，从数据库中删除对应的用户联系人记录。
     * 该方法调用 {@link UserContactMapper} 的 {@code deleteByIds} 方法来执行删除操作。
     *
     * @param deletedContacts 待删除的用户联系人ID列表，每个元素代表一个联系人的唯一标识。
     */
    @Override
    public void deleteUserContacts(List<Long> deletedContacts) {
        // 调用 UserContactMapper 的 deleteByIds 方法，根据传入的ID列表删除对应的用户联系人记录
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
