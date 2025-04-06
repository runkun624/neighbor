package com.deeplove.neighborhelp.paymentService.service;

import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatus;

import java.util.List;

//支付记录接口
public interface IPaymentRecordService {
    //发起支付就需要添加记录
    boolean createPaymentRecord(PaymentRecord record);

    /**
     * 根据订单编号查询支付支付状态
     *
     * @param outTradeNo
     * @return
     */
    PaymentRecord getByOutTradeNo(String outTradeNo);

    /**
     * 更新支付状态，比如支付成功之后，进行加钱操作和
     *
     * @param outTradeNo
     * @param payStatus
     * @return
     */
    boolean updatePayStatus(String outTradeNo, PayStatus payStatus);

    /**
     * 更新加钱状态
     *
     * @param id
     * @param addMoneyStatus
     * @return
     */
    boolean updateAddMoneyStatus(Long id, AddMoneyStatus addMoneyStatus);

    /**
     * 查询某个钱包下面的支付状态
     *
     * @param walletId
     * @return
     */
    List<PaymentRecord> queryByWalletId(Long walletId);

    /**
     * 根据支付状态查看所有的支付记录
     *
     * @param payStatus
     * @return
     */
    List<PaymentRecord> queryByPayStatus(PayStatus payStatus);
}
