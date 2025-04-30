package com.deeplove.neighborhelp.userService.application;


import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.deeplove.community.common.core.service.KafkaProducerService;
import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserAddressRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserContactsRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.constant.AddressStateConstants;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.deeplove.neighborhelp.userService.domain.enums.UserRole;
import com.deeplove.neighborhelp.userService.domain.service.PhoneVerifyService;
import com.deeplove.neighborhelp.userService.domain.service.RoleService;
import com.deeplove.neighborhelp.userService.domain.service.UserProfileService;
import com.deeplove.neighborhelp.userService.infrastructure.redis.UserRedis;
import com.deeplove.neighborhelp.userService.interfaces.dto.*;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.utils.GenericConverter;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.VerifyVolunteerVo;
import com.deeplove.neighborhelp.userService.util.JsonUtil;
import com.deeplove.neighborhelp.userService.util.FacialRecognitionUtil;
import com.deeplove.neighborhelp.userService.util.WXPhoneUtil;
import com.github.pagehelper.util.StringUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.ip.IpUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

import static com.deeplove.community.common.core.constant.KafkaTopicConstant.USER_EVENT_LOGIN_TOPIC;

@Slf4j
@Service
public class UserApplication {
    @Autowired
    private ISysUserRepository sysUserRepository;
    @Autowired
    private IUserAddressRepository userAddressRepository;
    @Autowired
    private IUserContactsRepository userContactsRepository;

    @Autowired
    RoleService roleService;
    @Autowired
    UserProfileService userProfileService;
    @Autowired
    PhoneVerifyService phoneVerifyService;

    @Autowired
    UserRedis userRedis;
    @Autowired
    IFileClient remoteFileService;

    @Autowired
    JsonUtil jsonUtil;
    @Autowired
    WXPhoneUtil wxPhoneUtil;
    @Autowired
    FacialRecognitionUtil facialRecognitionUtil;

    @Autowired(required = false)
    private KafkaProducerService producerService;

    /**
     * 用户手机号登录接口
     * @param phone
     * @param accessCode
     * @return
     */
    public Long login(String phone, String accessCode) {
        // 校验参数
        if (phone == null || accessCode == null) {
            log.error("手机号或验证码为空");
            return null;
        }
        //todo 正式环境改回来
//        if(!phoneVerifyService.checkPhoneCode(phone,accessCode)) {
//            return null;
//        }

        User user = sysUserRepository.getSysUserByPhone(phone);

        if (user == null) {
            user = User.register(phone);
            roleService.saveVolunteerRole(user.getUserId(),user.getRoleKeys().get(0));
        }
        //获取在线头像
        if(!StringUtil.isEmpty(user.getAvatar())){
            String httpAvatar=remoteFileService.getPhotoUrl(user.getAvatar(),user.getUserId().toString()).getData();
            user.setHttpavatar(httpAvatar);
        }
        // 登录并保存该用户
        user.setLoginIp(IpUtils.getHostIp());
        user.setLoginDate(new Date());
        sysUserRepository.save(user);
        //向kafka消息队列发送消息
        sendLoginMsg(user);
        return user.getUserId();
    }

    /**
     * 用户登录发送kafak消息
     * @param user
     */
    private void sendLoginMsg(User user) {
        Map<String, Object> data = new HashMap<>();
        data.put("userId", user.getUserId());
        data.put("loginTime", user.getLoginDate());
        data.put("roles", user.getRoleKeys());
        if (producerService != null) {
            producerService.send(USER_EVENT_LOGIN_TOPIC, JSON.toJSONString(data));
        }
    }

    /**
     * 获取其他用户的个人资料
     * @param userId
     * @return
     */
    public UserProfileVo getUserPublicProfile(Long userId) {
        User user = sysUserRepository.getSysUserById(userId);
        if (user == null) {
            log.error("用户不存在");
            return null;
        }
        //根据生日计算年龄
        Integer age=calculateAge(user.getBirthday());
        //获取用户地址和联系人信息
        List<UserContact> userContacts = userContactsRepository.getUserContactsByUserId(userId);
        UserAddress userAddress = userAddressRepository.getUserAddressesByDeauft(userId);
        //处理用户敏感信息
        user.desensitize();
        UserProfileVo userProfileVo=new UserProfileVo().builder()
                .userId(user.getUserId())
                .phone(user.getPhonenumber())
                .sex(user.getSex())
                .age(age)
                //获取的是用户的头像http在线地址
                .avatar(user.getHttpavatar())
                .realName(user.getRealName())
                .idNumber(user.getIdNumber())
                .remark(user.getRemark())
                .addresses(userAddress)
                .contacts(userContacts)
                .build();
        return userProfileVo;
    }

