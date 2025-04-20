package com.deeplove.neighborhelp.paymentService.controller;

import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.deeplove.neighborhelp.paymentService.interfaces.IController.IPaymentController;
import com.deeplove.neighborhelp.paymentService.interfaces.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.service.PaymentRecordService;
import com.ruoyi.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付模块
 */
@RestController
@RequiredArgsConstructor
public class PaymentController implements IPaymentController {

    @Autowired
    private PaymentRecordService paymentRecordService;

    /**
     * 调用支付，获取prepareid
     *
     * @param payDTO
     * @return
     * @throws IOException
     */
    @Override
    public R<Map<String, String>> jsapiPay(@RequestBody WeChatPayDTO payDTO) throws IOException {
        return R.ok(paymentRecordService.jsapiPay(payDTO), "获取支付参数成功");
    }

    /**
     * 支付回调
     *
     * @param signature
     * @param timestamp
     * @param nonce
     * @param serial
     * @param body
     * @return
     */
    @PostMapping("/payment/notify")
    @Override
    public String payNotify(@RequestHeader("Wechatpay-Signature") String signature,
                            @RequestHeader("Wechatpay-Timestamp") String timestamp,
                            @RequestHeader("Wechatpay-Nonce") String nonce,
                            @RequestHeader("Wechatpay-Serial") String serial,
                            @RequestBody String body) throws IOException {
        Map<String, String> headers = new HashMap<>();
        headers.put("Wechatpay-Serial", serial);
        headers.put("Wechatpay-Nonce", nonce);
        headers.put("Wechatpay-Signature", signature);
        headers.put("Wechatpay-Timestamp", timestamp);
        return paymentRecordService.handlePaymentNotify(body, headers);
    }


    /**
     * 回调测试
     *
     * @param requestBody
     * @return
     */
    @PostMapping("/payment/notify1")
    public String payNotify1(@RequestBody String requestBody) throws IOException {
        return paymentRecordService.handlePaymentNotify(requestBody, null);
    }

    /**
     * 查询订单支付状态
     *
     * @param orderId
     * @return
     * @throws Exception
     */
    @Override
    public R<PayStatusEnum> queryOrder(String orderId) throws Exception {
        return paymentRecordService.queryOrder(orderId);
    }
}