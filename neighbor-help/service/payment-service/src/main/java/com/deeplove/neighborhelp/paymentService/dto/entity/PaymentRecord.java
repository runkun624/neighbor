package com.deeplove.neighborhelp.paymentService.dto.entity;

import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatus;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayType;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Table;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Data
@Table(name = "division_rule")
public class PaymentRecord {
    @Id
    @GeneratedValue(generator = "snowflake-id")
    private Long id;                // 主键ID

    @GeneratedValue(generator = "snowflake-id")
    @Column(name = "pay_id")
    private String payId;           // 微信支付订单号

    @Column(name = "wallet_id")
    private Long walletId;          // 收款钱包ID

    @Column(name = "out_trade_no")
    private String outTradeNo;      // 商户订单号（唯一）

    @Column(name = "prepay_id")
    private String prepayId;        // 预支付交易会话标识

    // 使用枚举类型定义状态
    @Column(name = "pay_status")
    private PayStatus payStatus;    // 支付状态：SUCCESS,REFUND,NOTPAY,CLOSED

    @Column(name = "add_money_status")
    private AddMoneyStatus addMoneyStatus; // 加钱状态：pending,processing,completed,failed

    @Column(name = "create_time")
    private LocalDateTime createTime; // 创建时间

    @Column(name = "update_time")
    private LocalDateTime updateTime; // 更新时间

    @Column(name = "pay_type ")
    private PayType payType;        // 支付方式：WECHAT_PAY,ALIPAY,BALANCE,OTHER

    public PaymentRecord( Long walletId, String outTradeNo, String prepayId, PayStatus payStatus, AddMoneyStatus addMoneyStatus, PayType payType) {
        this.walletId = walletId;
        this.outTradeNo = outTradeNo;
        this.prepayId = prepayId;
        this.payStatus = payStatus;
        this.addMoneyStatus = addMoneyStatus;
        this.payType = payType;
    }
}
