package com.deeplove.neighborhelp.skillService.strategy.schedule;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.skillService.exceptionhandle.SkillOperateFailException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author 邹璞
 * @className ScheduleOperationContext
 * @description
 * @date 2025/4/3 下午8:01
 * @Version 1.0
 */
@Service
public class ScheduleOperationContext {
	private final Map<String, ScheduleAction> strategyMap = new ConcurrentHashMap<>();

	@Autowired
	public ScheduleOperationContext(
			AddAction addStrategy,
			UpdateAction updateStrategy,
			DeleteAction deleteStrategy
	) {
		strategyMap.put("ADD", addStrategy);
		strategyMap.put("UPDATE", updateStrategy);
		strategyMap.put("DELETE", deleteStrategy);
	}

	public ScheduleAction getStrategy(String action) {
		return Optional.ofNullable(strategyMap.get(action.toUpperCase()))
				.orElseThrow(() ->  new SkillOperateFailException(ApiResponse.SYSTEM_ERROR));
	}
}
