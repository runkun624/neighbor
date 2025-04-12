package com.deeplove.neighborhelp.userService.domain.IRepository;

import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;

import java.util.List;

public interface IUserAddressRepository {

    void saveUserAddresses(List<UserAddress> editAddressList);

    void deleteUserAddresses(List<Long> deletedAddresses);

    boolean deleteUserAddresses(Long addressId);

    List<UserAddress> getUserAddressesByUserId(Long id);

    UserAddress getUserAddressesByDeauft(Long userId);

    /**
     * 更新地址
     * @param userAddress
     * @return
     */
    boolean updateUserAddress(UserAddress userAddress);

    /**
     * 根据地址id获取地址信息
     * @param addressId
     * @return
     */
    UserAddress getUserAddressesByAddressId(Long addressId);

    /**
     * 新增或编辑地址信息
     * @param userAddress
     * @return
     */
    boolean saveAddresses(UserAddress userAddress);

    /**
     * 查询地址信息
     * @param addressId
     * @return
     */
   UserAddress searchAddresses(Long addressId);

    List<UserAddress> likeRightAddress(String centGeoHash, int level);
}
