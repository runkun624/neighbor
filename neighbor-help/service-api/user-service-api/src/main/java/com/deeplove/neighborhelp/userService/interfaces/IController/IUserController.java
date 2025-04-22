package com.deeplove.neighborhelp.userService.interfaces.IController;

import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.interfaces.dto.AddRoleDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserPhoneEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserRealProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.VerifyVolunteerVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 用户模块接口
 *
 * @author wenyuhang
 */

public interface IUserController {

    String PUBLIC_API_PREFIX = "/user";

    /**
     * 普通用户查看其它用户的基本资料
     *
     * @param userId Long
     * @return UserBasicVo
     */
    @GetMapping(PUBLIC_API_PREFIX + "/profile/{userId}")
    R<UserProfileVo> getUserPublicProfile(@PathVariable long userId);


    /**
     * 获取用户自己的资料
     *
     * @return UserBasicVo
     */
    @GetMapping(PUBLIC_API_PREFIX + "/profile")
    R<User> getUserSelfProfile();

    /**
     * 修改用户资料
     *
     * @param userProfileEditDto UserBasicVo
     * @return R
     */
    @PutMapping(value=PUBLIC_API_PREFIX + "/profile",consumes = "application/json")
    R<Object> updateUserInfo(@RequestBody UserProfileEditDto userProfileEditDto);

    /**
     * 修改用户手机号
     *
     * @param userPhoneEditDto 用户新手机号
     * @return R
     */
    @PutMapping(PUBLIC_API_PREFIX + "/phone")
    R<Object> updatePhone(@RequestBody UserPhoneEditDto userPhoneEditDto);

    /**
     * 删除用户
     *
     * @return R
     */
    @DeleteMapping(PUBLIC_API_PREFIX)
    R<Object> deleteUser();


    @GetMapping(PUBLIC_API_PREFIX + "/sysinfo/{userId}")
    R<UserSysInfoVo> getSysInfo(@PathVariable Long userId);

    /**
     * 查询用户是否实名
     * @return
     */
    @GetMapping(PUBLIC_API_PREFIX+"/verify")
    R<String> checkVerified();

    /**
     * 修改用户实名信息
     *
     * @param userRealProfileEditDto 用户实名信息
     * @return R
     */
    @PutMapping(PUBLIC_API_PREFIX + "/verify")
    R<Object> updateVerify(@RequestBody UserRealProfileEditDto userRealProfileEditDto);

    /**
     * 社工认证
     * @return
     */
    @PutMapping(PUBLIC_API_PREFIX+"/verify/volunteer")
    R<VerifyVolunteerVo> verifyVolunteer(@RequestPart List<MultipartFile> pictures);

    /**
     * 更新头像
     * @return
     */
    @PostMapping(value = PUBLIC_API_PREFIX+"/avatar")
    R<Object> updateAvatar(@RequestPart MultipartFile file);

    /**
     * 修改用户默认地址
     * @param addressId
     * @return
     */
    @PostMapping(PUBLIC_API_PREFIX+"/updateDefaultAddress")
    public R<Object> updateDefaultAddress(@RequestParam("addressId")  Long addressId);

    /**
     * 删除用户地址
     * @param addressId
     * @return
     */
    @DeleteMapping(PUBLIC_API_PREFIX+"/deleteAddress")
    public R<Object> deleteAddress(@RequestParam("addressId")  Long addressId);

    /**
     * 新增用户地址
     * @param userAddress
     * @return
     */
    @PostMapping(PUBLIC_API_PREFIX+"/saveAddress")
    public R<Object> saveAddress(@RequestBody UserAddress userAddress);
    /**
     * 编辑用户地址
     * @param userAddress
     * @return
     */
    @PostMapping(PUBLIC_API_PREFIX+"/updateAddress")
    public R<Object> updateAddress(@RequestBody UserAddress userAddress);

    /**
     * 查询地址，传值为0的条件下传入默认地址
     * @param addressId
     * @return
     */
    @GetMapping(PUBLIC_API_PREFIX+"/getAddress")
    public R<UserAddress> searchAddress(Long addressId);

    /**
     * 根据用户id获取用户信息
     * 内部调用接口
     * @param userIds
     * @return
     */
    @PostMapping("/user/list")
    R<List<UserInfoByIdVo>> getUserListByIds(@RequestBody  List<Long> userIds);

    /**内部调用接口
     * 根据输入获取附近的用户
     * 匹配逻辑参考 com.deeplove.neighborhelp.orderservice.service.impl.OrderServiceImpl#getNearbyOrderList(java.lang.String, int)
     * 经纬度转geohash方法参考 com.deeplove.neighborhelp.orderservice.service.impl.OrderServiceImpl#getLatlon(com.deeplove.neighborhelp.order.service.api.model.CommunityOrderDto)
     * @param level 范围级别
     * @param centGeoHash geohash
     * @return 附近用户列表, map 的key为 geohash, value为 geohash相相同的用户列表
     */
    @GetMapping("/user/getNearbyUser")
    R<Map<String, List<UserProfileVo>>> getNearbyUser(@RequestParam("level") Integer level, @RequestParam String centGeoHash);

    /**
     * 添加用户角色
     * @param addRoleDto
     * @return
     */
    @PostMapping("/user/addRole")
    R<Object> addUserRole(@RequestBody AddRoleDto addRoleDto);

    /**
     * 发送通知短信
     * 内部调用接口
     * @param phone
     * @return
     */
    @GetMapping(PUBLIC_API_PREFIX+"/sendNotice")
    R<Object> sendNoticeSMS(@RequestParam String phone);

}