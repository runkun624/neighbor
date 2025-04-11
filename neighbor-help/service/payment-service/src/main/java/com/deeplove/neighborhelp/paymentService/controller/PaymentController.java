package com.deeplove.neighborhelp.paymentService.controller;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.nacos.shaded.com.google.gson.Gson;
import com.deeplove.neighborhelp.paymentService.config.WxPayConfig;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.interfaces.IController.IPaymentController;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.notify.WxPayNotifyResponse;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.OrderRequest;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.response.JsapiResponse;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayTypeEnum;
import com.deeplove.neighborhelp.paymentService.service.PaymentRecordService;
import com.ruoyi.common.core.domain.R;
import com.wechat.pay.contrib.apache.httpclient.util.PemUtil;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.jsapi.model.Amount;
import com.wechat.pay.java.service.payments.jsapi.model.Payer;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayRequest;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;


@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController implements IPaymentController {

    @Autowired
    private WxPayConfig wxPayConfig;

    @Autowired
    private PaymentRecordService paymentRecordService;

    /**
     * 支付接口回调
     *
     * @param encryptedData
     * @param signature
     * @param nonce
     * @param timestamp
     * @param serial
     * @return
     */
    @PostMapping("/notify1")
    public String payNotify(@RequestBody String encryptedData,
                            @RequestHeader("Wechatpay-Signature") String signature,
                            @RequestHeader("Wechatpay-Nonce") String nonce,
                            @RequestHeader("Wechatpay-Timestamp") String timestamp,
                            @RequestHeader("Wechatpay-Serial") String serial) {

//        // 1. 验证签名
//        if (!verifySignature(serial, signature, timestamp, nonce, encryptedData)) {
//            return "FAIL";
//        }
//
//        // 2. 解密数据（AES-GCM）
//        String decryptedData = WxPaySignature.decryptData(encryptedData, wxPayConfig.getApiV3Key());

        // 3. 处理业务逻辑（更新订单状态）
        // ...

        // 4. 返回成功响应

        JSONObject json = new JSONObject();
        json.put("code", "SUCCESS");
        json.put("message", "成功");
        return json.toString();
    }

    /**
     * 获取prepareid
     *
     * @param orderRequest
     * @return
     * @throws Exception
     */
    @Override
    public R<JsapiResponse> jsapiPay(OrderRequest orderRequest) throws Exception {

        PaymentRecord paymentRecord = new PaymentRecord(123123123123L, orderRequest.getOrderId() + "", "", PayStatusEnum.NOTPAY, AddMoneyStatusEnum.PENDING, PayTypeEnum.WECHAT_PAY);
        boolean addStatus = paymentRecordService.createPaymentRecord(paymentRecord);
        if (!addStatus) {
            return R.fail(201, "充值失败，请稍后重试");
        }
        Config config = new RSAAutoCertificateConfig.Builder()
                .merchantId(wxPayConfig.getMchId())
                .privateKey(PemUtil.loadPrivateKey(wxPayConfig.getPrivateKeyPath()))
                .merchantSerialNumber(wxPayConfig.getCertSerialNo())
                .apiV3Key(wxPayConfig.getApiV3Key())
                .build();
        // 构建service
        JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(config).build();
        // request.setXxx(val)设置所需参数，具体参数可见Request定义
        PrepayRequest request = new PrepayRequest();
        Amount amount = new Amount();
        amount.setTotal(1);
        request.setAmount(amount);
        request.setAppid(wxPayConfig.getAppId());
        request.setMchid(wxPayConfig.getMchId());
        request.setDescription("测试商品标题");
        request.setNotifyUrl("https://notify_url");
        request.setOutTradeNo("out_trade_no_001");
        Payer payer = new Payer();
        payer.setOpenid("oizSm7VJeXzMcljuYZ_ePBa0PzKI");
        request.setPayer(payer);
        // 调用下单方法，得到应答
        PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);
        Gson gson = new Gson();
        JsapiResponse jsapiResponse = gson.fromJson(gson.toJson(response), JsapiResponse.class);
        return R.ok(jsapiResponse);
    }

    @Override
    public R<WxPayNotifyResponse> payNotify(HttpServletRequest request) throws Exception {
        return null;
    }

    @Override
    public R<Object> queryOrder(String orderId) throws Exception {
        return null;
    }
}