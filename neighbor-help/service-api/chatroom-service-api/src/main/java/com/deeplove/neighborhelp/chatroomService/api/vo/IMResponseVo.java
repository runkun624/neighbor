package com.deeplove.neighborhelp.chatroomService.api.vo;



import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IMResponseVo {
    private String ActionStatus;
    private String ErrorInfo;
    private int ErrorCode;

    // 构造函数
    public IMResponseVo() {
    }
}