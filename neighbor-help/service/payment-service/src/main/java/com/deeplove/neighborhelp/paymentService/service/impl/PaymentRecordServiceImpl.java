package com.deeplove.neighborhelp.paymentService.service.impl;

import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.mapper.PaymentRecordMapper;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatus;
import com.deeplove.neighborhelp.paymentService.service.IPaymentRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentRecordServiceImpl implements IPaymentRecordService {

    @Autowired
    private PaymentRecordMapper  paymentRecordMapper;

    @Transactional
    @Override
    public boolean createPaymentRecord(PaymentRecord record) {
        record.setPayStatus(PayStatus.NOTPAY);
        return paymentRecordMapper.insert(record) > 0;
    }

    @Override
    public PaymentRecord getByOutTradeNo(String outTradeNo) {
        return paymentRecordMapper.selectByOutTradeNo(outTradeNo);
    }

    @Override
    public boolean updatePayStatus(String outTradeNo, PayStatus payStatus) {
//        return paymentRecordMapper.update
        return false;
    }

    @Override
    public boolean updateAddMoneyStatus(Long id, AddMoneyStatus addMoneyStatus) {
        return false;
    }

    @Override
    public List<PaymentRecord> queryByWalletId(Long walletId) {
        return List.of();
    }

    @Override
    public List<PaymentRecord> queryByPayStatus(PayStatus payStatus) {
        return List.of();
    }
}
