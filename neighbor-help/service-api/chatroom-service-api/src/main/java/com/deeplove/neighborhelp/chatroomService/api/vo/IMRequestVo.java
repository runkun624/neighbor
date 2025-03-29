package com.deeplove.neighborhelp.chatroomService.api.vo;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IMRequestVo {
    @JsonProperty("UserID")
    private String UserID;
    @JsonProperty("Nick")
    private String Nick;
    @JsonProperty("FaceUrl")
    private String FaceUrl;

}