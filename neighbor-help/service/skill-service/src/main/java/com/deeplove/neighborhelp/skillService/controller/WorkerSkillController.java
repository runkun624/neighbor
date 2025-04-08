package com.deeplove.neighborhelp.skillService.controller;

import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillSimpleVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.deeplove.neighborhelp.skillService.service.IWorkerSkillService;
import com.ruoyi.common.core.domain.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

/**
 * @author 邹璞
 * @className WorkSkillController
 * @description
 * @date 2025/4/2 下午7:40
 * @Version 1.0
 */
@RestController
public class WorkerSkillController implements RemoteSkillService {
	@Autowired
	private IWorkerSkillService workerSkillService;

	@GetMapping("/skills/userid")
	public R<List<WorkerSkillSimpleVo>> getSkillsByUserId(@RequestParam Long userId) {
		return workerSkillService.getSkillsByUserId(userId);
	}

	@PostMapping("/skills/append")
	public R<Boolean> appendSkillById(@RequestParam Long userId, @RequestParam List<SkillCreateDTO> skills) {
		return workerSkillService.appendSkillById(userId, skills);
	}

	@Override
	public R<List<SkillTag>> getSkillTags(int page, int size) {
		return null;
	}
}
