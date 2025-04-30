package com.deeplove.neighborhelp.divisionService.interfaces.feignClient;


import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.community.common.core.feign.FeignTokenInterceptor;
import com.deeplove.neighborhelp.divisionService.domain.vao.DivisionDto;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        contextId = "divisionService", value = ServiceNameConstants.DIVISION_SERVICE,
        configuration = FeignTokenInterceptor.class
)
public interface IDivisionRuleClient {

    /**
     * 执行分账（订单完成之后请求）
     *
     * @param divisionDto
     * @return
     */
    @PostMapping("/division")
    R<Boolean> division(@RequestBody DivisionDto divisionDto);
}
