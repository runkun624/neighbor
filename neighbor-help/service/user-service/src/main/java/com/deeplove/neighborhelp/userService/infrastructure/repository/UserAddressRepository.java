package com.deeplove.neighborhelp.userService.infrastructure.repository;

import ch.hsr.geohash.GeoHash;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.neighborhelp.userService.constant.UserMatchConstant;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserAddressRepository;
import com.deeplove.neighborhelp.userService.domain.constant.AddressStateConstants;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.infrastructure.mapper.UserAddressMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.deeplove.neighborhelp.userService.util.GeoHashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@DS("neighbor")
public class UserAddressRepository implements IUserAddressRepository {
    @Autowired
    private UserAddressMapper userAddressMapper;

    @Autowired
    private GeoHashUtil geoHashUtil;

    @Override
    public void saveUserAddresses(List<UserAddress> editAddressList) {
        for(UserAddress userAddress:editAddressList){
            userAddress.setGeohash(geoHashUtil.getGeoHash(userAddress));
        }
        // 更新数据库
        userAddressMapper.insertOrUpdate(editAddressList);
        // 更新缓存
    }

    @Override
    public void deleteUserAddresses(List<Long> deletedAddresses) {
        userAddressMapper.deleteByIds(deletedAddresses);
    }

    @Override
    public boolean deleteUserAddresses(Long addressId) {
        return userAddressMapper.deleteById(addressId)>0;
    }

    @Override
    public List<UserAddress> getUserAddressesByUserId(Long id) {
        return userAddressMapper.selectList(Wrappers.<UserAddress>lambdaQuery()
                .eq(UserAddress::getUserId, id));
    }

    /**
     * 获取用户默认地址
     * @param userId
     * @return
     */
    @Override
    public UserAddress getUserAddressesByDeauft(Long userId){
        LambdaQueryWrapper<UserAddress> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(UserAddress::getUserId, userId)
                          .eq(UserAddress::getIsDefault, AddressStateConstants.DEFAULT_ADDRESS);
        return userAddressMapper.selectOne(lambdaQueryWrapper);

    }

    @Override
    public boolean updateUserAddress(UserAddress userAddress) {
        userAddress.setUserId(StpUtil.getLoginIdAsLong());
        userAddress.setGeohash(geoHashUtil.getGeoHash(userAddress));
        return userAddressMapper.updateById(userAddress)>0;
    }

    @Override
    public UserAddress getUserAddressesByAddressId(Long addressId) {
        return userAddressMapper.selectById(addressId);
    }

    @Override
    @DS("neighbor")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public boolean saveAddresses(UserAddress userAddress) {
        Long userId=StpUtil.getLoginIdAsLong();
        if(userAddress.getIsDefault()==AddressStateConstants.DEFAULT_ADDRESS&&getUserAddressesByDeauft(userId)!=null){
            //将原来的默认地址改为非默认地址
            UserAddress userAddressesDeauft=getUserAddressesByDeauft(userId);
            userAddressesDeauft.setIsDefault(AddressStateConstants.NOT_DEFAULT_ADDRESS);
            if(updateUserAddress(userAddress)==false)
            {
                return false;
            }
        }
        userAddress.setGeohash(geoHashUtil.getGeoHash(userAddress));
        userAddress.setUserId(userId);
        return userAddressMapper.insertOrUpdate(userAddress);
    }

    @Override
    public UserAddress searchAddresses(Long addressId) {
        //没有传入addressId的前提下，返回默认地址
        if(addressId==null){
            return getUserAddressesByDeauft(StpUtil.getLoginIdAsLong());
        }
        return userAddressMapper.selectById(addressId);
    }

    @Override
    public List<UserAddress> likeRightAddress(String centGeoHash, int level) {
        // 获取前level位的前缀
        String prefix = centGeoHash.substring(0, UserMatchConstant.GEO_LEVEL_NUM - level);
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(UserAddress::getGeohash ,prefix)
                .eq(UserAddress::getIsDefault,AddressStateConstants.DEFAULT_ADDRESS);
        //匹配地址前缀相同的地址
        List<UserAddress> userAddressList=userAddressMapper.selectList(wrapper);
        return userAddressList;
    }


}
