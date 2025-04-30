package com.deeplove.neighborhelp.orderservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.community.common.core.type.OrderStatus;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrderOld;
import com.deeplove.neighborhelp.orderservice.mapper.OrderMapper;
import com.deeplove.neighborhelp.orderservice.mapper.OrderOldMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.BatchResult;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author wangxinran1
 * @Date 2025/4/27 20:03
 **/
@Service
@Slf4j
@RequiredArgsConstructor
public class OrderDataMigrationService {

    private final OrderMapper orderMapper;
    private final OrderOldMapper orderOldMapper;
    private final TransactionTemplate transactionTemplate;

    // 每天凌晨1点执行
    @Scheduled(cron = "0 0 1 * * ?")
    @Transactional
    public void migrateCompletedOrders() {
        // 计算15天前的日期
        LocalDateTime fifteenDaysAgo = LocalDateTime.now().minusDays(15);
        // 使用编程式事务管理
        transactionTemplate.execute(status -> {
            // 查询符合条件的订单

            LambdaQueryWrapper<CommunityOrder> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CommunityOrder::getOrderStatus, OrderStatus.FINISHED.getStatus())
                    .lt(CommunityOrder::getFinishedTime, fifteenDaysAgo);
            List<CommunityOrder> ordersToMigrate = orderMapper.selectList(queryWrapper);
            log.info("Migrating completed orders...");

            if (!ordersToMigrate.isEmpty()) {
                log.info("Migrating completed orders: {}", ordersToMigrate.size());
                // 转换为历史订单
                List<CommunityOrderOld> historyOrders = ordersToMigrate.stream()
                        .map(this::convertToHistoryOrder)
                        .collect(Collectors.toList());

                // 批量插入历史表
                List<BatchResult> results = orderOldMapper.insert(historyOrders);
                log.info("insert history orders: {}", results.size());
                // 批量删除原表数据
                List<Long> idsToDelete = ordersToMigrate.stream()
                        .map(CommunityOrder::getId)
                        .collect(Collectors.toList());
                orderMapper.deleteByIds(idsToDelete);
            }
            return null;
        });
    }

    private CommunityOrderOld convertToHistoryOrder(CommunityOrder communityOrder) {
        CommunityOrderOld communityOrderOld = new CommunityOrderOld();
        BeanUtils.copyProperties(communityOrder, communityOrderOld);
        communityOrderOld.setArchiveYear(LocalDateTime.now().getYear());
        return communityOrderOld;
    }
}
