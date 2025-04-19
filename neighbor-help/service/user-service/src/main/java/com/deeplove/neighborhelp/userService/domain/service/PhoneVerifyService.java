package com.deeplove.neighborhelp.userService.domain.service;

import com.deeplove.neighborhelp.userService.domain.IRepository.IVerifyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PhoneVerifyService {
    @Autowired
    private IVerifyRepository verifyRepository;

    /**
     * 发送验证码
     * @param phone
     * @param codeType
     * @return
     */
    public boolean sendPhoneCode(String phone,String codeType) {
        String code = verifyRepository.getPhoneCode(phone);
        if (code==null||code.isEmpty()) {
            return verifyRepository.sendPhoneCode(phone,codeType);
        }
        return true;
    }

    /**
     * 校验验证码
     * @param phone
     * @param code
     * @return
     */
    public boolean checkPhoneCode(String phone, String code) {
        String codeFromRedis = verifyRepository.getPhoneCode(phone);
        return codeFromRedis != null && codeFromRedis.equals(code);
    }
}
