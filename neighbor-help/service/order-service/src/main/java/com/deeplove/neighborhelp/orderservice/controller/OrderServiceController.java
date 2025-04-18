package com.deeplove.neighborhelp.orderservice.controller;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.DelayOrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderCommentVo;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import com.deeplove.neighborhelp.order.service.api.model.WorkerFinishInfo;
import com.deeplove.neighborhelp.order.service.api.model.WorkerStartInfo;
import com.deeplove.neighborhelp.orderservice.dto.DirectOrderDto;
import com.deeplove.neighborhelp.order.service.api.model.OrderStatusStats;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * order service对外接口
 **/
@RestController
public class OrderServiceController extends BaseController {
    @Autowired
    IOrderService orderService;
    /**
     * 根据邻工id获取定向订单
     *
     * @param workerId
     * @return
     */
    @GetMapping("/order/direct")
    R<List<OrderDetail>> getDirectOrderList(@RequestParam long workerId) {
        if (workerId <= 0) {
            return R.fail("worker id invalid");
        }
        return R.ok(orderService.getDirectOrderListByWorkerId(workerId));
    }

    /**
     * 邻工获取附近订单，按照距离排序
     *
     * @param workerId
     * @param centGeoHash geohash
     * @param level       范围
     * @return
     */
    @GetMapping("/order/matchgeo")
    R<List<OrderDetail>> getNearbyOrderList(@RequestParam long workerId, @RequestParam String centGeoHash, @RequestParam int level) {
        return R.ok(orderService.getNearbyOrderList(centGeoHash, level));
    }

    /**
     * 获取订单所有状态的统计
     *
     * @return
     */
    @GetMapping("/orders/statistics/status")
    R<OrderStatusStats> getStatisticsOrderList(){
        return R.ok(orderService.getOrderStatusStats());
    }

    /**
     * 修改订单
     *
     * @param orderId
     * @param order
     * @return
     */
    @PutMapping("/order/user/{orderId}")
    R<Void> updateOrderDetail(@PathVariable("orderId") Long orderId, @RequestBody CommunityOrder order) {
        if (orderService.updateOrderDetail(orderId, order)) {
            return R.ok();
        }
        return R.fail(ApiResponse.ORDER_ACCEPTED.getCode(),ApiResponse.ORDER_ACCEPTED.getMsg());
    }

    /**
     * （用户）发送广播订单
     *
     * @param order 订单入参
     * @return
     */
    @PostMapping("/order/user")
    R<Long> sendBroadcastOrder(@RequestBody CommunityOrderDto order){
        return R.ok(orderService.createBroadcastOrder(order));
    }

    /**
     * （内部接口）根据订单id列表查询订单详情列表
     *
     * @param orderIdList 订单id列表
     * @return 订单详情列表
     */
    @PostMapping("/order/getbylist")
    R<List<OrderDetail>> getOrderListByIdList(@RequestBody List<Long> orderIdList) {
        return R.ok(orderService.getOrderListByIdList(orderIdList));
    }

    /**
     * 用户取消订单
     *
     * @return 返回
     */
    @PutMapping("/order/user/{id}/cancel")
    R<Boolean> cancelOrder(@PathVariable Long id) {
        return R.ok(orderService.cancelOrder(id));
    }

    /**
     * 用户发布定向订单
     *
     * @param orderDto 输入
     * @return 返回
     */
    @PostMapping("/order/user/direct")
    R<Long> addDirectOrder(@RequestBody DirectOrderDto orderDto) {
        return R.ok(orderService.addDirectOrder(orderDto));
    }


    /**
     * 用户获取订单列表
     * 分页接口
     *
     * @return 返回
     */
    @GetMapping("/order/user")
    TableDataInfo getOrderListForUser(@RequestParam(required = false) Integer status, @RequestParam(required = false) Boolean comment) {
        startPage();
        CommunityOrder communityOrder = new CommunityOrder();
        communityOrder.setOrderStatus(status);
        communityOrder.setCommented(comment);
        return getDataTable(orderService.getOrderListForUser(communityOrder));
    }

    /**
     * 查看订单详情
     *
     * @return 返回
     */
    @GetMapping("/order/worker/{id}")
    R<OrderDetail> getOrderDetail(@PathVariable Long id) {
        return R.ok(orderService.getOrderDetailForWorker(id));
    }

