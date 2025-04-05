package com.deeplove.neighborhelp.fileService.infrastructure.feignClient;

import com.deeplove.neighborhelp.fileService.infrastructure.feignFallback.IFileContollerFallBack;
import com.deeplove.neighborhelp.fileService.interfaces.IController.IFileController;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import feign.form.spring.SpringFormEncoder;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@FeignClient(
        contextId = "RemoteFileService",value = ServiceNameConstants.FILE_SERVICE,
        fallback = IFileContollerFallBack.class,
        configuration = FileServiceFeignConfig.class
)
public interface IFileClient extends IFileController {
}
@Configuration
class FileServiceFeignConfig {
    @Bean
    public SpringFormEncoder springFormEncoder() {
        return new SpringFormEncoder();
    }
}