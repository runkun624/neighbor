package com.deeplove.neighborhelp.divisionService.domain.vao;


import com.deeplove.neighborhelp.divisionService.domain.enums.DivisionEnum;
import lombok.Data;

@Data
public class DivisionDto {
    /**
     * 订单id
     */

    private long orderId;

    /**
     * 邻工ID
     */
    private long neighborId;

    /**
     * 区号
     */
    private long aeraCode;

    /**
     * 订单类型
     */
    private DivisionEnum type;

    /**
     * 订单金钱
     */
    private long money;
}
