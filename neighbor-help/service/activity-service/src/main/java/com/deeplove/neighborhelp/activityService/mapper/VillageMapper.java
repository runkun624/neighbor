package com.deeplove.neighborhelp.activityService.mapper;

import com.deeplove.neighborhelp.activityService.domain.po.Village;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.activityService.domain.vo.VillageLocationVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 社区/村 Mapper 接口
 * </p>
 *
 * @author 邹璞
 * @since 2025-04-15
 */
public interface VillageMapper extends BaseMapper<Village> {
	@Select("SELECT code AS villageCode,name AS villageName FROM village WHERE code = #{code}")
	VillageLocationVo selectNameByCode(@Param("code") String code);
}
