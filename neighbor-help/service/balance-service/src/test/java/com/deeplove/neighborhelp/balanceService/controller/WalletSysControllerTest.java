package com.deeplove.neighborhelp.balanceService.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.community.common.core.type.TransactionType;
import com.deeplove.neighborhelp.balanceService.application.SysWalletApplication;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.ChargeDto;
import com.deeplove.neighborhlep.balanceService.interfaces.dto.TransactionDto;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import io.jsonwebtoken.lang.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
class WalletSysControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WalletSysController walletSysController;

    /**
     * 已写入的钱包ID
     */
    private List<Long> walletIds = List.of(
            1906965706217029633L,
            1907047204307787777L,
            1907047616993812481L);

    @Test
    void initUserWallet() {
//        Assert.isTrue(walletSysController.initUserWallet(IdUtils.snowflakeId()));
    }

    @Test
    void rechargeBalance() {
        walletIds.forEach(id -> {
            R<Object> result = walletSysController.rechargeBalance(
                    id,
                    ChargeDto.builder()
                            .money(150L)
                            .payId(IdUtils.snowflakeId())
                            .build()
            );
            Assertions.assertEquals(R.ok().getCode(), result.getCode());
        });
    }

    @Test
    void createTransactions() {
        List<TransactionDto> transactionDtos = new ArrayList<>();
        transactionDtos.add(
                TransactionDto.builder()
                        .walletId(walletIds.get(0))
                        .type(TransactionType.LL_ORDER_COST)
                        .money(100)
                        .businessId(IdUtils.snowflakeId())
                        .relatedUserId(walletIds.get(1))
                        .build()
        );
        transactionDtos.add(
                TransactionDto.builder()
                        .walletId(walletIds.get(1))
                        .type(TransactionType.LL_ORDER_INCOME)
                        .money(80)
                        .businessId(IdUtils.snowflakeId())
                        .relatedUserId(walletIds.get(0))
                        .build()
        );
        transactionDtos.add(
                TransactionDto.builder()
                        .walletId(walletIds.get(2))
                        .type(TransactionType.LL_PENALTY_INCOME)
                        .money(20)
                        .businessId(IdUtils.snowflakeId())
                        .relatedUserId(walletIds.get(0))
                        .build()
        );
        walletSysController.createTransactions(transactionDtos);
    }
}