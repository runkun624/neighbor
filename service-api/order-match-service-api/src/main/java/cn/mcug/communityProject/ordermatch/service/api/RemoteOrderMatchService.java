package cn.mcug.communityProject.ordermatch.service.api;

import cn.mcug.communityProject.common.core.constant.ServiceNameConstants;
import cn.mcug.communityProject.order.service.api.model.CommunityOrder;
import cn.mcug.communityProject.ordermatch.service.api.factory.RemoteOrderMatchFallbackFactory;
import cn.mcug.communityProject.ordermatch.service.api.model.WorkerMatchInput;
import org.springframework.cloud.openfeign.FeignClient;

import java.util.List;
import java.util.Set;

import com.ruoyi.common.core.domain.R;
import cn.mcug.communityProject.userService.domain.aggregate.User;
import org.springframework.web.bind.annotation.*;

/**
 * 订单匹配模块提供的远程调用接口
 */
@FeignClient(contextId = "remoteOrderMatchService", value = ServiceNameConstants.ORDER_MATCH_SERVICE, fallbackFactory = RemoteOrderMatchFallbackFactory.class)
public interface RemoteOrderMatchService {

    /**
     * 邻工获取附近的匹配订单，同时包含定向订单
     *
     * @param level 缩放等级
     * @param centGeoHash geohash
     * @return 订单列表
     */
    @PostMapping("/match/order")
    R<List<CommunityOrder>> getNearbyOrderList(@RequestParam("level") int level, @RequestParam String centGeoHash,
                                               @RequestHeader String authorization);

    /**
     * 用户获取附近邻工列表
     *
     * @param authorization
     * @return 邻工列表
     */
    @GetMapping("/match/worker/")
    R<List<User>> getNearbyWorkerList(@RequestHeader String authorization);

    /**
     * 用户获取附近邻工列表
     *
     * @return 邻工列表
     */
    @PostMapping("/match/worker/byorder")
    R<List<User>> getMatchWorkerList(@RequestBody WorkerMatchInput matchInput, @RequestHeader String authorization);

}
