package com.deeplove.neighborhelp.balanceService.domain.IRepository;

import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhlep.balanceService.domain.entity.WithdrawOrder;
import org.redisson.api.RLock;

import java.util.List;

public interface IUserWalletRepository {

    /* 钱包查询 */

    /**
     * 根据用户id查询钱包
     *
     * @param userId 用户id
     * @return 钱包列表
     */
    List<UserWallet> findWalletsByUserId(Long userId);

    /**
     * 根据钱包id查询钱包
     *
     * @param id 钱包id
     * @return 钱包
     */
    UserWallet findWalletByWalletId(Long id);

    /* 钱包更新 */

    /**
     * 新增钱包
     * <br/>
     * 注意：该操作没有锁控制
     *
     * @param balance 钱包
     * @return 是否成功
     */
    boolean insertWallet(UserWallet balance);

    /**
     * 提交更新钱包的请求
     *
     * @param wallet    钱包
     * @param walletIds
     * @return 是否成功
     */
    boolean submitCacheUpdateWallet(List<Long> walletIds);

    /* 流水记录更新 */

    /**
     * 批量新增或更新交易记录
     *
     * @param collect 交易记录列表
     */
    void saveBatchTransactions(List<TransactionRecord> collect);

    /**
     * 根据钱包id查询交易记录
     *
     * @param walletId 钱包id
     * @return 交易记录列表
     */
    List<TransactionRecord> findTransactionsByWalletId(Long walletId);

    /* 提现操作 */

    /**
     * 批量新增或更新提现订单
     *
     * @param withdrawOrder 提现订单列表
     */
    void saveWithdrawOrder(WithdrawOrder withdrawOrder);

    /**
     * 预扣除钱包余额（不实时同步到数据库）
     *
     * @param walletId 钱包id
     * @param money    扣除金额
     * @return 钱包
     */
    boolean preDeclineWalletById(Long walletId, Long money);

    /**
     * 尝试将redis中的数据更新到数据库
     *
     * @param walletId 钱包id
     * @return 是否成功
     */
    boolean tryUpdateWallet(Long walletId);

    /**
     * 获取 sql 锁
     * @param walletId 钱包id
     * @return RLock
     */
    RLock getSqlLock(Long walletId);

    /**
     * 预增加钱包余额（不实时同步到数据库）
     *
     * @param walletId 钱包id
     * @param money    增加金额
     * @return 钱包
     */
    boolean preIncreaseWalletById(Long walletId, Long money);

    List<TransactionRecord> findAllTransactions();
}
