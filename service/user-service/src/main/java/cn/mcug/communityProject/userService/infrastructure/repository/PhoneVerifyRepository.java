package cn.mcug.communityProject.userService.infrastructure.repository;

import cn.mcug.communityProject.userService.domain.vao.PhoneCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PhoneVerifyRepository {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public String getPhoneCode(String phone) {
        if (redisTemplate.hasKey(phone) && redisTemplate.getExpire(phone) > 0) {
            return redisTemplate.opsForValue().get(phone);
        }
        return new PhoneCode().getCode();
    }

    public boolean sendPhoneCode(String phone, String code) {
        if (redisTemplate.getExpire(phone) > 0) {
            return false;
        }
        redisTemplate.opsForValue().set(phone, code, 60);
        return /* 发送验证码 */ true;
    }
}
