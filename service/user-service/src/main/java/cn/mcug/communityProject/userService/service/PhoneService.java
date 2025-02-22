package cn.mcug.communityProject.userService.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class PhoneService {
    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    public String sendPhoneCode(String phone) {
        String redisCode = (String) redisTemplate.opsForValue().get(phone);
        Long expire = redisTemplate.getExpire(phone);
        if (redisCode != null && expire != null && expire > 0) {
            return null;
        }
        // 可能有误
        String code = new Random().ints(4).toString();
        // todo: 发送验证码


        return code;
    }

    public boolean checkPhoneCode(String phone, String code) {
        String redisCode = (String) redisTemplate.opsForValue().get(phone);
        Long expire = redisTemplate.getExpire(phone);
        return redisCode != null &&
                expire != null &&
                expire > 0 &&
                redisCode.equals(code);
    }
}
