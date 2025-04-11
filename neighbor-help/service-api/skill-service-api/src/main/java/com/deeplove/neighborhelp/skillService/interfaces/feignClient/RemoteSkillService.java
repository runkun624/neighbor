package com.deeplove.neighborhelp.skillService.interfaces.feignClient;

import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillSimpleVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignFallback.RemoteSkillFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@FeignClient(contextId = "remoteSkillService", value =ServiceNameConstants.SKILL_SERVICE,
        name = "skill-service",
        fallbackFactory = RemoteSkillFallbackFactory.class)
public interface RemoteSkillService {
    /**
     * 根据用户id获取用户技能
     * @param userId
     * @return
     */
    @GetMapping("/skills/userid")
    R<List<WorkerSkillSimpleVo>> getSkillsByUserId(@RequestParam Long userId);

    /**
     * 为邻工添加技能
     * @param userId
     * @param skills
     * @return
     */
    @PostMapping("/skills/append")
    R<Boolean> appendSkillById(@RequestParam Long userId, @RequestBody List<SkillCreateDTO> skills);

    /**
     * 批量查询技能标签
     * @param tagIds
     * @return
     */
    @GetMapping("/skill/listTag")
    R<List<TagVo>> getSkillTags(@RequestParam List<Long> tagIds);
}
