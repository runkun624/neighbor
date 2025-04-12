package com.deeplove.neighborhelp.paymentService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.paymentService.config.WxPayConfig;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.mapper.PaymentRecordMapper;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayTypeEnum;
import com.deeplove.neighborhelp.paymentService.service.PaymentRecordService;
import com.deeplove.neighborhelp.paymentService.service.WeChatAuthService;
import com.ruoyi.common.core.domain.R;
import com.wechat.pay.java.core.notification.NotificationConfig;
import com.wechat.pay.java.core.notification.NotificationParser;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;


import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private final WxPayConfig wxPayConfig;

    @Autowired
    private WeChatAuthService weChatAuthService;

    @Transactional
    @Override
    public Map<String, String> jsapiPay(WeChatPayDTO payDTO) throws IOException {
        // 1. 创建支付订单记录

        PaymentRecord record = new PaymentRecord();
        record.setWalletId(payDTO.getWalletId());
        record.setOutTradeNo(payDTO.getOutTradeNo());
        record.setPayTypeEnum(PayTypeEnum.WECHAT_PAY);
        record.setAddMoneyStatusEnum(AddMoneyStatusEnum.PENDING);
        record.setPayStatusEnum(PayStatusEnum.NOTPAY);
        if (createPaymentRecord(record)) {
            System.out.println("ssss");
        }

//        Config config = new RSAAutoCertificateConfig.Builder()
//                .merchantId(wxPayConfig.getMchId())
//                .privateKey(PemUtil.loadPrivateKey(wxPayConfig.getPrivateKeyPath()))
//                .merchantSerialNumber(wxPayConfig.getCertSerialNo())
//                .apiV3Key(wxPayConfig.getApiV3Key())
//                .build();
        JsapiService service = new JsapiService.Builder().config(wxPayConfig.weChatPayConfig()).build();

        // 构建service
//        JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(wxPayConfig.weChatPayConfig()).build();
//        // request.setXxx(val)设置所需参数，具体参数可见Request定义
//        PrepayRequest request = new PrepayRequest();
//        Amount amount = new Amount();
//        amount.setTotal(1);
//        request.setAmount(amount);
//        request.setAppid(wxPayConfig.weChatPayAppId());
//        request.setMchid(wxPayConfig.getMchId());
//        request.setDescription("测试商品标题");
//        request.setNotifyUrl("https://notify_url");
//        request.setOutTradeNo(payDTO.getOut_trade_no());
//
//        Payer payer = new Payer();
//        payer.setOpenid("oizSm7VJeXzMcljuYZ_ePBa0PzKI");
//        request.setPayer(payer);
//        // 调用下单方法，得到应答
//        PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);
//        Gson gson = new Gson();
//        JsapiResponse jsapiResponse = gson.fromJson(gson.toJson(response), JsapiResponse.class);
        Amount amount = new Amount();
        amount.setTotal((int) payDTO.getAmount());
        amount.setCurrency("CNY");

        Payer payer = new Payer();
        String openid = weChatAuthService.getOpenid(payDTO.getWxCode()).getOpenid();
//        payer.setOpenid(openid);
        payer.setOpenid("oizSm7VJeXzMcljuYZ_ePBa0PzKI");

        PrepayRequest request = new PrepayRequest();
        request.setAmount(amount);
        request.setAppid(wxPayConfig.weChatPayAppId());
        request.setMchid(wxPayConfig.getMchId());
        request.setDescription("测试商品标题");
        request.setNotifyUrl(wxPayConfig.getNotifyUrl());
        request.setOutTradeNo(payDTO.getOutTradeNo());
        request.setPayer(payer);

        PrepayResponse response = service.prepay(request);

        // 3. 返回前端需要的支付参数
        Map<String, String> result = new HashMap<>();
        result.put("prepayId", response.getPrepayId());
//        result.put("orderNo", orderNo);
        return result;
    }

    @Override
    @Transactional
    public boolean createPaymentRecord(PaymentRecord paymentRecord) {
        // 检查唯一约束
        if (paymentRecord.getOutTradeNo() != null && existsByOutTradeNo(paymentRecord.getOutTradeNo())) {
            throw new IllegalArgumentException("商户订单号已存在");
        }

        if (paymentRecord.getPayId() != null && existsByPayId(paymentRecord.getPayId())) {
            throw new IllegalArgumentException("支付订单号已存在");
        }

        // 设置默认值
        if (paymentRecord.getPayStatusEnum() == null) {
            paymentRecord.setPayStatusEnum(PayStatusEnum.NOTPAY);
        }
        if (paymentRecord.getAddMoneyStatusEnum() == null) {
            paymentRecord.setAddMoneyStatusEnum(AddMoneyStatusEnum.PENDING);
        }

        int affectedRows = paymentRecordMapper.insert(paymentRecord);

        // 确认插入成功
        if (affectedRows <= 0 || paymentRecord.getId() == null) {
            throw new RuntimeException("支付记录创建失败");
        }

        return true;
    }

    @Override
    public PaymentRecord getByOutTradeNo(String outTradeNo) {
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentRecord::getOutTradeNo, outTradeNo);
        return paymentRecordMapper.selectOne(queryWrapper);
    }

    @Override
    public PaymentRecord getByPayId(String payId) {
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentRecord::getPayId, payId);
        return paymentRecordMapper.selectOne(queryWrapper);
    }

    @Override
    public boolean existsByOutTradeNo(String outTradeNo) {
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentRecord::getOutTradeNo, outTradeNo);
        return !paymentRecordMapper.selectList(queryWrapper).isEmpty();
    }

    @Override
    public boolean existsByPayId(String payId) {
        LambdaQueryWrapper<PaymentRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PaymentRecord::getPayId, payId);
        return !paymentRecordMapper.selectList(queryWrapper).isEmpty();
    }

    @Override
    public String handlePaymentNotify(String requestBody, Map<String, String> headers) {
        boolean updateStatus = updateRecordStatus("1234567890", PayStatusEnum.SUCCESS);
        // 构建RequestParam
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(headers.get("Wechatpay-Serial"))
                .nonce(headers.get("Wechatpay-Nonce"))
                .signature(headers.get("Wechatpay-Signature"))
                .timestamp(headers.get("Wechatpay-Timestamp"))
                .body(requestBody)
                .build();

        // 初始化NotificationParser
        NotificationParser parser = new NotificationParser((NotificationConfig) wxPayConfig);

        try {
            // 验签并解密报文
            com.wechat.pay.java.service.payments.model.Transaction transaction =
                    parser.parse(requestParam, com.wechat.pay.java.service.payments.model.Transaction.class);

            // 处理业务逻辑，例如更新订单状态
            String orderNo = transaction.getOutTradeNo();
            String tradeState = transaction.getTradeState().name();

            if ("SUCCESS".equals(tradeState)) {
                // 支付成功，更新订单状态
                updateRecordStatus(orderNo, PayStatusEnum.SUCCESS);
                System.out.println("订单支付成功: " + orderNo);
            }

            // 返回成功响应
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        } catch (Exception e) {
            e.printStackTrace();
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[处理失败]]></return_msg></xml>";
        }
    }

    @Override
    public R<Object> queryOrder(String orderId) throws IOException {
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setOutTradeNo(orderId);
        request.setMchid(wxPayConfig.getMchId());
        JsapiService service = new JsapiService.Builder().config(wxPayConfig.weChatPayConfig()).build();
        Transaction transaction = service.queryOrderByOutTradeNo(request);
        Transaction.TradeStateEnum payStatusEnum = transaction.getTradeState();
        return R.ok(payStatusEnum.toString());
    }

    @Override
    public boolean updateRecordStatus(String orderId, PayStatusEnum payStatusEnum) {
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setPayStatusEnum(payStatusEnum);

        LambdaUpdateWrapper<PaymentRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PaymentRecord::getOutTradeNo, orderId);
        return paymentRecordMapper.update(paymentRecord, updateWrapper) > 0;
    }
}