    /**
     * 获取用户自己的个人资料
     * @param id
     * @return
     */
    public User getUserEditableProfile(Long id) {
        User user = sysUserRepository.getSysUserById(id);
        if (user == null) {
            log.error("用户不存在");
            return null;
        }
        user.desensitize();
        List<UserContact> userContacts = userContactsRepository.getUserContactsByUserId(id);
        List<UserAddress> userAddresses = userAddressRepository.getUserAddressesByUserId(id);
        user.setAddresses(userAddresses);
        user.setContacts(userContacts);
        return user;
    }

    /**
     * 注销用户
     * @param loginId
     * @return
     */
    public boolean deleteUser(Long loginId) {
        User user = sysUserRepository.getSysUserById(loginId);
        //用户订单和钱余额判定由前端调用 这里不在处理
        if (user == null) {
            log.error("用户不存在");
            return false;
        }
        user.delete();
        return sysUserRepository.updateOnly(user);
    }

    /**
     * 社工认证接口
     * @param userId
     * @param pictures
     * @return
     */
    public VerifyVolunteerVo VerifyVolunteer(Long userId,List<MultipartFile> pictures){
        User user=sysUserRepository.getSysUserById(userId);
        if(user==null){
            log.error("用户不存在");
            return null;
        }
        VerifyVolunteerVo verifyVolunteerVo=new VerifyVolunteerVo();
        List<String> photos=new ArrayList<>();
        //添加认证图片
        String volunteer="";
        int size=pictures.size();
        // 遍历处理文件
        for (MultipartFile file : pictures) {
            if (!file.isEmpty()) {
                // 保存文件
                String fileName = remoteFileService.uploadFile(file,userId.toString()).getData();
                if(StringUtil.isEmpty(fileName)){
                    log.error("上传文件失败");
                    return null;
                }
                //获取在线url
                String url = remoteFileService.getPhotoUrl(fileName,userId.toString()).getData();
                if(StringUtil.isEmpty(url)){
                    log.error("获取在线url失败");
                    return null;
                }
                //数据库存储的是文件名，返回的是在线链接
                volunteer+=fileName;
                photos.add(url);
            }
            size--;
            if (size!=0){
                volunteer+=",";
            }
        }
        //数据库相关操作
        user.setVolunteer(volunteer);
        try {
            //更新用户社工照片字段
            sysUserRepository.updateOnly(user);
            //新增用户社工角色
            roleService.saveVolunteerRole(userId, UserRole.WORKER.getRoleKey());
            //更新缓存user:sysinfo:{userId}中的role，新增社工角色id
            userRedis.updateUserRole(userId,UserRole.WORKER.getRoleKey());
            verifyVolunteerVo.setPictures(photos);
            return verifyVolunteerVo;
        }catch (Exception e){
            log.error("数据库操作失败",e.toString());
            return null;
        }

    }

    /**
     * 微信登录接口
     * @param code
     * @return
     */
    public Long loginByWxCode(String code) {
        // 1.接收小程序发送的code
        // 2.开发者服务器 登录凭证校验接口 appi + appsecret + code
        //String phone = jsonUtil.getPhoneNumber(code);
        String phone = wxPhoneUtil.getPhoneNumber(code);
        // 校验参数
        if (phone==null||phone.isEmpty()) {
            log.error("手机号为空");
            return null;
        }
        // 获取或新建用户
        User user = sysUserRepository.getSysUserByPhone(phone);

        if (user == null) {
            user = User.register(phone);
            //保存用户角色
            roleService.saveVolunteerRole(user.getUserId(), user.getRoleKeys().get(0));
        }

        //获取在线头像
        if(user.getAvatar()!=null&&!user.getAvatar().isEmpty()){
            String httpAvatar=remoteFileService.getPhotoUrl(user.getAvatar(),user.getUserId().toString()).getData();
            user.setHttpavatar(httpAvatar);
        }
        // 登录并保存该用户
        user.setLoginIp(IpUtils.getHostIp());
        user.setLoginDate(new Date());
        sysUserRepository.save(user);
        //向kafka消息队列发送消息
        sendLoginMsg(user);
        return user.getUserId();
    }

