package com.deeplove.neighborhelp.skillService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.DeleteSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.ruoyi.common.core.domain.R;

/**
 * @author 邹璞
 * @className ITagService
 * @description
 * @date 2025/4/5 上午10:34
 * @Version 1.0
 */
public interface ITagService extends IService<SkillTag> {
	R<Void> createSkillTag(CreateSkillTagDTO request);

	R<Void> deleteSkillTags(DeleteSkillTagDTO request);
}
