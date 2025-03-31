package com.deeplove.neighborhelp.order.service.api.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 19:22
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("worker_service_evidence")
public class WorkerServiceEvidence {
    @TableId(value = "id", type = IdType.ASSIGN_ID) // 根据 ID 生成策略调整
    private Long id;

    @TableField("order_id")
    private Long orderId;

    @TableField("address_name")
    private String addressName;

    @TableField("address")
    private String address;

    @TableField("lat_lon")
    private String latLon;

    @TableField("photo_url")
    private String photoUrl;

    @TableField(value = "create_time", fill = FieldFill.INSERT) // 自动填充
    private LocalDateTime createTime;
}