    /**
     * 更新用户资料
     * @param userProfileEditDto
     * @return
     */
    public User updateUserCompleteProfile(UserProfileEditDto userProfileEditDto) {
        userProfileEditDto.setUserId(StpUtil.getLoginIdAsLong());
        User user = this.<UserProfileEditDto>updateUserProfile(userProfileEditDto);
        if(user==null){
            log.error("更新用户资料失败");
            return null;
        }
        try {
            //更新缓存
            userRedis.updateUserInfo(sysUserRepository.getUser(user.getUserId()));
            // 更新用户地址
            userProfileService.updateUserAddress(user);
            // 更新用户联系人
            userProfileService.updateUserContact(user);
            return user;
        }catch (Exception e){
            log.error("数据库操作失败",e.toString());
            return null;
        }
    }

    /**
     * 更新用户头像
     * @param file
     * @param userId
     * @return
     */
    @Transactional
    public User updateAvator(MultipartFile file,Long userId) {
        User user=sysUserRepository.getSysUserById(userId);
        //删除旧的头像
        if(user.getAvatar()!=null&&!user.getAvatar().isEmpty()){
            remoteFileService.deleteFile(user.getAvatar(),userId.toString());
        }
        //上传新的头像
        String fileName=remoteFileService.uploadFile(file,userId.toString()).getData();
        if(fileName==null||fileName.isEmpty()){
            log.error("上传头像失败");
            return null;
        }
        //获取头像连接
        String httpAvatar=remoteFileService.getPhotoUrl(fileName,userId.toString()).getData();
        //更新redis缓存
        user.setAvatar(fileName);
        user.setHttpavatar(httpAvatar);
        userRedis.updateUserAvatar(user);
        //更新用户
        return  sysUserRepository.updateOnly(user)? user : null;

    }

    /**
     * 更新用户表信息
     * @param dto
     * @return
     * @param <T>
     */
    public <T extends BaseDto> User updateUserProfile(T dto) {
        User user = GenericConverter.of(User.class).convert(dto);
        return sysUserRepository.updateOnly(user) ? user : null;
    }

    /**
     * 根据用户id获取用户系统信息
     * @param userId
     * @return
     */
    public UserSysInfoVo getUserSysInfo(Long userId) {
        User user = sysUserRepository.getUserSysInfo(userId);
        if(user==null){
            log.error("用户不存在");
            return null;
        }
        return UserSysInfoVo.builder()
                .userId(user.getUserId())
                .loginTime(user.getLoginDate().getTime())
                .roles(user.getRoleKeys())
                .build();
    }


    /**
     * 根据生日计算年龄
     * @param birthday 生日
     * @return 年龄
     */
    private Integer calculateAge(Date birthday) {
        if (birthday == null) {
            return null;
        }
        LocalDate birthDate = birthday.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate currentDate = LocalDate.now();
        return Period.between(birthDate, currentDate).getYears();
    }

    /**
     * 修改手机号
     */
    public boolean updatePhone(UserPhoneEditDto userPhoneEditDto){
        //校验手机验证码
        if(phoneVerifyService.checkPhoneCode(userPhoneEditDto.getNewPhone(),userPhoneEditDto.getNewAccessCode())==false){
            log.error("验证码错误");
            return false;
        }
        Long userId=StpUtil.getLoginIdAsLong();
        //获取用户信息
        User user=sysUserRepository.getSysUserById(userId);
        user.setPhonenumber(userPhoneEditDto.getNewPhone());
        //更新用户表
        if(!sysUserRepository.updateOnly(user)){
            log.error("数据库更新用户手机号失败",userPhoneEditDto);
            return false;
        }
        //修改redis
        userRedis.updateUserInfo(user);
        return true;
    }

    /**
     * 实名认证接口
     * @param userRealProfileEditDto
     * @return
     */
    public int updateVerify(UserRealProfileEditDto userRealProfileEditDto){
        //校验身份证号和姓名,如果有问题返回1
        if(!facialRecognitionUtil.checkIdentityInfo(userRealProfileEditDto).equals("0")){
            return 1;
        }
        //数据库操作问题 返回2
        Long userId=StpUtil.getLoginIdAsLong();
        User user=sysUserRepository.getSysUserById(userId);
        if(user==null){
            log.error("用户不存在");
            return 2;
        }
        //更新用户实名信息
        user.setIdNumber(userRealProfileEditDto.getIdNumber());
        user.setRealName(userRealProfileEditDto.getRealName());
        if(sysUserRepository.updateOnly(user)==false){
            log.error("数据库更新用户实名信息失败",userRealProfileEditDto);
            return 2;
        }
        //更新实名信息到redis
        userRedis.updateUserInfo(user);
        //正确返回0
        return 0;
    }

