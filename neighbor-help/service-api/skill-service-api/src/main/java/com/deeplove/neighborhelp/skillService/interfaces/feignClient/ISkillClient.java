package com.deeplove.neighborhelp.skillService.interfaces.feignClient;

import com.deeplove.neighborhelp.skillService.domain.po.SkillTag;
import com.deeplove.neighborhelp.skillService.interfaces.feignFallback.RemoteSkillFallbackFactory;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "skill-service", fallback = RemoteSkillFallbackFactory.class)
public interface ISkillClient {
    @GetMapping("/skill")
    R<List<SkillTag> > getSkillTags(@RequestParam("page") int page, @RequestParam("size") int size);
}
