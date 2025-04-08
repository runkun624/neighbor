package com.deeplove.neighborhelp.paymentService.controller;

import com.deeplove.neighborhelp.paymentService.dto.entity.*;
import com.deeplove.neighborhelp.paymentService.service.WechatPayService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final WechatPayService wechatPayService;

    @PostMapping("/jsapi")
    public Map<String, String> jsapiPay(@RequestBody WechatPayUnifiedOrderRequest request) throws Exception {
        return wechatPayService.jsapiPay(request);
    }

    @PostMapping("/notify")
    public String payNotify(@RequestBody String notifyData) throws Exception {
        WechatPayCallbackResult result = wechatPayService.handleCallback(notifyData);

        // 返回成功响应
        Map<String, String> response = new HashMap<>();
        response.put("code", "SUCCESS");
        response.put("message", "成功");

        return new ObjectMapper().writeValueAsString(response);
    }

    @GetMapping("/query")
    public WechatPayOrderQueryResult queryOrder(@RequestParam String outTradeNo) throws Exception {
        return wechatPayService.queryOrder(outTradeNo);
    }

    @PostMapping("/close")
    public void closeOrder(@RequestParam String outTradeNo) throws Exception {
        wechatPayService.closeOrder(outTradeNo);
    }

    @PostMapping("/refund")
    public WechatPayRefundResult refund(@RequestBody WechatPayRefundRequest request) throws Exception {
        return wechatPayService.refund(request);
    }
}