package cn.mcug.communityProject.balanceService.interfaces.vo;

import cn.mcug.communityProject.balanceService.domain.aggregate.UserWallet;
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