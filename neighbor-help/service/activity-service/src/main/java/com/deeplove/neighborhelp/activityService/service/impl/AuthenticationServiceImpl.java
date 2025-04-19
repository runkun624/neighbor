package com.deeplove.neighborhelp.activityService.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.domain.po.Authentication;
import com.deeplove.neighborhelp.activityService.service.IAuthenticationService;
import com.deeplove.neighborhelp.activityService.mapper.AuthenticationMapper;
import org.springframework.stereotype.Service;

/**
* @author DL
* @description 针对表【authentication(认证信息表)】的数据库操作Service实现
* @createDate 2025-04-19 18:21:25
*/
@Service
public class AuthenticationServiceImpl extends ServiceImpl<AuthenticationMapper, Authentication>
    implements IAuthenticationService {

}




