package cn.mcug.communityProject.userService.application;

import cn.mcug.communityProject.userService.infrastructure.repository.PhoneVerifyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PhoneVerifyService {
    @Autowired
    private PhoneVerifyRepository phoneVerifyRepository;

    public String sendPhoneCode(String phone) {
        String code = phoneVerifyRepository.getPhoneCode(phone);
        if (phoneVerifyRepository.sendPhoneCode(phone, code)) {
            return code;
        }
        return null;
    }

    public boolean checkPhoneCode(String phone, String code) {
        String codeFromRedis = phoneVerifyRepository.getPhoneCode(phone);
        return codeFromRedis != null && codeFromRedis.equals(code);
    }
}
