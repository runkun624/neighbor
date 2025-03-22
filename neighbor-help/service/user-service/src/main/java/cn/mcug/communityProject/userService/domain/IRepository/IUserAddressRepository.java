package cn.mcug.communityProject.userService.domain.IRepository;

import cn.mcug.communityProject.userService.domain.entity.UserAddress;

import java.util.List;

public interface IUserAddressRepository {

    void saveUserAddresses(List<UserAddress> editAddressList);

    void deleteUserAddresses(List<Long> deletedAddresses);

    List<UserAddress> getUserAddressesByUserId(Long id);
}
