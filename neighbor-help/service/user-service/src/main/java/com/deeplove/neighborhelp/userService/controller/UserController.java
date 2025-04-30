package com.deeplove.neighborhelp.userService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.service.CheckVerifyService;
import com.deeplove.neighborhelp.userService.domain.service.SMSService;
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

    @Autowired
    SMSService smsService;

    /**
     * 不同用户之间获取用户信息
     * @param userId Long
     * @return
     */
    @Override
    public R<UserProfileVo> getUserPublicProfile(long userId) {
        UserProfileVo userProfileVo = userApplication.getUserPublicProfile(userId);
        if (userProfileVo == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(userProfileVo);
    }

    /**
     * 用户获取自己的信息
     * @return
     */
    @Override
    public R<User> getUserSelfProfile() {
        //用户未登录或者token过期都会报错
        if(!StpUtil.isLogin()){
            return R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        User user = userApplication.getUserEditableProfile((Long) StpUtil.getLoginIdAsLong());
        if (user == null) {
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(user);
    }

    /**
     * 更新用户资料
     * @param userProfileEditDto UserBasicVo
     * @return
     */
    @Override
    public R<Object> updateUserInfo(UserProfileEditDto userProfileEditDto) {
        return handleUpdate(userApplication::updateUserCompleteProfile, userProfileEditDto);
    }

    /**
     * 更新默认地址
     * @param addressId
     * @return
     */
    @Override
    public R<Object> updateDefaultAddress(Long addressId) {
        if(!userApplication.updateDefaultAddress(addressId)){
            return R.fail(ApiResponse.UPDATE_DEFAULT_ADDRESS_FALED.getCode(),ApiResponse.UPDATE_DEFAULT_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    /**
     * 根据地址id删除地址
     * @param addressId
     * @return
     */
    @Override
    public R<Object> deleteAddress(Long addressId) {
        if(!userApplication.deleteAddress(addressId)){
            return R.fail(ApiResponse.DELETE_ADDRESS_FALED.getCode(),ApiResponse.DELETE_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    /**
     * 新增用户地址
     * @param userAddress
     * @return
     */
    @Override
    public R<Object> saveAddress(UserAddress userAddress) {
        if(!userApplication.saveAddress(userAddress)){
            return R.fail(ApiResponse.SAVE_ADDRESS_FALED.getCode(),ApiResponse.SAVE_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    /**
     * 更新用户地址
     * @param userAddress
     * @return
     */
    @Override
    public R<Object> updateAddress(UserAddress userAddress) {
        if(!userApplication.saveAddress(userAddress)){
            return R.fail(ApiResponse.UPDATE_ADDRESS_FALED.getCode(),ApiResponse.UPDATE_ADDRESS_FALED.getMsg());
        }
        return R.ok();
    }

    /**
     * 查找用户地址
     * @param addressId
     * @return
     */
    @Override
    public R<UserAddress> searchAddress(Long addressId) {
        UserAddress userAddress=userApplication.searchAddress(addressId);
        if(userAddress==null){
            return R.fail(ApiResponse.NOT_FOUND_ADDRESS.getCode(),ApiResponse.NOT_FOUND_ADDRESS.getMsg());
        }
        return R.ok(userAddress);
    }

    /**
     * 更新用户手机号
     * @param userPhoneEditDto 用户新手机号
     * @return
     */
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
        int result=userApplication.updateVerify(userRealProfileEditDto);
        if(result==1){
            return R.fail(ApiResponse.VERIFY_FAILED.getCode(),ApiResponse.VERIFY_FAILED.getMsg());
        }
        if(result==2){
            return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
        }
        return R.ok();
    }

    /**
     * 社工认证
     * @param pictures
     * @return
     */
    @Override
    public R<VerifyVolunteerVo> verifyVolunteer(List<MultipartFile> pictures) {
        //用户未登录或者token无效
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        Long userId=StpUtil.getLoginIdAsLong();
        VerifyVolunteerVo verifyVolunteerVo=userApplication.VerifyVolunteer(userId,pictures);
        if(verifyVolunteerVo==null){
            R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(verifyVolunteerVo);
    }

    /**
     * 更新用户头像
     * @param file
     * @return
     */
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

    /**
     * 内部接口  根据用户id组获取用户信息
     * @param userIds
     * @return
     */
    @Override
    public R<List<UserInfoByIdVo>> getUserListByIds(List<Long> userIds) {
        List<UserInfoByIdVo> userInfoByIdVos=userApplication.getUserInfoByIds(userIds);
        if(userInfoByIdVos==null||userInfoByIdVos.isEmpty()){
            return  R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(userInfoByIdVos);
    }

    /**
     * 注销用户，逻辑删除
     * @return
     */
    @Override
    public R<Object> deleteUser() {
        //用户未登录或者token无效
        if(!StpUtil.isLogin()){
            R.fail(ApiResponse.INVALID_ACCESS.getCode(),ApiResponse.INVALID_ACCESS.getMsg());
        }
        if(!userApplication.deleteUser(StpUtil.getLoginIdAsLong())){
            return R.fail(ApiResponse.USER_NOT_FOUND.getCode(),ApiResponse.USER_NOT_FOUND.getMsg());
        }
        return R.ok(ApiResponse.SUCCESS.getCode(),ApiResponse.SUCCESS.getMsg());
    }

    @Override
    public R<UserSysInfoVo> getSysInfo(Long userId) {
        return null;
    }

    /**
     * 社工认证校验
     * @return
     */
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

    /**
     * 内部接口 获取范围级别内的社工组
     * @param level 范围级别
     * @param centGeoHash geohash
     * @return
     */
    @Override
    public R<Map<String, List<UserProfileVo>>> getNearbyUser(Integer level, String centGeoHash) {
        Map<String, List<UserProfileVo>> userProfileVoMap=userApplication.getNearbyUser(level,centGeoHash);
        return R.ok(userProfileVoMap);
    }

    /**
     * 添加角色,成功返回200
     * @param addRoleDto
     * @return
     */
    @Override
    public R<Object> addUserRole(AddRoleDto addRoleDto) {
        if(userApplication.saveUserRole(addRoleDto)==false){
            return R.fail(ApiResponse.SAVE_USER_ROLE_FAILED.getCode(),ApiResponse.SAVE_USER_ROLE_FAILED.getMsg());
        }
        return R.ok();
    }

    /**
     * 发送订单状态改变通知短信
     * @param userId
     * @return
     */
    @Override
    public R<Object> sendNoticeSMS(Long userId) {
        String phone=userApplication.getUserEditableProfile(userId).getPhonenumber();
        if(smsService.sendNotice(phone)==false){
            return R.fail(ApiResponse.SMS_FAIL.getCode(),ApiResponse.SMS_FAIL.getMsg());
        }
        return R.ok();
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
