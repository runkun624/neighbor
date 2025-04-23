package com.deeplove.neighborhelp.balanceService.interfaces.vo;

import com.deeplove.neighborhelp.balanceService.domain.aggregate.UserWallet;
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