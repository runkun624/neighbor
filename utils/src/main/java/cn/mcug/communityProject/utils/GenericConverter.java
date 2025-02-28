package cn.mcug.communityProject.utils;

import org.springframework.beans.BeanUtils;

@FunctionalInterface
public interface GenericConverter<VO, DO> {
    VO convert(DO dObj);

    static <VO, DO> GenericConverter<VO, DO> of(Class<VO> voClass){
        return dObj -> {
            VO vo = BeanUtils.instantiateClass(voClass);
            BeanUtils.copyProperties(dObj, vo);
            return vo;
        };
    }
}
