package com.deeplove.neighborhelp.skillService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.skillService.domain.po.WorkerSkillSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;


/**
 * @author 邹璞
 * @className WorkScheduleMapper
 * @description
 * @date 2025/4/2 下午10:09
 * @Version 1.0
 */
@Mapper
public interface WorkerSkillScheduleMapper extends BaseMapper<WorkerSkillSchedule> {

	boolean insertBatch(@Param("list")List<WorkerSkillSchedule> list);

}
