package com.deeplove.neighborhelp.collectionService.interfaces.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class WorkerIdDetail {
    private long workerId;
    private String workerName;
    private String workerPhone;
    private List<String> skillNameList;
    private String updateTime;
}
