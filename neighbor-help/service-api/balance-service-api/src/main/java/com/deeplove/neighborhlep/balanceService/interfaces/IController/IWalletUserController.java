package com.deeplove.neighborhlep.balanceService.interfaces.IController;

import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import com.deeplove.neighborhlep.balanceService.interfaces.vo.BalanceVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface IWalletUserController {
    String PREFIX = "/wallet/user";

    /**
     * 获取用户总余额信息
     *
     * @return 用户总余额信息
     */
    @GetMapping(PREFIX)
    R<BalanceVo> getUserBalance();

    /**
     * 获取用户收支明细
     *
     * @return 用户收支明细列表
     */
    @GetMapping(PREFIX + "/{walletId}/details")
    R<List<TransactionRecord>> getUserBalanceDetails(@PathVariable Long walletId);

    /**
     * 用户请求提现<br/>
     * 采用统一转账策略，即先提交转账请求，每日定时任务统一发起转账
     *
     * @return 提现结果
     */
    @PostMapping(PREFIX + "/{walletId}/withdraw")
    R<Object> withdrawBalance(@RequestBody WithdrawOrder withdrawOrder);
}
