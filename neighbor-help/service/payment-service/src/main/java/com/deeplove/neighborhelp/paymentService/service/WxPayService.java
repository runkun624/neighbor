package com.deeplove.neighborhelp.paymentService.service;

import com.deeplove.neighborhelp.paymentService.interfaces.dto.notify.WxPayNotifyResponse;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.PrepareBean;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.response.WxPayJsapiResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

public interface WxPayService {

    /**
     * JSAPI统一下单
     */
    WxPayJsapiResponse createJsapiOrder(PrepareBean prepareBean) throws Exception;

    /**
     * 处理支付结果通知
     */
    WxPayNotifyResponse processNotify(HttpServletRequest request) throws Exception;

    /**
     * 查询订单
     */
    Map<String, String> queryOrder(String outTradeNo) throws Exception;
}
