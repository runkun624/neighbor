package com.deeplove.neighborhelp.paymentService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.paymentService.config.WxPayConfig;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.interfaces.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.mapper.PaymentRecordMapper;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayTypeEnum;
import com.deeplove.neighborhelp.paymentService.service.PaymentRecordService;
import com.deeplove.neighborhelp.paymentService.service.WeChatAuthService;
import com.ruoyi.common.core.domain.R;
import com.wechat.pay.java.core.exception.ServiceException;
import com.wechat.pay.java.core.notification.RequestParam;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import com.wechat.pay.java.service.payments.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.wechat.pay.java.core.cipher.Signer;
import org.springframework.transaction.support.TransactionTemplate;


import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {

    private Logger logger = LoggerFactory.getLogger(PaymentRecordServiceImpl.class);

    @Autowired
    private PaymentRecordMapper paymentRecordMapper;

    @Autowired
    private final WxPayConfig wxPayConfig;

    @Autowired
    private WeChatAuthService weChatAuthService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Transactional
    @Override
    public R<Map<String, String>> jsapiPay(WeChatPayDTO payDTO) throws IOException {
        if (payDTO.getWxCode() == null || "".equals(payDTO.getWxCode())) {
            logger.error("@@@@@@@@@@ wxCode 不能为空");
            return R.fail("wxCode 不能为空");
        }
        // 1. 创建支付订单记录
        logger.info("@@@@@@@@@@ 创建订单支付记录:{}", payDTO);
        PaymentRecord record = new PaymentRecord();
        record.setWalletId(payDTO.getWalletId());
        record.setOutTradeNo(payDTO.getOutTradeNo());
        record.setPayTypeEnum(PayTypeEnum.WECHAT_PAY);
        record.setAddMoneyStatusEnum(AddMoneyStatusEnum.PENDING);
        record.setPayStatusEnum(PayStatusEnum.NOTPAY);
        try {
            if (createPaymentRecord(record)) {
                logger.error("@@@@@@@@@@ 创建支付记录成功：", record);
            }
        } catch (IllegalArgumentException e) {
            logger.error("@@@@@@@@@@ 创建支付记录失败,{}", e.getMessage());
            return R.fail(e.getMessage());
        }

        Amount amount = new Amount();
        amount.setTotal((int) payDTO.getAmount());
        amount.setCurrency("CNY");

        Payer payer = new Payer();
        String openid = "";
        try {
            openid = weChatAuthService.getOpenid(payDTO.getWxCode()).getOpenid();
        } catch (ServiceException e) {
            logger.error("@@@@@@@@@@ 获取微信openid失败,{}", e.getMessage());
            return R.fail("获取openid失败");
        }
        payer.setOpenid(openid);
//        payer.setOpenid("oizSm7VJeXzMcljuYZ_ePBa0PzKI");

        PrepayRequest request = new PrepayRequest();
        request.setAmount(amount);
        request.setAppid(wxPayConfig.weChatPayAppId());
        request.setMchid(wxPayConfig.getMchId());
        request.setDescription(payDTO.getDescription());
        request.setNotifyUrl(wxPayConfig.getNotifyUrl());
        request.setOutTradeNo(payDTO.getOutTradeNo());
        request.setPayer(payer);

        logger.info("@@@@@@@@@@ request:{}", request);
        JsapiService service = wxPayConfig.jsapiService(wxPayConfig.rsaAutoCertificateConfig());
        PrepayResponse response = service.prepay(request);
        logger.info("@@@@@@@@@@ response:{}", response);
        updatePrepareId(payDTO.getOutTradeNo(), response.getPrepayId());
        return R.ok(generatePayParamas(response.getPrepayId()));
    }

    private void updatePrepareId(String outTradeNo, String prepayId) {
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setPrepayId(prepayId);

        LambdaUpdateWrapper<PaymentRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(PaymentRecord::getOutTradeNo, outTradeNo);
        boolean updateStatus = paymentRecordMapper.update(paymentRecord, updateWrapper) > 0;
        if (updateStatus) {
            logger.info("@@@@@@@@@@@ 订单：{} 更新prepareId：{} 成功", outTradeNo, prepayId);
        }
        logger.info("@@@@@@@@@@@ 订单：{} 更新prepareId：{} 失败", outTradeNo, prepayId);
    }


    private Map<String, String> generatePayParamas(String prepayId) throws IOException {
        String timeStamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonceStr = UUID.randomUUID().toString().replace("-", "");

        // 构造签名字符串
        String message = wxPayConfig.weChatPayAppId() + "\n" +
                timeStamp + "\n" +
                nonceStr + "\n" +
                "prepay_id=" + prepayId + "\n";

        // 生成签名
        Signer signer = wxPayConfig.wechatPaySigner(wxPayConfig.rsaAutoCertificateConfig());
        String paySign = signer.sign(message).getSign();

        // 返回前端参数
        Map<String, String> params = new HashMap<>();
        params.put("appId", wxPayConfig.weChatPayAppId());
        params.put("timeStamp", timeStamp);
        params.put("nonceStr", nonceStr);
        params.put("package", "prepay_id=" + prepayId);
        params.put("signType", "RSA");
        params.put("paySign", paySign);
        logger.info("@@@@@@@@@@ paySign:{}", paySign);
        return params;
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
    public String handlePaymentNotify(String requestBody, Map<String, String> headers) throws IOException {
//        requestBody:{"id":"619bc8ab-8914-5bda-8c85-1b11cb495ba5","create_time":"2025-04-22T21:39:26+08:00","resource_type":"encrypt-resource","event_type":"TRANSACTION.SUCCESS","summary":"支付成功","resource":{"original_type":"transaction","algorithm":"AEAD_AES_256_GCM","ciphertext":"BK4VyDF4XCyIWOl41QtFIMjMmkRQJtJbm4PtcHmmdeWnMLwYn6SVZQZSlSL0OBQSsu4PzCmJCA6sbGTinCmriXEnX0P+29umYj1vIjSRf0jGwWHVUJSgttZ8lqoOGNUqxBojRAeku/gtbaYu0tFWKp3TXVbaEC4H8/q1PFo0MjhJgC4tkvhefZtY/k6gbVMjAWYH8Tzm7tkW7N9jKUWPLlZTnCG+IQpU48YeotbydJP/XQK3KEvKtmqh+Tboaw1GSPyx0tlvikAYkzPHRXT6ONW8kGo3cxQC5T02b29bUiMNvIRbykFZjnsgDlcLhyNX+hp9mmLiAIHfbXI0tQp2GGkrWHeHWisgjOexa0P+sUah0ysCZwm6x0FuOMyT0xIliuyYmJZWlwhsYr6WOYDlm/0wZJ/x1LEm9uYXUBRe7UOhD7dCAnSep1BS5AgtiGX8tAJVspwFk2slgQDwfr7hKsK262C9XnJ1CQBcIxWCzrPQtg2Fshgty6ZWZc8efYlzJAM7P4BOVSIW2UJTurEfBtRd5Lo2l+6Sk/yswmcBnxzmjec6Rwx8SRyX46Mz","associated_data":"transaction","nonce":"E1UHGWSP3xCX"}}
//        headers:{Wechatpay-Nonce=0vS8VoOjdeOoezYfUWZmP3pRuusY1SYM, Wechatpay-Timestamp=1745329166, Wechatpay-Signature=1ZlYO4LVaweay1+o0b/QFP+o3Nv9riXGHpZUnhuhUtCU654rWr9ybCCwjfhKDFu+OJCqsncgcajfbBqL60v9/dZISfKk0r2i9fMUcjSd6AJnFQUeouA+GSHpobBzWZhyPy4obvoa1ILGfo/k7LrXBJFYMRPdkSnhLUW24lNwd6JbWYGUek9qP9lKlVNWhOgDV/e/9fADeKSiJwCI0ZPZcvcrPhycdNsHn3piGr1nOEOdom5Ct6IdKyf3GzX2j2f/zNDvHLH2xFfWSCX7V6Paeu0hqpv/ZLXEGPN6q67gI8hJl56Zbffh2S3k1PMhBBFATkk26TSKfNKXT7vT/UusyQ==, Wechatpay-Serial=4B4246EBBBA94BB97C9D7B56FC7F5C43BFCFBAE1}

        logger.info("@@@@@@@@@@ : requestBody:{}", requestBody);
        logger.info("@@@@@@@@@@ : headers:{}", headers);
        // 构建RequestParam
        RequestParam requestParam = new RequestParam.Builder()
                .serialNumber(headers.get("Wechatpay-Serial"))
                .nonce(headers.get("Wechatpay-Nonce"))
                .signature(headers.get("Wechatpay-Signature"))
                .timestamp(headers.get("Wechatpay-Timestamp"))
                .body(requestBody)
                .build();

        try {
            // 验签并解密报文
            Transaction transaction = wxPayConfig.notificationParser(wxPayConfig.rsaAutoCertificateConfig()).parse(requestParam, Transaction.class);
            logger.info("@@@@@@@@@@ : 订单信息如下 transaction:{}", transaction);
            // 处理业务逻辑，例如更新订单状态
            String orderNo = transaction.getOutTradeNo();
            String tradeState = transaction.getTradeState().name();

            if (PayStatusEnum.SUCCESS.getCode().equals(tradeState)) {
                // 支付成功，更新订单状态
                transactionTemplate.execute(status -> {
                    try {
                        PaymentRecord paymentRecord = new PaymentRecord();
                        paymentRecord.setPayStatusEnum(PayStatusEnum.SUCCESS);

                        LambdaUpdateWrapper<PaymentRecord> updateWrapper = new LambdaUpdateWrapper<>();
                        updateWrapper.eq(PaymentRecord::getOutTradeNo, orderNo);
                        boolean updateStatus = paymentRecordMapper.update(paymentRecord, updateWrapper) > 0;

                        //TODO 给对应的钱包加钱

                        if (updateStatus) {
                            logger.info("@@@@@@@@@@@ 订单：{}支付且订单支付状态更新成功", orderNo);
                        }
                        return updateStatus;
                    } catch (Exception e) {
                        status.setRollbackOnly();
                        logger.error("@@@@@@@@@@@ 订单：{}支付且订单支付状态更新失败sql执行失败", orderNo);
                        return false;
                    }
                });
            } else {
                logger.error("@@@@@@@@@@ 订单：{}尚未完成支付", orderNo);
            }

            // 返回成功响应
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
        } catch (Exception e) {
            e.printStackTrace();
            return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[处理失败]]></return_msg></xml>";
        }
    }

    @Override
    public R<PayStatusEnum> queryOrder(String orderId) throws IOException {
        QueryOrderByOutTradeNoRequest request = new QueryOrderByOutTradeNoRequest();
        request.setOutTradeNo(orderId);
        request.setMchid(wxPayConfig.getMchId());
        JsapiService service = new JsapiService.Builder().config(wxPayConfig.rsaAutoCertificateConfig()).build();
        Transaction transaction;
        try {
            transaction = service.queryOrderByOutTradeNo(request);
            Transaction.TradeStateEnum tradeStateEnum = transaction.getTradeState();
            PayStatusEnum payStatusEnum = PayStatusEnum.getstatus(tradeStateEnum);
            return R.ok(payStatusEnum);
        } catch (ServiceException e) {
            if ("ORDER_NOT_EXIST".equals(e.getErrorCode())) {
                return R.fail(e.getErrorMessage());
            }
        }
        return R.fail("获取信息失败");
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