package com.deeplove.neighborhelp.chatroomService.api.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class MsgContent {

    @JsonProperty("Text")
    private String text;
}