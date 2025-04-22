package com.deeplove.neighborhelp.chatroomService.api.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MsgBody {

    @JsonProperty("MsgType")
    private String msgType;

    @JsonProperty("MsgContent")
    private MsgContent msgContent;
}