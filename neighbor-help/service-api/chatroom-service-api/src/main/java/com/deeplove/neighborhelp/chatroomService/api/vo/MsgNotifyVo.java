package com.deeplove.neighborhelp.chatroomService.api.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MsgNotifyVo {

    @JsonProperty("ActionStatus")
    private String actionStatus;

    @JsonProperty("ErrorInfo")
    private String errorInfo;

    @JsonProperty("ErrorCode")
    private int errorCode;

    @JsonProperty("MsgTime")
    private long msgTime;

    @JsonProperty("MsgKey")
    private String msgKey;

    @JsonProperty("MsgId")
    private String msgId;
}
