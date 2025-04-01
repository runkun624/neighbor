package com.deeplove.neighborhelp.activityService.Strategy;

import com.deeplove.neighborhelp.activityService.domain.vo.BaseExportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.TotalStatusVo;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

/**
 * @author 邹璞
 * @className TotalStrategy
 * @description
 * @date 2025/4/2 上午1:30
 * @Version 1.0
 */
@Component
public class TotalStrategy implements ExportStrategy{
	@Override
	public String[] getHeaders() {
		return new String[]{"姓名", "是否签到"}; // 示例表头，可根据需求调整
	}

	@Override
	public void fillRow(Row row, BaseExportVo data) {
		if (!(data instanceof TotalStatusVo totalVo)) {
			throw new IllegalArgumentException("数据类型不匹配，预期 TotalStatusVo");
		}
		row.createCell(0).setCellValue(totalVo.getUserName());
		row.createCell(2).setCellValue(totalVo.getCheckInStatus());
	}
}
