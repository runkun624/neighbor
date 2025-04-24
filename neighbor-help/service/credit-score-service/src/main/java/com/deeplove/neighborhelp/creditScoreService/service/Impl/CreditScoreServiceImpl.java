package com.deeplove.neighborhelp.creditScoreService.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.creditScoreService.mapper.CreditMapper;
import com.deeplove.neighborhelp.creditScoreService.mapper.CreditTransactionMapper;
import com.deeplove.neighborhelp.creditScoreService.service.ICreditScoreService;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreRequestVo;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreResponseVo;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.UserCreditNotifyVo;
import com.deeplove.neighborhelp.creditscore.service.api.enmu.ChangeType;
import com.deeplove.neighborhelp.creditscore.service.api.model.Credit;
import com.deeplove.neighborhelp.creditscore.service.api.model.CreditTransaction;
import jakarta.annotation.Resource;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.deeplove.community.common.core.constant.KafkaTopicConstant.ORDER_NOTIFY_TOPIC;
import static com.deeplove.community.common.core.constant.KafkaTopicConstant.USER_CREDIT_NOTIFY_TOPIC;

@Service
public class CreditScoreServiceImpl implements ICreditScoreService {

    @Resource
    private CreditMapper creditMapper;

    @Resource
    private CreditTransactionMapper creditTransactionMapper;
    @Override
    public CreditScoreResponseVo getCreditScore() {
        LambdaQueryWrapper<Credit> lambdaQueryWrapper = new LambdaQueryWrapper<Credit>().eq(Credit::getWorkerId, StpUtil.getLoginIdAsLong());
        Credit credit = creditMapper.selectOne(lambdaQueryWrapper);
        if(credit == null) {
            return null;
        }
        return CreditScoreResponseVo.builder().score(credit.getScore()).build();
    }

    @Override
    public Page<CreditTransaction> getTransactionsByWorkerId(Long workerId, int page, int size) {
        // 创建分页对象
        Page<CreditTransaction> creditTransactionPage = new Page<>(page, size);
        LambdaQueryWrapper<CreditTransaction> lambdaQueryWrapper = new LambdaQueryWrapper<CreditTransaction>();

        // 使用 MyBatis-Plus 提供的分页查询
        return creditTransactionMapper.selectPage(creditTransactionPage,
                lambdaQueryWrapper.eq(CreditTransaction::getWorkerId, workerId)
                .orderByDesc(CreditTransaction::getCreateTime));
    }

    @Override
    @Transactional
    public Integer updateCreditScore(CreditScoreRequestVo creditScoreRequestVo) {
        Long workId = StpUtil.getLoginIdAsLong();
        creditScoreRequestVo.setWorkerId(workId);

        try {
            // 查询信用信息
            LambdaQueryWrapper<Credit> queryWrapper = new LambdaQueryWrapper<Credit>()
                    .eq(Credit::getWorkerId, workId);
            Credit credit = creditMapper.selectOne(queryWrapper);

            if (credit == null) {
                throw new RuntimeException("信用信息不存在，无法更新积分");
            }

            // 计算新积分（如有负数限制，可在此处处理）

            int newScore = credit.getScore() +
                    (Math.abs(creditScoreRequestVo.getChangeValue())
                            *ChangeType.getValue(creditScoreRequestVo.getChangeType()));
            if (newScore < 0) {
                throw new IllegalArgumentException("积分不足，无法扣减");
            }

            credit.setScore(newScore);
            int updated = creditMapper.updateById(credit);
            if (updated != 1) {
                throw new RuntimeException("更新积分失败");
            }

            CreditTransaction creditTransaction = CreditTransaction.builder()
                    .workerId(workId)
                    .orderId(creditScoreRequestVo.getOrderId())
                    .changeValue(creditScoreRequestVo.getChangeValue())
                    .build();

            int inserted = creditTransactionMapper.insert(creditTransaction);
            if (inserted != 1) {
                throw new RuntimeException("插入积分记录失败");
            }

            return inserted;
        } catch (IllegalArgumentException e) {
            // 参数异常，例如积分不足等
//            log.warn("更新积分失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            // 其他系统异常
//            log.error("更新积分过程中发生异常", e);
            throw new RuntimeException("更新积分失败，请稍后再试");
        }
    }


    @KafkaListener(topics = USER_CREDIT_NOTIFY_TOPIC)
    @Transactional
    public void updateCreditScore(String message) {
        UserCreditNotifyVo userCreditNotifyVo = JSON.parseObject(message, UserCreditNotifyVo.class);
        CreditScoreRequestVo creditScoreRequestVo = CreditScoreRequestVo.builder()
                .workerId(userCreditNotifyVo.getUserId())
                .changeType(userCreditNotifyVo.getChangeType())
                .orderId(userCreditNotifyVo.getOrderId()).build();
        updateCreditScore(creditScoreRequestVo);
    }


}
