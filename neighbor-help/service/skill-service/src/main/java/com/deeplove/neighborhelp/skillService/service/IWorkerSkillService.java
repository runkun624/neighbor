package com.deeplove.neighborhelp.skillService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillSimpleVo;
import com.ruoyi.common.core.domain.R;
import java.util.List;

/**
 * @author 邹璞
 * @className IWorkerskillservice
 * @description
 * @date 2025/4/2 下午7:41
 * @Version 1.0
 */
public interface IWorkerSkillService extends IService<WorkerSkillDetail> {
	R<List<WorkerSkillSimpleVo>> getSkillsByUserId(Long userId);

	R<Boolean> appendSkillById(Long userId, List<SkillCreateDTO> skills) ;

	R<List<TagVo>> getSkillTags(List<Long> tagIds);
}
