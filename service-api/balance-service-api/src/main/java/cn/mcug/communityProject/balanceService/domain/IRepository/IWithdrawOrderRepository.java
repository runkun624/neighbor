package cn.mcug.communityProject.balanceService.domain.IRepository;

import cn.mcug.communityProject.balanceService.domain.aggregate.WithdrawOrder;
import cn.mcug.communityProject.balanceService.pojo.type.BatchStatus;

public interface IWithdrawOrderRepository {
    WithdrawOrder save(WithdrawOrder order);    // 保存提现订单
    WithdrawOrder findByWithdrawId(Long id);    // 按ID查询订单
    void updateStatus(Long withdrawId, BatchStatus status); // 更新状态
}
