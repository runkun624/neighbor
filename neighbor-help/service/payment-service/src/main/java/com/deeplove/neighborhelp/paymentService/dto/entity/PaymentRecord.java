package com.deeplove.neighborhelp.paymentService.dto.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayTypeEnum;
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
    private PayStatusEnum payStatusEnum;    // 支付状态：SUCCESS,REFUND,NOTPAY,CLOSED

    @Column(name = "add_money_status")
    private AddMoneyStatusEnum addMoneyStatusEnum; // 加钱状态：pending,processing,completed,failed

    @TableField(value = "create_time")
    private LocalDateTime createTime; // 创建时间

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime; // 更新时间

    @Column(name = "pay_type ")
    private PayTypeEnum payTypeEnum;        // 支付方式：WECHAT_PAY,ALIPAY,BALANCE,OTHER

    public PaymentRecord(Long walletId, String outTradeNo, String prepayId, PayStatusEnum payStatusEnum, AddMoneyStatusEnum addMoneyStatusEnum, PayTypeEnum payTypeEnum) {
        this.walletId = walletId;
        this.outTradeNo = outTradeNo;
        this.prepayId = prepayId;
        this.payStatusEnum = payStatusEnum;
        this.addMoneyStatusEnum = addMoneyStatusEnum;
        this.payTypeEnum = payTypeEnum;
    }
}
