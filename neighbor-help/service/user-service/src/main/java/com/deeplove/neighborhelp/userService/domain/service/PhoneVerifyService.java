package com.deeplove.neighborhelp.userService.domain.service;

import com.deeplove.neighborhelp.userService.domain.IRepository.IVerifyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PhoneVerifyService {
    @Autowired
    private IVerifyRepository verifyRepository;

    public boolean sendPhoneCode(String phone,String templateId) {
        String code = verifyRepository.getPhoneCode(phone);
        if (code==null||code.isEmpty()) {
            return verifyRepository.sendPhoneCode(phone,templateId);
        }
        return true;
    }

    public boolean checkPhoneCode(String phone, String code) {
        String codeFromRedis = verifyRepository.getPhoneCode(phone);
        return codeFromRedis != null && codeFromRedis.equals(code);
    }
}
