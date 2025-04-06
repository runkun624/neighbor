package com.deeplove.neighborhelp.activityService.domain.vo;

import lombok.Data;
import lombok.Getter;
import org.apache.poi.ss.usermodel.Row;

/**
 * @author 邹璞
 * @className BaseExportVo
 * @description
 * @date 2025/4/2 上午12:22
 * @Version 1.0
 */
@Data
public abstract class BaseExportVo {
	protected String userName;
	public abstract void fillRow(Row row);
}
