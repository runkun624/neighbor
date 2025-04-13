package com.deeplove.neighborhelp.skillService.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillDetail;
import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.ruoyi.common.core.domain.R;
import java.util.List;
import java.util.Set;

/**
 * @author 邹璞
 * @className IWorkerskillservice
 * @description
 * @date 2025/4/2 下午7:41
 * @Version 1.0
 */
public interface IWorkerSkillService extends IService<WorkerSkillDetail> {
	R<List<TagVo>> getSkillsByUserId(Long userId);

	R<Boolean> appendSkillById(Long userId, Set<Long> tagIds) ;

	R<List<TagVo>> getSkillTags(List<Long> tagIds);

	R<List<TagListVo>> getSkillTagsByIdList(List<Long> userId);
}
