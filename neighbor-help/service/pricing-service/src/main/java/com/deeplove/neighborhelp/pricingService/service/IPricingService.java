package com.deeplove.neighborhelp.pricingService.service;

import org.springframework.stereotype.Service;


public interface IPricingService{


    Integer getMinFeeByCityCode(int cityCode);
}
