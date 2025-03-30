package com.deeplove.neighborhelp.creditScoreService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.creditscore.service.api.model.Credit;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CreditMapper extends BaseMapper<Credit> {
}
