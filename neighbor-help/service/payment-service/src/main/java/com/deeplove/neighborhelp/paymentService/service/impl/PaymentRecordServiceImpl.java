package com.deeplove.neighborhelp.paymentService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.mapper.PaymentRecordMapper;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.service.PaymentRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentRecordServiceImpl extends ServiceImpl<PaymentRecordMapper, PaymentRecord> implements PaymentRecordService {

    private final PaymentRecordMapper paymentRecordMapper;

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
}