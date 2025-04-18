package com.deeplove.neighborhelp.balanceService.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.balanceService.infrastructure.mapper.UserWalletMapper;
import com.deeplove.neighborhelp.balanceService.service.IUserWalletService;
import com.deeplove.neighborhlep.balanceService.domain.aggregate.UserWallet;
import org.springframework.stereotype.Service;

@Service
public class IUserWalletServiceImpl extends ServiceImpl<UserWalletMapper, UserWallet> implements IUserWalletService {
}
