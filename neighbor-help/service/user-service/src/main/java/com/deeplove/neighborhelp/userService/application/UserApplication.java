package com.deeplove.neighborhelp.userService.application;


import com.deeplove.neighborhelp.userService.domain.IRepository.ISysUserRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserAddressRepository;
import com.deeplove.neighborhelp.userService.domain.IRepository.IUserContactsRepository;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.domain.entity.UserContact;
import com.deeplove.neighborhelp.userService.domain.enums.UserRole;
import com.deeplove.neighborhelp.userService.domain.service.PhoneVerifyService;
import com.deeplove.neighborhelp.userService.domain.service.UserProfileService;
import com.deeplove.neighborhelp.userService.domain.service.VolunteerRoleService;
import com.deeplove.neighborhelp.userService.infrastructure.redis.UserRedis;
import com.deeplove.neighborhelp.userService.interfaces.dto.BaseDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.UserProfileEditDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyVolunteerDto;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.deeplove.community.common.core.utils.GenericConverter;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.VerifyVolunteerVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class UserApplication {
    @Autowired
    private ISysUserRepository sysUserRepository;
    @Autowired
    private IUserAddressRepository userAddressRepository;
    @Autowired
    private IUserContactsRepository userContactsRepository;

    @Autowired
    VolunteerRoleService volunteerRoleService;
    @Autowired
    UserProfileService userProfileService;
    @Autowired
    PhoneVerifyService phoneVerifyService;

    @Autowired
    UserRedis userRedis;
    @Autowired
    IFileClient remoteFileService;


    public Long login(String phone, String accessCode) {
        // 校验参数
        if (phone == null || accessCode == null) {
            return null;
        }
        //todo 验证码暂时未实现  直接忽略这一步 检查手机号和验证码
//        if(!phoneVerifyService.checkPhoneCode(phone,accessCode)) {
//            return null;
//        }
        // 获取或新建用户
        User user = sysUserRepository.getSysUserByPhone(phone);
        if (user == null) {
            user = User.register(phone);
        }
        //获取在线头像
        if(user.getAvatar()!=null&&!user.getAvatar().isEmpty()){
            String httpAvatar=remoteFileService.getPhotoUrl(user.getAvatar(),user.getPhonenumber()).getData();
            user.setHttpavatar(httpAvatar);
        }
        // 登录并保存该用户
        user.login();
        sysUserRepository.save(user);
        return user.getUserId();
    }

    /**
     * 获取其他用户的个人资料
     * @param userId
     * @return
     */
    public UserProfileVo getUserPublicProfile(Long userId) {
        User user = sysUserRepository.getSysUserById(userId);
        if (user == null) {
            return null;
        }
        Integer age=calculateAge(user.getBirthday());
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
            return null;
        }
        List<UserContact> userContacts = userContactsRepository.getUserContactsByUserId(id);
        List<UserAddress> userAddresses = userAddressRepository.getUserAddressesByUserId(id);
        user.setAddresses(userAddresses);
        user.setContacts(userContacts);
        return user;
    }

    /**
     * 注销用户
     * @param loginId
     * @param verifyResult
     * @return
     */
    public boolean deleteUser(Long loginId,String verifyResult) {
        User user = sysUserRepository.getSysUserById(loginId);

        //todo 使用verifyResult字段进行人脸识别验证
        //用户订单和钱余额判定由前端调用 这里不在处理
        if (user == null) {
            return false;
        }
        user.delete();
        return sysUserRepository.updateOnly(user);
    }
    public VerifyVolunteerVo VerifyVolunteer(Long userId,List<MultipartFile> pictures){
        User user=sysUserRepository.getSysUserById(userId);
        VerifyVolunteerVo verifyVolunteerVo=new VerifyVolunteerVo();
        List<String> photos=new ArrayList<>();
        //添加认证图片
        String volunteer="";
        int size=pictures.size();
        // 遍历处理文件
        for (MultipartFile file : pictures) {
            if (!file.isEmpty()) {
                // 保存文件
                String fileName = remoteFileService.uploadFile(file,user.getPhonenumber()).getData();
                //获取在线url
                String url = remoteFileService.getPhotoUrl(fileName,user.getPhonenumber()).getData();
                //数据库存储的是文件名，返回的是在线链接
                volunteer+=fileName;
                photos.add(url);
            }
            size--;
            if (size!=0){
                volunteer+=",";
            }
        }
        user.setVolunteer(volunteer);
        //更新用户社工照片字段
        sysUserRepository.updateOnly(user);
        //新增用户社工角色
        volunteerRoleService.saveVolunteerRole(userId, UserRole.WORKER.getRoleKey());
        //更新缓存user:sysinfo:{userId}中的role，新增社工角色id
        System.out.println(UserRole.WORKER.getRoleKey());
        userRedis.updateUserRole(userId,UserRole.WORKER.getRoleKey());
        verifyVolunteerVo.setPictures(photos);
        return verifyVolunteerVo;
    }


    public void loginByWxCode(String code) {
        // 调用微信sdk获取phone
        String phone = "";
    }

    /**
     * 更新用户资料
     * @param userProfileEditDto
     * @return
     */
    public User updateUserCompleteProfile(UserProfileEditDto userProfileEditDto) {
        User user = this.<UserProfileEditDto>updateUserProfile(userProfileEditDto);
        //更新缓存
        userRedis.updateUserInfo(sysUserRepository.getSysUserById(user.getUserId()));
        // 更新用户地址
        userProfileService.updateUserAddress(user);
        // 更新用户联系人
        userProfileService.updateUserContact(user);
        return user;
    }
    @Transactional
    public User updateAvator(MultipartFile file,Long userId) {
        User user=sysUserRepository.getSysUserById(userId);
        //删除旧的头像
        if(user.getAvatar()!=null&&!user.getAvatar().isEmpty()){
            remoteFileService.deleteFile(user.getAvatar(),user.getPhonenumber());
        }
        //上传新的头像
        String fileName=remoteFileService.uploadFile(file,user.getPhonenumber()).getData();
        if(fileName==null||fileName.isEmpty()){
            return null;
        }
        //获取头像连接
        String httpAvatar=remoteFileService.getPhotoUrl(fileName,user.getPhonenumber()).getData();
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

    public UserSysInfoVo getUserSysInfo(Long userId) {
        User user = sysUserRepository.getUserSysInfo(userId);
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

}
