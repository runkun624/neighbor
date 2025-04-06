package com.deeplove.neighborhelp.paymentService.service.impl;

import com.deeplove.neighborhelp.paymentService.config.WxPayProperties;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.notify.WxPayNotifyResponse;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.PrepareBean;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.response.WxPayJsapiResponse;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayType;
import com.deeplove.neighborhelp.paymentService.service.IPaymentRecordService;
import com.deeplove.neighborhelp.paymentService.service.WxPayService;
import com.deeplove.neighborhelp.paymentService.util.WxPayUtil;
import com.github.wxpay.sdk.WXPay;
import com.github.wxpay.sdk.WXPayUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WxPayServiceImpl implements WxPayService {

    private static final Logger log = LoggerFactory.getLogger(WxPayServiceImpl.class);
    @Autowired
    private WXPay wxPay;

    @Autowired
    private WxPayProperties wxPayProperties;

    @Autowired
    private IPaymentRecordService paymentRecordService;

    @Override
    public WxPayJsapiResponse createJsapiOrder(PrepareBean prepareBean) throws Exception {

        //TODO 根据订单号查询当前订单的价格
//        prepareBean.getOrderId()
        //TODO 根据上送的用户id获取钱包id
//        prepareBean.getOrderId()

        int price = 1;
        //商品描述
        String body = "充值订单";
        int wallet_id = 1235123;
        //生成订单号
        String ourTradeNo = WxPayUtil.generateNonceStr();

        PaymentRecord paymentRecord = new PaymentRecord("123", (long) wallet_id, ourTradeNo, "", PayStatus.NOTPAY, AddMoneyStatus.pending, PayType.WECHAT_PAY);
        paymentRecord.setPayStatus(PayStatus.NOTPAY);
        paymentRecord.setWalletId((long) wallet_id);
        if (!paymentRecordService.createPaymentRecord(paymentRecord)) {
            log.error("新增订单失败，请稍后重试");
        }
        Map<String, String> reqData = new HashMap<>();
        reqData.put("body", body);
        reqData.put("out_trade_no", ourTradeNo);
        reqData.put("total_fee", String.valueOf(price));
        reqData.put("spbill_create_ip", "192.168.1.1");
        reqData.put("trade_type", wxPayProperties.getTradeType());
//        reqData.put("openid", request.getOpenid());
        reqData.put("notify_url", wxPayProperties.getNotifyUrl());

        reqData.put("time_start", String.valueOf(prepareBean.getTime_start()));
        reqData.put("time_expire", String.valueOf(prepareBean.getTime_expire()));

        // 调用统一下单接口
        Map<String, String> response = wxPay.unifiedOrder(reqData);

        // 校验返回结果
        if (!"SUCCESS".equals(response.get("return_code"))) {
            throw new RuntimeException("微信支付统一下单失败: " + response.get("return_msg"));
        }
        if (!"SUCCESS".equals(response.get("result_code"))) {
            throw new RuntimeException("微信支付统一下单业务失败: " + response.get("err_code_des"));
        }

        // 生成JSAPI调起支付参数
        return generateJsapiPayParams(response.get("prepay_id"));
    }

    @Override
    public WxPayNotifyResponse processNotify(HttpServletRequest request) throws Exception {
        // 将请求参数转换为Map
        Map<String, String> notifyMap = WxPayUtil.parseNotify(request);

        // 验证签名
        if (!wxPay.isPayResultNotifySignatureValid(notifyMap)) {
            log.error("微信支付回调签名验证失败");
            return WxPayNotifyResponse.fail("签名验证失败");
        }

        // 处理业务逻辑
        if ("SUCCESS".equals(notifyMap.get("result_code"))) {
            String outTradeNo = notifyMap.get("out_trade_no");
            String transactionId = notifyMap.get("transaction_id");
            int totalFee = Integer.parseInt(notifyMap.get("total_fee"));

            // TODO: 处理支付成功逻辑，如更新订单状态等
            log.info("微信支付成功，订单号：{}，微信订单号：{}，金额：{}分",
                    outTradeNo, transactionId, totalFee);
        } else {
            log.error("微信支付失败，错误码：{}，错误描述：{}",
                    notifyMap.get("err_code"), notifyMap.get("err_code_des"));
        }

        return WxPayNotifyResponse.success();
    }

    @Override
    public Map<String, String> queryOrder(String outTradeNo) throws Exception {
        Map<String, String> reqData = new HashMap<>();
        reqData.put("out_trade_no", outTradeNo);
        return wxPay.orderQuery(reqData);
    }

    /**
     * 生成JSAPI调起支付参数
     */
    private WxPayJsapiResponse generateJsapiPayParams(String prepayId) throws Exception {
        WxPayJsapiResponse response = new WxPayJsapiResponse();
        response.setAppId(wxPayProperties.getAppId());
        response.setTimeStamp(String.valueOf(System.currentTimeMillis() / 1000));
        response.setNonceStr(WXPayUtil.generateNonceStr());
        response.setPackageValue("prepay_id=" + prepayId);
        response.setSignType(wxPayProperties.getSignType());

        // 生成签名
        Map<String, String> signMap = new HashMap<>();
        signMap.put("appId", response.getAppId());
        signMap.put("timeStamp", response.getTimeStamp());
        signMap.put("nonceStr", response.getNonceStr());
        signMap.put("package", response.getPackageValue());
        signMap.put("signType", response.getSignType());

        String paySign = WXPayUtil.generateSignature(signMap, wxPayProperties.getMchKey());
        response.setPaySign(paySign);

        return response;
    }
}
