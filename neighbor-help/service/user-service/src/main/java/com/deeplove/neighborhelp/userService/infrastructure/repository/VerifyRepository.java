package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.deeplove.neighborhelp.userService.domain.IRepository.IVerifyRepository;
import com.deeplove.neighborhelp.userService.domain.constant.RedisKeyConstants;
import com.deeplove.neighborhelp.userService.domain.service.SMSService;
import com.deeplove.neighborhelp.userService.domain.vao.PhoneCode;
import com.deeplove.neighborhelp.userService.interfaces.dto.FacialVerifyDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyResultDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class VerifyRepository implements IVerifyRepository {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    SMSService smsService;

    /**
     * 根据手机号码获取存储在 Redis 中的验证码。
     * 首先检查 Redis 中是否存在对应的验证码键，并且该键尚未过期。
     * 如果存在且未过期，则返回存储的验证码；否则返回 null。
     *
     * @param phone 手机号码，用于生成 Redis 中的键
     * @return 如果验证码存在且未过期，则返回验证码字符串；否则返回 null
     */
    @Override
    public String getPhoneCode(String phone) {
        String phoneVerifyKey= RedisKeyConstants.PHONE_VERIFY + phone;
        if (redisTemplate.hasKey(phoneVerifyKey) && redisTemplate.getExpire(phoneVerifyKey) > 0) {
            log.info("获取手机验证码：{}",redisTemplate.opsForValue().get(phoneVerifyKey));
            return redisTemplate.opsForValue().get(phoneVerifyKey);
        }
        return null;
    }

    @Override
    public boolean sendPhoneCode(String phone,String codeType) {
        String phoneVerifyKey= RedisKeyConstants.PHONE_VERIFY + phone;
        if (redisTemplate.getExpire(phoneVerifyKey) > 0) {
            log.info("手机验证码未过期：{}",redisTemplate.getExpire(phoneVerifyKey));
            return false;
        }
        return smsService.captcha(phone,codeType);
    }

    @Override
    public String getVerifyCode(String phone) {
        return "";
    }

    @Override
    public VerifyResultDto checkVerifyResult(String verifyResult) {
        return null;
    }

    @Override
    public boolean checkProfileMd5(FacialVerifyDto facialVerifyDto, VerifyResultDto verifyResultDto) {
        return false;
    }
}
