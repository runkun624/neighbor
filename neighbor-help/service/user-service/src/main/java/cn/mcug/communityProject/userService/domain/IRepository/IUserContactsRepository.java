package cn.mcug.communityProject.userService.domain.IRepository;

import cn.mcug.communityProject.userService.domain.entity.UserContact;

import java.util.List;

public interface IUserContactsRepository {
    void deleteUserContacts(List<Long> deletedContacts);

    void saveUserContacts(List<UserContact> editContactList);

    List<UserContact> getUserContactsByUserId(Long id);
}
