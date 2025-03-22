package com.deeplove.neighborhlep.balanceService.interfaces.vo;

import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BalanceVo {
    List<UserWallet> userWallets;

    /*
      // 拓展
      Long defaultWalletId;
      // ……
     */
}