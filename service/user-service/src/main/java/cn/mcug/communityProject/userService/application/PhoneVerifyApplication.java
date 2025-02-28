package cn.mcug.communityProject.userService.application;

import cn.mcug.communityProject.userService.domain.IRepository.IVerifyRepository;
import cn.mcug.communityProject.userService.infrastructure.repository.VerifyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PhoneVerifyApplication {
    @Autowired
    private IVerifyRepository verifyRepository;

    public String sendPhoneCode(String phone) {
        String code = verifyRepository.getPhoneCode(phone);
        if (verifyRepository.sendPhoneCode(phone, code)) {
            return code;
        }
        return null;
    }

    public boolean checkPhoneCode(String phone, String code) {
        String codeFromRedis = verifyRepository.getPhoneCode(phone);
        return codeFromRedis != null && codeFromRedis.equals(code);
    }
}
