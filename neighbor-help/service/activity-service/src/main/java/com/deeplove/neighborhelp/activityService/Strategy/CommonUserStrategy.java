package com.deeplove.neighborhelp.activityService.Strategy;

import com.deeplove.neighborhelp.activityService.domain.vo.BaseExportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.UserStatusForActivityVo;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.stereotype.Component;

/**
 * @author 邹璞
 * @className CommonUserStrategy
 * @description
 * @date 2025/4/2 上午1:24
 * @Version 1.0
 */
@Component
public class CommonUserStrategy implements ExportStrategy{
	@Override
	public String[] getHeaders() {
		return new String[]{"姓名"};
	}

	@Override
	public void fillRow(Row row, BaseExportVo data) {
		if (!(data instanceof UserStatusForActivityVo userVo)) {
			throw new IllegalArgumentException("数据类型不匹配，预期 UserStatusForActivityVo");
		}
		row.createCell(0).setCellValue(userVo.getUserName());
	}
}
