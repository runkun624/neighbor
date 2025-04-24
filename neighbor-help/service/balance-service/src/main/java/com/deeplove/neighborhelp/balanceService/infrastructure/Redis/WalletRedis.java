package com.deeplove.neighborhelp.balanceService.infrastructure.Redis;

import com.deeplove.neighborhelp.balanceService.domain.aggregate.UserWallet;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Component
public class WalletRedis {
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public static String WALLET_KEY(Long walletId) {
        return "user:wallet:" + walletId;
    }

    public static String WALLET_LOCK_KEY(Long walletId) {
        return "user:wallet:redis_lock" + walletId;
    }

    public static String WALLET_SQL_LOCK_KEY(Long walletId) {
        return "user:wallet:sql_lock:" + walletId;
    }

    /**
     * 从redis中加载钱包
     *
     * @param walletId 钱包id
     * @return 用户钱包
     */
    public UserWallet getWallet(Long walletId) {
        Map<Object, Object> hashMap = redisTemplate.opsForHash().entries(WALLET_KEY(walletId));
        if (hashMap.isEmpty()) {
            return null;
        }
        Date lastWithdrawTime = (Date) hashMap.get("lastWithdrawTime");
        if (lastWithdrawTime == null) {
            // 将hashMap转换为UserWallet对象
            return UserWallet.builder()
                    .id(walletId)
                    .userId((Long) hashMap.get("userId"))
                    .balance((Long) hashMap.get("balance"))
                    .build();
        } else {
            return UserWallet.builder()
                    .id(walletId)
                    .userId((Long) hashMap.get("userId"))
                    .balance((Long) hashMap.get("balance"))
                    .lastWithdrawTime(lastWithdrawTime)
                    .build();
        }

    }

    /**
     * 将钱包信息存入redis
     * <br/>
     * 有效的锁控制
     *
     * @param userWallet 用户钱包
     */
    public void setWallet(UserWallet userWallet) {
        RLock lock = getRedisLock(userWallet.getId());
        try {
            // 尝试获取锁，最多等待5秒，锁定30秒
            if (!lock.tryLock(5, 30, TimeUnit.SECONDS)) return;
            updateWalletHash(userWallet);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    private void updateWalletHash(UserWallet userWallet) {
        HashMap<String, Object> map = userWallet.toHashMap();
        map.values().removeIf(Objects::isNull);
        redisTemplate.opsForHash().putAll(WALLET_KEY(userWallet.getId()), map);
    }

    /**
     * 从redis中预扣除钱包余额
     * <br/>
     * 有效的锁控制
     *
     * @param walletId 钱包id
     * @param money    扣除金额
     */
    public boolean declineWallet(Long walletId, Long money) {
        RLock lock = getRedisLock(walletId);
        try {
            // 尝试获取锁，最多等待5秒，锁定30秒
            if (!lock.tryLock(5, 30, TimeUnit.SECONDS)) return false;
            UserWallet userWallet = getWallet(walletId);
            if (userWallet == null || userWallet.getBalance() < money) return false;
            // 更新钱包余额
            userWallet.setBalance(userWallet.getBalance() - money);
            setWallet(userWallet);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    /**
     * 从redis中预增加钱包余额
     * <br/>
     * 有效的锁控制
     *
     * @param walletId 钱包id
     * @param money    增加金额
     */
    public boolean increaseWallet(Long walletId, Long money) {
        RLock lock = getRedisLock(walletId);
        try {
            // 尝试获取锁，最多等待5秒，锁定30秒
            if (!lock.tryLock(5, 30, TimeUnit.SECONDS)) return false;
            UserWallet userWallet = getWallet(walletId);
            if (userWallet == null) return false;
            // 更新钱包余额
            userWallet.setBalance(userWallet.getBalance() + money);
            setWallet(userWallet);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    public RLock getSqlLock(Long id) {
        return redissonClient.getLock(WALLET_SQL_LOCK_KEY(id));
    }

    public RLock getRedisLock(Long id) {
        return redissonClient.getLock(WALLET_LOCK_KEY(id));
    }

    public void setNullWallet(Long id) {
        redisTemplate.opsForValue().set(WALLET_KEY(id), null, 30, TimeUnit.SECONDS);
    }
}
