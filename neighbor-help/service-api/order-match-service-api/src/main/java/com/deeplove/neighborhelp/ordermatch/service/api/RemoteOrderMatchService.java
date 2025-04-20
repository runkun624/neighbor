package com.deeplove.neighborhelp.ordermatch.service.api;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.ordermatch.service.api.factory.RemoteOrderMatchFallbackFactory;
import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.deeplove.neighborhelp.ordermatch.service.api.model.MatchWorkerInput;
import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.feign.FeignRequestInterceptor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单匹配模块提供的远程调用接口
 */
@FeignClient(contextId = "remoteOrderMatchService", value = ServiceNameConstants.ORDER_MATCH_SERVICE,
        fallbackFactory = RemoteOrderMatchFallbackFactory.class,configuration = FeignRequestInterceptor.class)
public interface RemoteOrderMatchService {

    /**
     * 邻工获取附近的匹配订单，同时包含定向订单
     *
     * @param level 缩放等级
     * @param centGeoHash geohash
     * @return 订单列表
     */
    @GetMapping("/match/order")
    R<List<CommunityOrderVo>> getNearbyOrderList(@RequestParam("level") int level, @RequestParam String centGeoHash,
                                                 @RequestHeader String authorization);

    /**
     * 用户获取附近邻工列表
     *
     * @param level 缩放等级
     * @param centGeoHash geohash
     * @return 邻工列表
     */
    @GetMapping("/match/worker")
    R<Map<String, List<WorkerVo>>> getNearbyWorkerList(@RequestParam("level") int level, @RequestParam String centGeoHash,
                                                       @RequestHeader String authorization);

    /**
     * 用户匹配的邻工列表
     * 按照评分排序
     *
     * @return 邻工列表
     */
    @PostMapping("/match/worker/byorder")
    R<List<WorkerVo>> getMatchWorkerList(@RequestBody MatchWorkerInput matchInput, @RequestHeader String authorization);
}
