package com.deeplove.neighborhelp.skillService.controller;

import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.DeleteSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillDetailDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillIdDTO;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.deeplove.neighborhelp.skillService.interfaces.IController.ISkillController;
import com.deeplove.neighborhelp.skillService.service.ISkillService;
import com.deeplove.neighborhelp.skillService.service.ITagService;
import com.ruoyi.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
public class SkillController implements ISkillController {

	private final ISkillService skillService;

	private final ITagService tagService;

    public R<PageResult<TagVo>> getSkillTags() {
        return R.ok(skillService.getSkillTags());
    }

	@Override
	public R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(Integer page, Integer size, String workerIdStr) {
		return skillService.getWorkerSkillsList(page,size,workerIdStr);
	}

	@Override
	public R<Void> updateWorkerSkill(Long skillId, SkillDetailDTO request) {
		return skillService.updateWorkerSkill(skillId, request);
	}

	@Override
	public R<Void> createWorkerSkill(SkillDetailDTO request) {
		return skillService.createWorkerSkill(request);
	}

	@Override
	public R<Void> deleteWorkerSkill(Long skillId) {
		return skillService.deleteWorkerSkill(skillId);
	}

	@Override
	public R<Void> createSkillTag(CreateSkillTagDTO request) {
		return tagService.createSkillTag(request);
	}

	@Override
	public R<Void> deleteSkillTags(DeleteSkillTagDTO request) {
		return tagService.deleteSkillTags(request);
	}

	@Override
	public R<WorkerSkillDetailVo> getWorkerSkillDetailBySkillId(SkillIdDTO skillIdDto) {
		Long skillId = skillIdDto.getSkillId();
		return skillService.getWorkerSkillDetailBySkillId(skillId);
	}
}