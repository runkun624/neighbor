package com.deeplove.neighborhelp.recommendService.interfaces.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class WorkRecommend {
    private long workerId;
    private String workerName;
    private String phoneNumber;
    private List<String> skillNameList;
    private String updateTime;
}
