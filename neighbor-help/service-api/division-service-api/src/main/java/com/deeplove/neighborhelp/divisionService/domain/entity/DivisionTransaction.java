package com.deeplove.neighborhelp.divisionService.domain.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.sql.Date;

@Data
@Entity
@Table(name = "division_transaction")
public class DivisionTransaction {
    @Id
    @GeneratedValue(generator = "snowflake-id")
    private Long id;

    @Column(name = "wallet_id")
    private String walletId;

    @Column(name = "division_id")
    private Long divisionId;

    @Column(name = "money")
    private int money;

    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "sync_status")
    private boolean syncStatus;

    @Column(name = "insert_time")
    private Date insertTime;

    @Column(name = "update_time")
    private Date updateTime;


}
