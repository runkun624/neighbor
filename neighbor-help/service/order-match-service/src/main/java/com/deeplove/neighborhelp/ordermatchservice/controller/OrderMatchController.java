package com.deeplove.neighborhelp.ordermatchservice.controller;


import com.deeplove.neighborhelp.ordermatchservice.service.IOrderMatchService;
import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.deeplove.neighborhelp.ordermatch.service.api.model.MatchWorkerInput;
import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Author wangxinran1
 * @Date 2025/3/23 10:55
 **/
@Slf4j
@RestController
public class OrderMatchController {
    @Autowired
    private IOrderMatchService orderMatchService;
    /**
     * 邻工获取附近的匹配订单，同时包含定向订单
     *
     * @param level 缩放等级
     * @param centGeoHash geohash
     * @return 订单列表
     */
    @GetMapping("/match/order")
    R<List<CommunityOrderVo>> getNearbyOrderList(@RequestParam("level") int level, @RequestParam String centGeoHash,
                                                 @RequestHeader String authorization) {
        if (level < 0 || level > 3 || StringUtils.isBlank(centGeoHash)) {
            return R.fail("illegal level or centGeoHash");
        }
        return R.ok(orderMatchService.getNearbyOrderList(level, centGeoHash));
    }

    /**
     * 用户获取附近邻工列表
     *
     * @param level 缩放等级
     * @param centGeoHash geohash
     * @return 邻工列表
     */
    @GetMapping("/match/worker/")
    R<Map<String, List<WorkerVo>>> getNearbyWorkerList(@RequestParam("level") int level, @RequestParam String centGeoHash,
                                                       @RequestHeader String authorization) {
        return R.ok(orderMatchService.getNearbyWorkerList(level, centGeoHash));
    }

    /**
     * 用户匹配的邻工列表
     * 按照评分排序
     *
     * @return 邻工列表
     */
    @PostMapping("/match/worker/byorder")
    R<List<WorkerVo>> getMatchWorkerList(@RequestBody MatchWorkerInput matchInput, @RequestHeader String authorization) {
        return R.ok(orderMatchService.getMatchWorkerList(matchInput));
    }
}
