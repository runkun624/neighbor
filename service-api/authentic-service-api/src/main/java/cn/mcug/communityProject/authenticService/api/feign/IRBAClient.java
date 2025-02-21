package cn.mcug.communityProject.authenticService.api.feign;

import cn.mcug.communityProject.authenticService.api.IController.IRBAController;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(
        name = "authentic-service",
        fallback = IRBAClientFallBack.class
)
public interface IRBAClient extends IRBAController {
}
