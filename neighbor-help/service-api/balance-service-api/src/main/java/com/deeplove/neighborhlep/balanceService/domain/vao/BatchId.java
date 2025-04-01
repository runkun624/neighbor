package com.deeplove.neighborhlep.balanceService.domain.vao;

import lombok.Getter;

@Getter
public class BatchId {
    private final String batchId;

    public BatchId(String sdkBatchNo) {
        if (!validatePattern(sdkBatchNo)) {
            throw new RuntimeException("batchId is invalid");
        }
        this.batchId = sdkBatchNo;
    }

    private boolean validatePattern(String batchId) {
        return true;
    }

}
