package com.deeplove.neighborhelp.pricingService.controller;


import com.deeplove.neighborhelp.pricingService.service.IPricingService;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PricingController {
    @Resource
    private IPricingService pricingService;

    @GetMapping("/recommend-price")
    public R<Integer> getMinFeeByCityCode(int cityCode){
        return R.ok(pricingService.getMinFeeByCityCode(cityCode));
    }



}
