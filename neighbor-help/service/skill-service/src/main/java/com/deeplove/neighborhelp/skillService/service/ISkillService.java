package com.deeplove.neighborhelp.skillService.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillUpdateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.ruoyi.common.core.domain.R;

/**
 * @author 邹璞
 * @className ISkillService
 * @description
 * @date 2025/4/2 下午9:14
 * @Version 1.0
 */

public interface ISkillService extends IService<WorkerSkillDetail> {

	R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(Integer page, Integer size, Long workerId);

	R<Void> updateWorkerSkill(Long skillId, SkillUpdateDTO request);

	R<Void> createWorkerSkill(SkillCreateDTO request);

	R<Void> deleteWorkerSkill(Long skillId);


	PageResult<TagVo> getSkillTags();


	R<WorkerSkillDetailVo> getWorkerSkillDetailBySkillId(Long skillId);
}
