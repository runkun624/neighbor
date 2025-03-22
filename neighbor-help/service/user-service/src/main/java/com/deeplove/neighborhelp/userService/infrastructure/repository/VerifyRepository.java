package com.deeplove.neighborhelp.userService.infrastructure.repository;

import com.deeplove.neighborhelp.userService.domain.IRepository.IVerifyRepository;
import com.deeplove.neighborhelp.userService.domain.vao.PhoneCode;
import com.deeplove.neighborhelp.userService.interfaces.dto.FacialVerifyDto;
import com.deeplove.neighborhelp.userService.interfaces.dto.VerifyResultDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class VerifyRepository implements IVerifyRepository {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public String getPhoneCode(String phone) {
        if (redisTemplate.hasKey(phone) && redisTemplate.getExpire(phone) > 0) {
            return redisTemplate.opsForValue().get(phone);
        }
        return new PhoneCode().getCode();
    }

    @Override
    public boolean sendPhoneCode(String phone, String code) {
        if (redisTemplate.getExpire(phone) > 0) {
            return false;
        }
        redisTemplate.opsForValue().set(phone, code, 60);
        return /* 发送验证码 */ true;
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
