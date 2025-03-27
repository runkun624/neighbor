package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;

import java.util.List;

public interface IUserAddressRepository {

    void saveUserAddresses(List<UserAddress> editAddressList);

    void deleteUserAddresses(List<Long> deletedAddresses);

    List<UserAddress> getUserAddressesByUserId(Long id);

    UserAddress getUserAddressesByDeauft(Long userId);
}
