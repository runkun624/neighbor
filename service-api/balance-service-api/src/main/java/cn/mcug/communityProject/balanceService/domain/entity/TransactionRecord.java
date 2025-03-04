package cn.mcug.communityProject.balanceService.domain.entity;

import cn.mcug.communityProject.utils.type.TransactionType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TransactionRecord {
    @TableId
    private Long id; // 变动记录id
    private Long walletId; // 用户id
    private int money; // 变动金额
    private TransactionType type; // 变动类型
    private String description; // 变动描述

    private Long relatedUserId; // 变动来源用户id
    private Long orderId; // 变动来源订单id

    private Long happenedTime; // 变动时间
}
