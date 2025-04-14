package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.service.CheckVerifyService;
import com.deeplove.neighborhelp.userService.interfaces.IController.IUserController;
import com.deeplove.neighborhelp.userService.interfaces.dto.*;
import com.deeplove.neighborhelp.userService.application.UserApplication;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.userService.interfaces.vo.VerifyVolunteerVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.domain.R;

import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import java.util.function.Function;

/**
 * 用户管理
 */
@RestController
public class UserController implements IUserController {
    @Autowired
    private UserApplication userApplication;
    @Autowired
    private CheckVerifyService checkVerifyService;

    @Override
    public R<UserProfileVo> getUserPublicProfile(long userId) {
        UserProfileVo userProfileVo = userApplication.getUserPublicProfile(userId);
        if (userProfileVo == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(userProfileVo);
    }

    @Override
    public R<User> getUserSelfProfile() {
        //用户未登录或者token过期都会报错
        /*if(!StpUtil.isLogin()){
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }*/
        User user = userApplication.getUserEditableProfile((Long) StpUtil.getLoginIdAsLong());
        if (user == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(user);
    }

    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return handleUpdate(userApplication::updateUserCompleteProfile, userProfileEditDto);
    }

    @Override
    public R<Object> updateDefaultAddress(Long addressId) {
        if(!userApplication.updateDefaultAddress(addressId)){
            return R.fail(ApiResponse.UPDATE_DEFAULT_ADDRESS_FALED.getCode(),ApiResponse.UPDATE_DEFAULT_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Object> deleteAddress(Long addressId) {
        if(!userApplication.deleteAddress(addressId)){
            return R.fail(ApiResponse.DELETE_ADDRESS_FALED.getCode(),ApiResponse.DELETE_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Object> saveAddress(UserAddress userAddress) {
        if(!userApplication.saveAddress(userAddress)){
            return R.fail(ApiResponse.SAVE_ADDRESS_FALED.getCode(),ApiResponse.SAVE_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<Object> updateAddress(UserAddress userAddress) {
        if(!userApplication.saveAddress(userAddress)){
            return R.fail(ApiResponse.UPDATE_ADDRESS_FALED.getCode(),ApiResponse.UPDATE_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<UserAddress> searchAddress(Long addressId) {
        UserAddress userAddress=userApplication.searchAddress(addressId);
        if(userApplication.searchAddress(addressId)==null){
            return R.fail(ApiResponse.NOT_FOUND_ADDRESS.getCode(),ApiResponse.NOT_FOUND_ADDRESS.getMsg());
        }
        return R.ok(userAddress);
    }

    @Override
    public R<Object> updatePhone(UserPhoneEditDto userPhoneEditDto) {
        if(!userApplication.updatePhone(userPhoneEditDto)){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        return R.ok();
    }

    /**
     * 用户修改实名认证信息
     * @param userRealProfileEditDto 用户实名信息
     * @return
     */
    @Override
    public R<Object> updateVerify(UserRealProfileEditDto userRealProfileEditDto) {
        if(!userApplication.updateVerify(userRealProfileEditDto)){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<VerifyVolunteerVo> verifyVolunteer(List<MultipartFile> pictures) {
        //用户未登录或者token无效
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        Long userId=(Long) StpUtil.getLoginIdAsLong();
        VerifyVolunteerVo verifyVolunteerVo=userApplication.VerifyVolunteer(userId,pictures);
        return R.ok(verifyVolunteerVo);
    }

    @Override
    public R<Object> updateAvatar(MultipartFile file) {
        //用户未登录或者token无效
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        Long userId=StpUtil.getLoginIdAsLong();
        User user=userApplication.updateAvator(file,userId);
        if(user==null){
            R.fail(ApiResponse.AVATAR_UPLOAD_FAIL.getCode(),ApiResponse.AVATAR_UPLOAD_FAIL.getMsg());
        }
        return R.ok();
    }

    @Override
    public R<List<UserInfoByIdVo>> getUserListByIds(List<Long> userIds) {
        List<UserInfoByIdVo> userInfoByIdVos=userApplication.getUserInfoByIds(userIds);
        if(userInfoByIdVos==null||userInfoByIdVos.isEmpty()){
            return  R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(userInfoByIdVos);
    }


    @Override
    public R<Object> deleteUser() {
        //用户未登录或者token无效
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        if(!userApplication.deleteUser((Long) StpUtil.getLoginIdAsLong())){
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(ApiResponse.SUCCESS.getCode(),ApiResponse.SUCCESS.getMsg());
    }

    @Override
    public R<UserSysInfoVo> getSysInfo(Long userId) {
        return null;
    }

    @Override
    public R<String> checkVerified() {
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        Long userId=(Long) StpUtil.getLoginIdAsLong();
        User user=checkVerifyService.CheckVerify(userId);
        if(user==null){
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        if(user.getRealName()==null||user.getIdNumber()==null){
            return R.ok("false");
        }
        return R.ok("true");
    }

    @Override
    public R<Map<String, List<UserProfileVo>>> getNearbyUser(Integer level, String centGeoHash) {
        Map<String, List<UserProfileVo>> userProfileVoMap=userApplication.getNearbyUser(level,centGeoHash);
        return R.ok(userProfileVoMap);
    }

    /**
     * 泛型的更新用户数据的操作，接受不同的dto和函数调用类型
     * @param updateFunc
     * @param dto
     * @return
     * @param <T>
     * @param <D>
     */
    private <T extends BaseDto, D> R<Object> handleUpdate(Function<T, D> updateFunc, T dto) {
        if (!StpUtil.isLogin()){
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        if(dto.getUserId()==null){
            dto.setUserId((Long) StpUtil.getLoginIdAsLong());
        }
        return updateFunc.apply(dto) != null ? R.ok() : R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
    }
}
