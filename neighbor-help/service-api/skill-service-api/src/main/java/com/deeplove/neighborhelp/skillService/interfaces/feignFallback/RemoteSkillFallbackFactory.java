package com.deeplove.neighborhelp.skillService.interfaces.feignFallback;

import com.deeplove.neighborhelp.skillService.domain.dto.SkillCreateDTO;
import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.domain.vo.WorkerSkillSimpleVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Author wangxinran1
 * @Date 2025/3/31 20:23
 **/
@Component
public class RemoteSkillFallbackFactory implements FallbackFactory<RemoteSkillService> {
    @Override
    public RemoteSkillService create(Throwable cause) {
        return new RemoteSkillService() {
            @Override
            public R<List<WorkerSkillSimpleVo>> getSkillsByUserId(Long userId) {
                return R.fail("服务不可用，请稍后重试");
            }
            @Override
            public R<Boolean> appendSkillById(Long userId, List<SkillCreateDTO> skills) {
                return R.fail("服务不可用，请稍后重试");
            }

            @Override
            public R<List<TagVo>> getSkillTags(List<Long> tagIds) {
                return R.fail("服务不可用，请稍后重试");
            }
        };
    }
}
