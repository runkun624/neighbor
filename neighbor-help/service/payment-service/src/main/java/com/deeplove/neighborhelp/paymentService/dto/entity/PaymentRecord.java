package com.deeplove.neighborhelp.paymentService.dto.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayStatusEnum;
import com.deeplove.neighborhelp.paymentService.paymentEnum.PayTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("payment_record")
public class PaymentRecord {
    @TableId(type = IdType.ASSIGN_ID)  // MyBatis-Plus 主键策略（雪花ID）
    private Long id;                // 主键ID

    @TableField("pay_id")
    private String payId;           // 微信支付订单号

    @TableField("wallet_id")
    private Long walletId;          // 收款钱包ID

    @TableField("out_trade_no")
    private String outTradeNo;      // 商户订单号（唯一）

    @TableField("prepay_id")
    private String prepayId;        // 预支付交易会话标识

    // 使用枚举类型定义状态
    @TableField("pay_status")
    private PayStatusEnum payStatusEnum;    // 支付状态：SUCCESS,REFUND,NOTPAY,CLOSED

    @TableField("add_money_status")
    private AddMoneyStatusEnum addMoneyStatusEnum; // 加钱状态：pending,processing,completed,failed

//    @TableField(value = "create_time")
//    private LocalDateTime createTime; // 创建时间
//
//    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
//    private LocalDateTime updateTime; // 更新时间

    @TableField("pay_type")
    private PayTypeEnum payTypeEnum;        // 支付方式：WECHAT_PAY,ALIPAY,BALANCE,OTHER

}
