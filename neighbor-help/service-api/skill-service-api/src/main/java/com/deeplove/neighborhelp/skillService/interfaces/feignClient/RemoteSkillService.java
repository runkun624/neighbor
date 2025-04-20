package com.deeplove.neighborhelp.skillService.interfaces.feignClient;

import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.interfaces.IController.ISkillController;
import com.deeplove.neighborhelp.skillService.interfaces.feignFallback.RemoteSkillFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Set;


@FeignClient(contextId = "remoteSkillService", value =ServiceNameConstants.SKILL_SERVICE,
        name = "skill-service",
        fallbackFactory = RemoteSkillFallbackFactory.class)
public interface RemoteSkillService /*extends ISkillController*/ {
    /**
     * 根据用户id获取用户技能
     * @param userId
     * @return
     */
    @GetMapping("/skill/userid")
    R<List<TagVo>> getSkillsByUserId(@RequestParam Long userId);

    /**
     * 为邻工添加技能
     * @param userId
     * @param tagIds
     * @return
     */
    @PostMapping("/skill/append")
    R<Boolean> appendSkillById(@RequestParam Long userId, @RequestBody Set<Long> tagIds);

    /**
     * 批量查询技能标签
     * @param tagIds
     * @return
     */
    @GetMapping("/skill/listTag")
    R<List<TagVo>> getSkillTags(@RequestParam List<Long> tagIds);

    /**
     * 根据workerId查询技能列表
     * @param userId
     * @return
     */
    @GetMapping("/skill/listTagByIdList")
    R<List<TagListVo>> getSkillTagsByIdList(@RequestParam List<Long> userId);


}
