package com.deeplove.neighborhelp.paymentService.service;

import com.deeplove.neighborhelp.paymentService.dto.entity.*;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatus;

import java.util.List;
import java.util.Map;

//支付记录接口
public interface WechatPayService {
    /**
     * JSAPI下单
     */
    Map<String, String> jsapiPay(WechatPayUnifiedOrderRequest request) throws Exception;

    /**
     * 处理支付回调
     */
    WechatPayCallbackResult handleCallback(String notifyData) throws Exception;

    /**
     * 查询订单
     */
    WechatPayOrderQueryResult queryOrder(String outTradeNo) throws Exception;

    /**
     * 关闭订单
     */
    void closeOrder(String outTradeNo) throws Exception;

    /**
     * 申请退款
     */
    WechatPayRefundResult refund(WechatPayRefundRequest request) throws Exception;
}