    /**
     * 查看订单详情
     *
     * @return 返回
     */
    @GetMapping("/order/user/{id}")
    R<OrderDetail> getOrderDetailForUser(@PathVariable Long id) {
        return R.ok(orderService.getOrderDetailForWorker(id));
    }

    /**
     * 邻工查看已接订单列表，默认按照updatetime排序
     * 直接用ruoyi的分页表模式
     *
     * @return 返回
     */
    @GetMapping("/order/worker")
    TableDataInfo getOrderListForWorker(OrderDetail orderDetail) {
        startPage();
        List<OrderDetail> list = orderService.getOrderListForWorker(orderDetail);
        return getDataTable(list);
    }

    /**
     * 邻工开始订单
     *
     * @param id
     * @return
     */
    @PutMapping("/order/worker/{id}/start")
    R<Boolean> workerStartOrder(@PathVariable Long id, @RequestBody WorkerStartInfo workerStartInfo) {
        return R.ok(orderService.workerStartOrder(id, workerStartInfo));
    }

    /**
     * 邻工完成订单
     *
     * @param id
     * @return
     */
    @PutMapping("/order/worker/{id}/finish")
    R<Boolean> workerFinishOrder(@PathVariable Long id, @RequestBody WorkerFinishInfo workerFinishInfo) {
        return R.ok(orderService.workerFinishOrder(id, workerFinishInfo));
    }

    /**
     * 获取订单的技能标签
     *
     * @param id 订单编号
     * @return 订单技能
     */
    @GetMapping("/orders/tags/{id}")
    R<List<OrderTag>> getOrderTagListByOrder(@PathVariable("id") Long id) {
        return R.ok(orderService.getOrderTagListByOrder(id));
    }

    /**
     * 更新订单的技能标签
     *
     * @param id 订单编号
     * @return 订单技能
     */
    @PostMapping("/orders/tags/{id}")
    R<Boolean> updateTagToOrder(@PathVariable("id") Long id, @RequestBody List<OrderTag> orderTagList) {
        return R.ok(orderService.updateTagToOrder(id, orderTagList));
    }

    /**
     * 邻工取消订单
     *
     * @param orderId
     * @return
     */
    @PutMapping("/order/worker/{orderId}/cancel")
    R<Boolean> workerCancelOrder(@PathVariable Long orderId) {
        return R.ok(orderService.workerCancelOrder(orderId));
    }

    /**
     * 检查订单超时
     *
     * @param id
     * @return
     */
    @GetMapping("/worker/{id}/delay/order")
    R<List<DelayOrderDetail>> getDelayOrderList(@PathVariable Long id) {
        return R.ok(orderService.getDelayOrderList(id));
    }

    /**
     * 邻工接单
     *
     * @param id
     * @return
     */
    @PutMapping("/order/worker/{id}/accept")
    R<Boolean> acceptOrder(@PathVariable Long id) {
        return R.ok(orderService.acceptOrder(id));
    }

    /**
     * 邻工拒单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PutMapping("/order/worker/{id}/reject")
    public R<Boolean> rejectOrder(@PathVariable Long id) {
        return R.ok(orderService.rejectOrder(id));
    }

    /**
     * 邻工是否还有未完成订单
     *
     * @return 操作结果
     */
    @GetMapping("/order/worker/unfinish")
    public R<Boolean> hasUnfinishedOrder() {
        return R.ok(orderService.hasUnfinishedOrder());
    }

    /**
     * 用户删除订单
     *
     * @return 操作结果
     */
    @DeleteMapping("/order/user/{id}")
    public R<Boolean> deleteOrder(@PathVariable Long id) {
        return R.ok(orderService.deleteOrder(id));
    }

    /**
     * 获取订单统计数量
     *
     * @return 操作结果
     */
    @GetMapping("/order/user/count")
    public R<Long> getOrderCount(@RequestParam(required = false) Integer status) {
        return R.ok(orderService.getOrderCount(status));
    }

    /**
     * 获取订单评价信息
     *
     * @param comment 是否已评价
     * @return 订单评价信息
     */
    @GetMapping("/order/user/comment")
    public R<List<OrderCommentVo>> getOrderComment(@RequestParam Boolean comment) {
        return R.ok(orderService.getOrderComment(comment));
    }
}
