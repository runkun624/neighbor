package com.deeplove.neighborhelp.paymentService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.paymentService.dto.entity.PaymentRecord;
import com.deeplove.neighborhelp.paymentService.paymentEnum.AddMoneyStatus;
import feign.Param;

public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
    // 自定义查询方法示例
    PaymentRecord selectByOutTradeNo(@Param("outTradeNo") String outTradeNo);

    // 更新加钱状态
    int updateAddMoneyStatus(@Param("id") Long id,
                             @Param("addMoneyStatus") AddMoneyStatus addMoneyStatus);
}
