package com.deeplove.neighborhelp.charityScoreService.service.impl;

import com.deeplove.neighborhelp.charityScoreService.domain.dto.UpdateCharityScoreDTO;
import com.deeplove.neighborhelp.charityScoreService.domain.entity.CharityScore;
import com.deeplove.neighborhelp.charityScoreService.domain.entity.CharityScoreTransaction;
import com.deeplove.neighborhelp.charityScoreService.mapper.CharityScoreMapper;
import com.deeplove.neighborhelp.charityScoreService.mapper.CharityScoreTransactionMapper;
import com.deeplove.neighborhelp.charityScoreService.service.CharityScoreService;
import com.ruoyi.common.core.utils.uuid.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class CharityScoreServiceImpl implements CharityScoreService {
    @Autowired
    private CharityScoreMapper charityScoreMapper;
    @Autowired
    private CharityScoreTransactionMapper charityScoreTransactionMapper;

    /**
     * 更新积分
     * @param updateCharityScoreDTO
     * @return
     */
    @Override
    @Transactional
    public boolean updateCharityScore(UpdateCharityScoreDTO updateCharityScoreDTO) {
        CharityScore charityScoreFrom=charityScoreMapper.selectById(updateCharityScoreDTO.getFromUserId());
        CharityScore charityScoreTo=charityScoreMapper.selectById(updateCharityScoreDTO.getToUserId());
        if(charityScoreFrom==null||charityScoreTo==null){
            log.error("用户不存在，fromUserId={},toUserId={}",updateCharityScoreDTO.getFromUserId(),updateCharityScoreDTO.getToUserId());
            return false;
        }
        Integer scoreFrom=charityScoreFrom.getScore();
        Integer scoreTo=charityScoreTo.getScore();

        //检查积分余额
        if(updateCharityScoreDTO.getScore()>=scoreFrom){
            log.error("积分不足，积分余额为{}，需要扣除{}",scoreFrom,updateCharityScoreDTO.getScore());
            return false;
        }
        //更新积分,数据库更新操作
        try {
            charityScoreFrom.setScore(scoreFrom-updateCharityScoreDTO.getScore());
            charityScoreTo.setScore(scoreTo+updateCharityScoreDTO.getScore());
            charityScoreMapper.updateById(charityScoreTo);
            charityScoreMapper.updateById(charityScoreFrom);
            //添加交易记录
            CharityScoreTransaction charityScoreTransaction=new CharityScoreTransaction().builder()
                    .id(IdUtils.snowflakeId())
                    .toUserId(updateCharityScoreDTO.getToUserId())
                    .score(updateCharityScoreDTO.getScore())
                    .orderId(updateCharityScoreDTO.getOrderId())
                    .fromUserId(updateCharityScoreDTO.getFromUserId())
                    .build();
            charityScoreTransactionMapper.insert(charityScoreTransaction);
            return true;
        }catch (Exception e){
            log.error("更新积分失败，fromUserId={},toUserId={},score={}",updateCharityScoreDTO.getFromUserId(),updateCharityScoreDTO.getToUserId(),updateCharityScoreDTO.getScore());
            return false;
        }
    }
}
