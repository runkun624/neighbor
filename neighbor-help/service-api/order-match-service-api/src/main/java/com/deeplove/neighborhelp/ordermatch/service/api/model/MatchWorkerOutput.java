package com.deeplove.neighborhelp.ordermatch.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MatchWorkerOutput {
    private List<WorkerVo> users;
    private String geoHash;
}
