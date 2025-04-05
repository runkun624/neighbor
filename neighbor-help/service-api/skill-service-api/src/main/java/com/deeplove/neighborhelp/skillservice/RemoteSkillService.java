package com.deeplove.neighborhelp.skillservice;

import com.deeplove.neighborhelp.skillservice.domain.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillservice.factory.RemoteSkillFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;

import com.deeplove.community.common.core.constant.ServiceNameConstants;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * TODO 实现该模块式需要增加mapping地址， 与controller层一致
 **/
@FeignClient(contextId = "remoteSkillService", value = ServiceNameConstants.SKILL_SERVICE, fallbackFactory = RemoteSkillFallbackFactory.class)
public interface RemoteSkillService {

    R<List<WorkerSkillDetail>> getSkillsByUserId(@RequestParam Long userId);

    R<Boolean> appendSkillById(@RequestParam Long userId, @RequestParam List<String> skills);
}
