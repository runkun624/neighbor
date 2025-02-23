package cn.mcug.communityProject.utils;

import org.springframework.beans.BeanUtils;

@FunctionalInterface
public interface VOConverter<VO, DO> {
    VO convert(DO dObj);

    static <VO, DO> VOConverter<VO, DO> of(Class<VO> voClass){
        return dObj -> {
            VO vo = BeanUtils.instantiateClass(voClass);
            BeanUtils.copyProperties(dObj, vo);
            return vo;
        };
    }
}
