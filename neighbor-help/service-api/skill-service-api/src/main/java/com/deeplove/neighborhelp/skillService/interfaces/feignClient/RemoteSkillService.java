package com.deeplove.neighborhelp.skillService.interfaces.feignClient;

import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillSimpleVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignFallback.RemoteSkillFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;


@FeignClient(contextId = "remoteSkillService", value =ServiceNameConstants.SKILL_SERVICE,
        fallbackFactory = RemoteSkillFallbackFactory.class)
public interface RemoteSkillService {
    @GetMapping("/skills/userid")
    R<List<WorkerSkillSimpleVo>> getSkillsByUserId(@RequestParam Long userId);
    @PostMapping("/skills/append")
    R<Boolean> appendSkillById(@RequestParam Long userId, @RequestParam List<SkillCreateDTO> skills);
}
