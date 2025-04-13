package com.deeplove.neighborhelp.skillService.controller;

import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillSimpleVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.deeplove.neighborhelp.skillService.service.IWorkerSkillService;
import com.ruoyi.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Set;

/**
 * @author 邹璞
 * @className WorkSkillController
 * @description
 * @date 2025/4/2 下午7:40
 * @Version 1.0
 */
@RestController
@RequiredArgsConstructor
public class WorkerSkillController implements RemoteSkillService {

	private final IWorkerSkillService workerSkillService;

	//@GetMapping("/skills/userid")
	@Override
	public R<List<TagVo>> getSkillsByUserId(Long userId) {
		return workerSkillService.getSkillsByUserId(userId);
	}

	//@PostMapping("/skills/append")
	@Override
	public R<Boolean> appendSkillById(Long userId, Set<Long> tagIds) {
		return workerSkillService.appendSkillById(userId, tagIds);
	}

	@Override
	public R<List<TagVo>> getSkillTags(List<Long> tagIds) {
		return workerSkillService.getSkillTags(tagIds);
	}

	@Override
	public R<List<TagListVo>> getSkillTagsByIdList(List<Long> userId) {
		return workerSkillService.getSkillTagsByIdList(userId);
	}
	//@GetMapping("/skill/listTag")
//	@Override
//	public R<List<TagVo>> getSkillTags(List<Long> tagIds) {
//		return workerSkillService.getSkillTags(tagIds);
//	}
}
