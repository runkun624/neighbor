package com.deeplove.neighborhelp.pricingService.controller;


import com.deeplove.neighborhelp.pricing.serivce.api.domain.PriceSetting;
import com.deeplove.neighborhelp.pricing.serivce.api.vo.PricingRequestVo;
import com.deeplove.neighborhelp.pricingService.service.IPricingService;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PricingController {
    @Resource
    private IPricingService pricingService;
    /**
     *获取当地最低薪酬
     * @param cityCode 城市代码，用于标识要查询的城市
     * @return 包含最低费用的响应对象，成功时返回最低费用，失败时返回错误信息
     */
    @GetMapping("/recommend-price")
    public R<Integer> getMinFeeByCityCode(int cityCode){
        return R.ok(pricingService.getMinFeeByCityCode(cityCode));
    }

    /**
     *获取指定geohash和技能id的成交价均值
     * @param pricingRequestVo 定价请求对象，包含地理哈希和标签等信息
     * @return 包含推荐价格的响应对象，成功时返回推荐价格，失败时返回错误信息
     */
    @PostMapping("recommend-price/bytag")
    public R<Long> getPriceByGeohashAndTag(PricingRequestVo pricingRequestVo){
        return R.ok(pricingService.getPriceByGeohashAndTag(pricingRequestVo));
    }

    /**
     * 获取所有价格设置信息
     *
     * @return 包含所有价格设置信息的响应对象，成功时返回所有价格设置信息列表，失败时返回错误信息
     */
    @GetMapping("recommend-price/all")
    public R<List<PriceSetting>> getAllPriceSettings(){
        return R.ok(pricingService.getAllPriceSettings());
    }

    /**
     * 添加新的价格设置信息
     *
     * @param priceSetting 价格设置对象，包含要添加的价格设置详细信息
     * @return 操作结果的响应对象，成功时返回空响应，失败时返回错误信息
     */
    @PostMapping("recommend-price/add")
    public R<Void> addPriceSetting(PriceSetting priceSetting){
        pricingService.addPriceSetting(priceSetting);
        return R.ok();
    }


    /**
     * 更新指定城市代码的价格设置信息
     *
     * @param priceSetting 价格设置对象，包含要更新的城市代码和最低费用信息
     * @return 操作结果的响应对象，成功时返回空响应，失败时返回错误信息
     */
    @PutMapping("recommend-price/update")
    public R<Void> updatePriceSetting(PriceSetting priceSetting){
        pricingService.updatePriceSettingByCityCode(priceSetting.getCityCode(), priceSetting.getMinFee());
        return R.ok();
    }

    /**
     * 更新指定城市代码的价格设置信息
     *
     * @param priceSetting 价格设置对象，包含要更新的城市代码和最低费用信息
     * @return 操作结果的响应对象，成功时返回空响应，失败时返回错误信息
     */
    @DeleteMapping("recommend-price/delete")
    public R<Void> deletePriceSetting(PriceSetting priceSetting){
        pricingService.deletePriceSettingByCityCode(priceSetting.getCityCode());
        return R.ok();
    }

}


