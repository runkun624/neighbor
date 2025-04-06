package com.deeplove.neighborhelp.activityService.Strategy;

import com.deeplove.neighborhelp.activityService.domain.vo.BaseExportVo;
import org.apache.poi.ss.usermodel.Row;

/**
 * @author 邹璞
 * @className Strategy
 * @description
 * @date 2025/4/2 上午1:09
 * @Version 1.0
 */
public interface ExportStrategy {
	String[] getHeaders();
	void fillRow(Row row, BaseExportVo data);
}
