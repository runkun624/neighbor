package com.deeplove.neighborhelp.balanceService.application;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.balanceService.domain.IRepository.IUserWalletRepository;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.UserWalletMapper;
import com.deeplove.neighborhelp.balanceService.service.IUserWalletService;
import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import com.deeplove.neighborhlep.balanceService.domain.entity.TransactionRecord;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserWalletApplication extends ServiceImpl<UserWalletMapper, UserWallet> implements IUserWalletService {
    @Resource
    private IUserWalletRepository userWalletRepository;

    @Resource
    private IUserClient iUserClient;

    @Resource
    private RemoteSkillService remoteSkillService;


    public List<UserWallet> getUserBalance(Long loginId) {
        return userWalletRepository.findWalletsByUserId(loginId);
    }

    public List<TransactionRecord> getUserBalanceDetails(Long walletId) {
        List<TransactionRecord> transactionRecords = userWalletRepository.findTransactionsByWalletId(walletId);
        HashSet<Long> userIds = new HashSet<>();
        for (TransactionRecord transactionRecord : transactionRecords) {
            userIds.add(transactionRecord.getRelatedUserId());
        }
        List<Long> userIdList = userIds.stream().collect(Collectors.toList());
        R<List<UserInfoByIdVo>> result = iUserClient.getUserListByIds(userIdList);
        String code = result.getCode();
        if (String.valueOf(HttpStatus.SUCCESS).equals(code)) {
            List<UserInfoByIdVo> otherUserList = result.getData();
            for (TransactionRecord transactionRecord : transactionRecords) {
                for (UserInfoByIdVo userInfoByIdVo : otherUserList) {
                    if (transactionRecord.getRelatedUserId().equals(userInfoByIdVo.getUserId())) {
                        transactionRecord.setRelatedUserName(userInfoByIdVo.getRealName());
                        transactionRecord.setRelatedUserAvatar(userInfoByIdVo.getAvatar());
                    }
                }
            }
        }
        R<List<TagListVo>> skillResult = remoteSkillService.getSkillTagsByIdList(userIdList);
        code = skillResult.getCode();
        if (String.valueOf(HttpStatus.SUCCESS).equals(code)) {
            List<TagListVo> skillList = skillResult.getData();
            for (TransactionRecord transactionRecord : transactionRecords) {
                for (TagListVo skillVo : skillList) {
                    if (transactionRecord.getRelatedUserId().equals(skillVo.getUserId())) {
                        transactionRecord.setSkillTag(!skillVo.getTags().isEmpty()?skillVo.getTags().get(0).getTagName():"");
                    }
                }
            }
        }
        return transactionRecords;
    }
}
