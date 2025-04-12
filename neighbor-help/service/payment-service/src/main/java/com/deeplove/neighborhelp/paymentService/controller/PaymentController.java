package com.deeplove.neighborhelp.paymentService.controller;

import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.deeplove.neighborhelp.paymentService.interfaces.IController.IPaymentController;
import com.deeplove.neighborhelp.paymentService.service.PaymentRecordService;
import com.ruoyi.common.core.domain.R;
import jakarta.servlet.http.HttpServletRequest;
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
@RequestMapping("/api/payment")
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
    @PostMapping("/jsapi")
    @Override
    public Map<String, String> jsapiPay(@RequestBody WeChatPayDTO payDTO) throws IOException {
        return paymentRecordService.jsapiPay(payDTO);
    }

    /**
     * 支付回调
     *
     * @param requestBody
     * @param request
     * @return
     */
    @PostMapping("/notify")
    @Override
    public String payNotify(@RequestBody String requestBody, HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Wechatpay-Serial", request.getHeader("Wechatpay-Serial"));
        headers.put("Wechatpay-Nonce", request.getHeader("Wechatpay-Nonce"));
        headers.put("Wechatpay-Signature", request.getHeader("Wechatpay-Signature"));
        headers.put("Wechatpay-Timestamp", request.getHeader("Wechatpay-Timestamp"));
        return paymentRecordService.handlePaymentNotify(requestBody, headers);
    }


    /**
     * 回调测试
     *
     * @param requestBody
     * @return
     */
    @PostMapping("/notify1")
    public String payNotify1(@RequestBody String requestBody) {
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
    public R<Object> queryOrder(String orderId) throws Exception {
        return paymentRecordService.queryOrder(orderId);
    }
}