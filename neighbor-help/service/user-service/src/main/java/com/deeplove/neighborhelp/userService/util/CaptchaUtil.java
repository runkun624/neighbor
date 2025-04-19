package com.deeplove.neighborhelp.userService.util;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class CaptchaUtil {

    private static final int CODE_LENGTH = 6;
    private static final SecureRandom random = new SecureRandom();

    /**
     * 生成一个6位的随机验证码
     * @return
     */
    public String[] generateCaptcha() {
        StringBuilder captcha = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            int digit = random.nextInt(10); // 生成0-9之间的随机数
            captcha.append(digit);
        }
        return new String[]{captcha.toString()};
    }
}

