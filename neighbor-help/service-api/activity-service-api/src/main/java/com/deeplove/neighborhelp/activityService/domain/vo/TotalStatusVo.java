package com.deeplove.neighborhelp.activityService.domain.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.poi.ss.usermodel.Row;

/**
 * @author 邹璞
 * @className TotalStatusVo
 * @description
 * @date 2025/4/2 上午1:37
 * @Version 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TotalStatusVo extends BaseExportVo{
	private String checkInStatus;       // 签到状态（如 "已签到"）

	public TotalStatusVo(String userName,  String checkInStatus) {
		this.userName = userName;
		this.checkInStatus = checkInStatus;
	}

	@Override
	public void fillRow(Row row) {

	}
}