    /**
     * 内部接口 根据用户id获取用户信息
     * @param userIds
     * @return
     */
    public List<UserInfoByIdVo> getUserInfoByIds(List<Long> userIds) {
        List<UserInfoByIdVo> userList=new ArrayList<>();
        for(Long userId:userIds){
            User user = sysUserRepository.getSysUserById(userId);
            if (user == null) {
                userList.add(null);
                continue;
            }
            UserInfoByIdVo userInfoByIdVo=new UserInfoByIdVo().builder()
                    .userId(user.getUserId())
                    .avatar(user.getHttpavatar())
                    .realName(user.getRealName())
                    .userName(user.getUserName())
                    .nickName(user.getNickName())
                    .phoneNumber(user.getPhonenumber())
                    .build();
            userList.add(userInfoByIdVo);
        }

        return userList;
    }

    /**
     * 更新默认地址
     * @param addressId
     * @return
     */
    @DS("neighbor")
    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "transactionManager")
    public boolean updateDefaultAddress(Long addressId){
        Long userId=StpUtil.getLoginIdAsLong();
        //将原来的默认地址改为非默认地址
        UserAddress userAddress=userAddressRepository.getUserAddressesByDeauft(userId);
        if(userAddress!=null){
            userAddress.setIsDefault(AddressStateConstants.NOT_DEFAULT_ADDRESS);
            if(userAddressRepository.updateUserAddress(userAddress)==false)
            {
                log.error("数据库更新用户默认地址失败",addressId);
                return false;
            }
        }
        //修改新的默认地址
        UserAddress userDefaultAddress=userAddressRepository.getUserAddressesByAddressId(addressId);
        userDefaultAddress.setIsDefault(AddressStateConstants.DEFAULT_ADDRESS);
        return userAddressRepository.updateUserAddress(userDefaultAddress);
    }

    /**
     * 删除地址
     * @param addressId
     * @return
     */
    public boolean deleteAddress(Long addressId){
        return userAddressRepository.deleteUserAddresses(addressId);
    }

    /**
     * 根据地址id查询地址，传入0的情况下下返回默认地址
     * @param addressId
     * @return
     */
    public UserAddress searchAddress(Long addressId){
        return userAddressRepository.searchAddresses(addressId);
    }

    /**
     * 插入或更新用户地址
     * @param userAddress
     * @return
     */
    public boolean saveAddress(UserAddress userAddress){
        return userAddressRepository.saveAddresses(userAddress);
    }

    /**
     * 匹配附近用户
     * @param level
     * @param centGeoHash
     * @return
     */
    public Map<String, List<UserProfileVo>> getNearbyUser(Integer level, String centGeoHash) {
        if (centGeoHash == null || centGeoHash.length() != 12 || level <= 0 || level > 3) {
            log.error("Invalid geohash or level");
            throw new IllegalArgumentException("Invalid geohash or level");
        }
        // 匹配前缀相同的地址
        List<UserAddress> userAddressList = userAddressRepository.likeRightAddress(centGeoHash, level);

        userAddressList.sort(Comparator.comparingInt(userAddress ->
                getMatchLength(userAddress.getGeohash(), centGeoHash)));
        Collections.reverse(userAddressList);

        // 分组操作
        return userAddressList.stream()
                .map(this::getUserProfile)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(userProfileVo -> {
                    // 假设 UserProfileVo 关联的 UserAddress 可以通过某种方式获取 GeoHash
                    // 这里简化为从原始的 UserAddress 列表中获取对应的 GeoHash
                    for (UserAddress address : userAddressList) {
                        if (address.getUserId().equals(userProfileVo.getUserId())) {
                            return address.getGeohash();
                        }
                    }
                    return null;
                }));
    }

    /**
     * 从地址信息获取userId 进一步获取UserProfile
     * @param userAddress
     * @return
     */
    private UserProfileVo getUserProfile(UserAddress userAddress) {
        return getUserPublicProfile(userAddress.getUserId());
    }

    /**
     * geohash匹配函数
     * @param geoHash
     * @param centGeohash
     * @return
     */
    private int getMatchLength(String geoHash, String centGeohash) {
        if (StringUtils.isEmpty(geoHash) || StringUtils.isEmpty(centGeohash)) {
            return 0;
        }
        int minLength = Math.min(geoHash.length(), centGeohash.length());
        for (int i = 0; i < minLength; i++) {
            if (geoHash.charAt(i) != centGeohash.charAt(i)) {
                return i;
            }
        }
        return minLength;
    }

    /**
     * 用户登出
     * @return
     */
    public boolean logout(){
        Long userId=StpUtil.getLoginIdAsLong();
        return userRedis.deleteUserProfile(userId);
    }

    public boolean saveUserRole(AddRoleDto addRoleDto){
        return roleService.saveVolunteerRole(addRoleDto.getUserId(),addRoleDto.getRoleKey());
    }

}
