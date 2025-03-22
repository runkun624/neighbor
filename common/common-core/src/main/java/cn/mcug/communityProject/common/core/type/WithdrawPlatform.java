package cn.mcug.communityProject.common.core.type;

import lombok.Getter;

@Getter
public enum WithdrawPlatform {
    WX_PAY("wxPay"),
    ;
    private final String platformKey;

    WithdrawPlatform(String platformKey) {
        this.platformKey = platformKey;
    }

}
