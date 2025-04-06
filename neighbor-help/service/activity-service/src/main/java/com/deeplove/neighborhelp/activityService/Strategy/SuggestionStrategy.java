package com.deeplove.neighborhelp.activityService.Strategy;

import com.deeplove.neighborhelp.activityService.domain.vo.BaseExportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.SuggestionVo;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

/**
 * @author 邹璞
 * @className SuggestionStrategy
 * @description
 * @date 2025/4/2 上午1:10
 * @Version 1.0
 */
@Component
public class SuggestionStrategy implements ExportStrategy {
	@Override
	public String[] getHeaders() {
		return new String[]{"提交人", "内容", "提交时间"};
	}
	@Override
	public void fillRow(Row row, BaseExportVo data) {
		SuggestionVo suggestion = (SuggestionVo) data;
		row.createCell(0).setCellValue(suggestion.getUserName());
		row.createCell(1).setCellValue(suggestion.getSuggestion());
		row.createCell(2).setCellValue(suggestion.getCreateTime().toString());
	}
}
