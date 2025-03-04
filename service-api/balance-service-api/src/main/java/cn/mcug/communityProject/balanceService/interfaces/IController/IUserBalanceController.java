package cn.mcug.communityProject.balanceService.interfaces.IController;

import cn.mcug.communityProject.balanceService.domain.entity.TransactionRecord;
import cn.mcug.communityProject.balanceService.interfaces.vo.BalanceVo;
import cn.mcug.communityProject.utils.response.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

public interface IUserBalanceController {
    /**
     * 获取用户总余额信息
     *
     * @return 用户总余额信息
     */
    @GetMapping("/balance")
    R<BalanceVo> getUserBalance();

    /**
     * 获取用户收支明细
     *
     * @return 用户收支明细列表
     */
    @GetMapping("/balance/details")
    R<List<TransactionRecord>> getUserBalanceDetails();

    /**
     * 用户请求提现
     *
     * @return 提现结果
     */
    @PostMapping("/balance/withdraw")
    R<Object> withdrawBalance();
}
