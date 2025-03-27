package com.deeplove.community.common.core.utils;

import org.springframework.beans.BeanUtils;

@FunctionalInterface
public interface GenericConverter<VO, DO> {
    VO convert(DO dObj);

    /**
     * do对象到VO对象的转变，将do的属性copy到Vo
     * @param voClass
     * @return
     * @param <VO>
     * @param <DO>
     */
    static <VO, DO> GenericConverter<VO, DO> of(Class<VO> voClass){
        return dObj -> {
            VO vo = BeanUtils.instantiateClass(voClass);
            BeanUtils.copyProperties(dObj, vo);
            return vo;
        };
    }
}
