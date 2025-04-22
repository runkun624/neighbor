package com.deeplove.neighborhelp.userService.infrastructure.feignFallback;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.dto.*;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;

import com.deeplove.neighborhelp.userService.interfaces.vo.VerifyVolunteerVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import java.util.Map;

/**
 * UserController的降级响应
 * 使用方法：
 * - 继承IUserController实现feign客户端
 * - 在feign注解中添加@FeignClient(value = "user-service", fallback = IUserControllerFallBack.class)
 */
@Component
public class IUserControllerFallBack implements IUserClient {
    @Override
    public R<UserProfileVo> getUserPublicProfile(long userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<User> getUserSelfProfile() {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updatePhone(UserPhoneEditDto userPhoneEditDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updateVerify(UserRealProfileEditDto userRealProfileEditDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<VerifyVolunteerVo> verifyVolunteer(List<MultipartFile> pictures) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updateAvatar(MultipartFile file) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updateDefaultAddress(Long addressId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> deleteAddress(Long addressId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> saveAddress(UserAddress userAddress) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> updateAddress(UserAddress userAddress) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
    @Override
    public R<UserAddress> searchAddress(Long addressId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<List<UserInfoByIdVo>> getUserListByIds(List<Long> UserIds) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }


    @Override
    public R<Object> deleteUser() {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<UserSysInfoVo> getSysInfo(Long userId) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<String> checkVerified() {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Map<String, List<UserProfileVo>>> getNearbyUser(Integer level, String centGeoHash) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> addUserRole(AddRoleDto addRoleDto) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public R<Object> sendNoticeSMS(String phone) {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
}