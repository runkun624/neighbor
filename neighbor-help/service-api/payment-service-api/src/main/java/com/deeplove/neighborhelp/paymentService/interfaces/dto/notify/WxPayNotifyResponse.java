package com.deeplove.neighborhelp.paymentService.interfaces.dto.notify;

import lombok.Data;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

@Data
@XmlRootElement(name = "xml")
@XmlAccessorType(XmlAccessType.FIELD)
public class WxPayNotifyResponse {
    private String return_code;
    private String return_msg;

    public static WxPayNotifyResponse success() {
        WxPayNotifyResponse response = new WxPayNotifyResponse();
        response.setReturn_code("SUCCESS");
        response.setReturn_msg("OK");
        return response;
    }

    public static WxPayNotifyResponse fail(String msg) {
        WxPayNotifyResponse response = new WxPayNotifyResponse();
        response.setReturn_code("FAIL");
        response.setReturn_msg(msg);
        return response;
    }
}
