package com.deeplove.neighborhelp.order.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Set;


/**
 * @Author wangxinran1
 * @Date 2025/3/31 19:45
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkerFinishInfo {
    // 1或0,1为志愿服务，0为有偿服务
    private int type;
    /**
     * 完成该订单新增tagId列表
     */
    private Set<Long> tagIds;

    public enum WorkFinishType {
        voluntary(0), pay(1);
        @Getter
        private int value;
        WorkFinishType(int value) {
            this.value = value;
        }
    }
}
