package com.deeplove.neighborhelp.chatroomService.api.vo;

import lombok.Data;

@Data
public class OrderEventVo {
    private Long orderId;
    private Long userId;
    private String event_type;
}
