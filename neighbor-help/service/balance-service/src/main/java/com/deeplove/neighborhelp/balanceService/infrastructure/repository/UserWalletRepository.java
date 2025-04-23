package com.deeplove.neighborhelp.balanceService.infrastructure.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhelp.balanceService.infrastructure.Redis.WalletRedis;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.TransactionRecordMapper;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.UserWalletMapper;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.WithdrawOrderMapper;
import com.deeplove.neighborhelp.balanceService.infrastructure.mq.IBalanceMQ;
import com.deeplove.neighborhelp.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhelp.balanceService.domain.entity.TransactionRecord;
import com.deeplove.neighborhelp.balanceService.domain.entity.WithdrawOrder;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class UserWalletRepository implements IUserWalletRepository {
    @Autowired
    private UserWalletMapper userWalletMapper;
    @Autowired
    private TransactionRecordMapper transactionRecordMapper;
    @Autowired
    private WithdrawOrderMapper withdrawOrderMapper;
    @Autowired
    private WalletRedis walletRedis;
    @Autowired
    private IBalanceMQ balanceMQ;

    @Override
    public List<UserWallet> findWalletsByUserId(Long userId) {
        List<UserWallet> userWalletList = userWalletMapper.selectList(Wrappers.<UserWallet>lambdaQuery()
                .select(UserWallet::getId)
                .eq(UserWallet::getUserId, userId));
        if (userWalletList == null || userWalletList.isEmpty()) {
            return null;
        }
        // 从redis中查询钱包
        return userWalletList.stream()
                .map(userWallet -> findWalletByWalletId(userWallet.getId()))
                .toList();
    }

    @Override
    public UserWallet findWalletByWalletId(Long id) {
        RLock sqlLock = walletRedis.getSqlLock(id);
        try {
            // 尝试获取锁
            if (!sqlLock.tryLock(0, 30, TimeUnit.SECONDS)) {
                sqlLock.lock();
            }
            // 获取锁后检查缓存
            UserWallet userWallet = walletRedis.getWallet(id);
            if (userWallet != null) return userWallet;

            try {
                // redis无缓存，则查询数据库
                userWallet = userWalletMapper.selectOne(Wrappers.<UserWallet>lambdaQuery()
                        .eq(UserWallet::getId, id));
                // 写入缓存
                if (userWallet != null) {
                    walletRedis.setWallet(userWallet);
                } else {
                    walletRedis.setNullWallet(id);
                }
                return userWallet;
            } finally {
                sqlLock.unlock();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("锁获取中断异常", e);
        } finally {
            if (sqlLock.isHeldByCurrentThread()) {
                sqlLock.unlock();
            }
        }
    }

    @Override
    public boolean insertWallet(UserWallet balance) {
        return userWalletMapper.insert(balance) > 0;
    }

    @Override
    public boolean submitCacheUpdateWallet(List<Long> walletIds) {
        walletIds.forEach(id -> {
            balanceMQ.updateCacheToDB(id);
        });
        return false;
    }


    @Override
    public boolean preDeclineWalletById(Long walletId, Long money) {
        if (findWalletByWalletId(walletId) == null) return false;
        return walletRedis.declineWallet(walletId, money);
    }

    public boolean tryUpdateWallet(Long walletId) {
        // 如果redis操作失败，更新数据库
        RLock sqlLock = walletRedis.getSqlLock(walletId);
        try {
            // 尝试获取锁
            if (!sqlLock.tryLock(0, 30, TimeUnit.SECONDS)) {
                return false;
            }
            return userWalletMapper.updateById(walletRedis.getWallet(walletId)) > 0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("锁获取中断异常", e);
        } finally {
            sqlLock.unlock();
        }
    }

    /**
     * 提交更新钱包的请求
     *
     * @param walletId 钱包id
     * @return sql锁
     */
    @Override
    public RLock getSqlLock(Long walletId) {
        return walletRedis.getSqlLock(walletId);
    }

    @Override
    public boolean preIncreaseWalletById(Long walletId, Long money) {
        if (findWalletByWalletId(walletId) == null) return false;
        return walletRedis.increaseWallet(walletId, money);
    }

    @Override
    public List<TransactionRecord> findAllTransactions() {
        return transactionRecordMapper.selectList(Wrappers.<TransactionRecord>lambdaQuery());
    }

    /*
     * 流水相关
     * */

    @Override
    public void saveBatchTransactions(List<TransactionRecord> collect) {
        transactionRecordMapper.insertOrUpdate(collect);
    }

    @Override
    public List<TransactionRecord> findTransactionsByWalletId(Long walletId) {
        return transactionRecordMapper.selectList(Wrappers.<TransactionRecord>lambdaQuery()
                .eq(TransactionRecord::getWalletId, walletId));
    }

    /*
     * 提现相关
     * */

    @Override
    public void saveWithdrawOrder(WithdrawOrder withdrawOrder) {
        withdrawOrderMapper.insertOrUpdate(withdrawOrder);
    }
}
