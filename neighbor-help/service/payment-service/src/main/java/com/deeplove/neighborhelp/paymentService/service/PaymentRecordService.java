package com.deeplove.neighborhelp.paymentService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.interfaces.paymentEnum.PayStatusEnum;
import com.ruoyi.common.core.domain.R;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Map;

//支付记录接口
public interface PaymentRecordService extends IService<PaymentRecord> {
    @Transactional
    R<Map<String, String>> jsapiPay(WeChatPayDTO payDTO) throws IOException;

    boolean createPaymentRecord(PaymentRecord paymentRecord);

    PaymentRecord getByOutTradeNo(String outTradeNo);

    PaymentRecord getByPayId(String payId);

    boolean existsByOutTradeNo(String outTradeNo);

    boolean existsByPayId(String payId);

    String handlePaymentNotify(String requestBody, Map<String, String> headers) throws IOException;

    R<PayStatusEnum> queryOrder(String orderId) throws IOException;

    boolean updateRecordStatus(String orderId, PayStatusEnum payStatusEnum);
}
