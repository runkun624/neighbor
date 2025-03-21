package cn.mcug.communityProject.balanceService.interfaces.IController;

import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.interfaces.vo.BalanceVo;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

public interface IWalletUserController {
    String PREFIX = "/user";

    /**
     * 获取用户总余额信息
     *
     * @return 用户总余额信息
     */
    @GetMapping("/wallet")
    R<BalanceVo> getUserBalance();

    /**
     * 获取用户收支明细
     *
     * @return 用户收支明细列表
     */
    @GetMapping("/wallet/{walletId}/details")
    R<List<TransactionRecord>> getUserBalanceDetails(@PathVariable Long walletId);

    /**
     * 用户请求提现
     *
     * @return 提现结果
     */
    @PostMapping("/wallet/{walletId}/withdraw")
    R<Object> withdrawBalance(@PathVariable Long walletId);

    /**
     * 用户充值
     *
     * @return 充值结果
     */
    @PostMapping("/wallet/{walletId}/charge")
    R<Object> rechargeBalance(@PathVariable Long walletId);
}
