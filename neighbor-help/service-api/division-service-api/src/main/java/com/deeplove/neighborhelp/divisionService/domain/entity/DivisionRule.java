package com.deeplove.neighborhelp.divisionService.domain.entity;


import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Table;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

/**
 * 分账规则实体类
 */
@Data
@Table(name = "division_rule")
public class DivisionRule {

    @Id
    @GeneratedValue(generator = "snowflake-id")
//    @GenericGenerator(name = "snowflake-id", strategy = "com.your.package11.SnowflakeIdGenerator")
    private Long id;

    @Column(name = "rate")
    private Double rate;

    @Column(name = "name")
    private String name;

    @Column(name = "wallet_id")
    private Long walletId;

    @Column(name = "area_code")
    private Long areaCode;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    /**
     * 当前分账规则是否生效的状态，true表示生效，false表示不生效
     */
    @Column(name = "status")
    private boolean status = true;

    /**
     * 当前规则对应的钱包类别，1表示平台、2表示合伙人、3表示爱心基金
     */
    @Column(name = "wallet_type")
    private String wallet_type;
}
