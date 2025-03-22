package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.entity.UserContact;

import java.util.List;

public interface IUserContactsRepository {
    void deleteUserContacts(List<Long> deletedContacts);

    void saveUserContacts(List<UserContact> editContactList);

    List<UserContact> getUserContactsByUserId(Long id);
}
