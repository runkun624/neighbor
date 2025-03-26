package com.deeplove.neighborhelp.divisionService.entity;


import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.Id;

import java.sql.Date;

/**
 * 分账规则实体类
 */
@Data
@Table(name = "division_rule")
public class DivisionRule {

    //TODO 更换成雪花ID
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

    @Column(name = "insert_time")
    private Date insertTime;

    @Column(name = "update_time")
    private Date updateTime;

    /**
     * 当前分账规则是否生效的状态，true表示生效，false表示不生效
     */
    @Column(name = "status")
    private boolean status = true;
}
