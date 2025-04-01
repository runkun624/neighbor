package com.deeplove.neighborhelp.activityService.Strategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author 邹璞
 * @className ExportStrategyFactory
 * @description
 * @date 2025/4/2 上午1:11
 * @Version 1.0
 */
@Component
public class ExportStrategyFactory {
	private final Map<String, ExportStrategy> strategyMap = new HashMap<>();

	@Autowired
	public ExportStrategyFactory(List<ExportStrategy> strategies) {
		strategies.forEach(strategy -> {
			if (strategy instanceof CommonUserStrategy) {
				// 手动映射所有共享该策略的类型
				strategyMap.put("sigApplicants", strategy);
				strategyMap.put("sigWorkers", strategy);
				strategyMap.put("sigEnterprises", strategy);
				strategyMap.put("attApplicants", strategy);
				strategyMap.put("attWorkers", strategy);
				strategyMap.put("attEnterprises", strategy);
			} else if (strategy instanceof SuggestionStrategy) {
				strategyMap.put("suggestion", strategy);
			} else if (strategy instanceof TotalStrategy) {
				strategyMap.put("total", strategy);
			}
		});
	}
	private String resolveTypeFromStrategy(ExportStrategy strategy) {
		String className = strategy.getClass().getSimpleName();
		return className.replace("Strategy", "").toLowerCase();
	}
	public ExportStrategy getStrategy(String type) {
		return Optional.ofNullable(strategyMap.get(type))
				.orElseThrow(() -> new IllegalArgumentException("无效的下载类型: " + type));
	}
}
