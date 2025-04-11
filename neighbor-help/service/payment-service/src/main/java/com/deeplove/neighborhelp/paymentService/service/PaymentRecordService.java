package com.deeplove.neighborhelp.paymentService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.OrderRequest;

//支付记录接口
public interface PaymentRecordService extends IService<PaymentRecord> {
    boolean createPaymentRecord(PaymentRecord paymentRecord);
    PaymentRecord getByOutTradeNo(String outTradeNo);
    PaymentRecord getByPayId(String payId);
    boolean existsByOutTradeNo(String outTradeNo);
    boolean existsByPayId(String payId);
}
