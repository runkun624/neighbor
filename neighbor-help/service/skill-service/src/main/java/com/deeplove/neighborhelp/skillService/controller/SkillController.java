package com.deeplove.neighborhelp.skillService.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.DeleteSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillUpdateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.deeplove.neighborhelp.skillService.interfaces.IController.ISkillController;
import com.deeplove.neighborhelp.skillService.service.ISkillService;
import com.deeplove.neighborhelp.skillService.service.ITagService;
import com.ruoyi.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class SkillController implements ISkillController {

	private final ISkillService skillService;

	private final ITagService tagService;

    public R<List<SkillTag>> getSkillTags(Integer page, Integer size) {
        // TODO: 实现分页查询逻辑
	    List<SkillTag> list = new ArrayList<>();
        return R.ok(list);
    }

	@Override
	public R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(Integer page, Integer size, Long workerId) {
		return skillService.getWorkerSkillsList(new Page<>(page, size), workerId);
	}

	@Override
	public R<Void> updateWorkerSkill(Long skillId, SkillUpdateDTO request) {
		return skillService.updateWorkerSkill(skillId, request);
	}

	@Override
	public R<Void> createWorkerSkill(SkillCreateDTO request) {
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
}