package com.deeplove.neighborhelp.order.service.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 19:27
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkerStartInfo {
    private String orderId;
    private String name;
    private String latLon;
    private String address;
    private String url;
}
