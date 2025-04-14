package com.deeplove.neighborhelp.skillService.interfaces.IController;

import com.deeplove.neighborhelp.skillService.domain.dto.CreateSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.DeleteSkillTagDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillUpdateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.query.PageResult;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillDetailVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author 邹璞
 * @className ISkillController
 * @description
 * @date 2025/4/2 下午7:29
 * @Version 1.0
 */
@RestController
@RequestMapping()
public interface ISkillController {
	/**
	 * 获取技能标签列表
	 * 接口测试结束
	 * @return
	 */
	@GetMapping("/skill/tag")
	R<PageResult<TagVo>> getSkillTags();

	/**
	 * 获取邻工技能列表
	 * 接口测试结束
	 * @param page
	 * @param size
	 * @param workerId
	 * @return
	 */
	@GetMapping("/skill")
	R<PageResult<WorkerSkillDetailVo>> getWorkerSkillsList(
			@RequestParam(value = "page", defaultValue = "1") Integer page,
			@RequestParam(value = "size", defaultValue = "10") Integer size,
			@RequestParam(value = "workerId", required = false) Long workerId);

	/**
	 * 邻工修改技能
	 * 接口测试结束
	 * @param skillId
	 * @param request
	 * @return
	 */
	@PutMapping("/skill/{id}")
	R<Void> updateWorkerSkill(@PathVariable("id") Long skillId, @RequestBody SkillUpdateDTO request);

	/**
	 * 邻工新增技能
	 * 接口测试结束
	 * @param request
	 * @return
	 */
	@PostMapping("/skill")
	R<Void> createWorkerSkill(@RequestBody SkillCreateDTO request);

	/**
	 * 邻工删除技能
	 * 接口测试结束
	 * @param skillId
	 * @return
	 */
	@DeleteMapping("/skill/{id}")
	R<Void> deleteWorkerSkill(@PathVariable("id") Long skillId);

	/**
	 * 管理员新增技能标签（支持批量添加）
	 * 接口测试结束
	 * @param request
	 * @return
	 */
	@PostMapping("/skill/tag")
	R<Void> createSkillTag(@RequestBody CreateSkillTagDTO request);
	/**
	 * 管理员批量删除技能标签
	 * 接口测试结束
	 * @param request 包含标签ID列表的请求体
	 * @return 操作结果
	 */
	@DeleteMapping("/skill/tag")
	R<Void> deleteSkillTags(@RequestBody DeleteSkillTagDTO request);

	/**
	 * 根据技能id获取技能详情
	 * @param skillId
	 * @return
	 */
	@PostMapping("/skill/detail")
	R<WorkerSkillDetailVo> getWorkerSkillDetailBySkillId(@RequestParam("skillId") Long skillId);

}
