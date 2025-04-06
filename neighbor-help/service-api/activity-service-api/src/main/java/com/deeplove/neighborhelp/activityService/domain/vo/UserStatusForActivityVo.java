package com.deeplove.neighborhelp.activityService.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.Row;

/**
 * @author 邹璞
 * @className UserStatusForActivityVo
 * @description
 * @date 2025/3/29 下午12:28
 * @Version 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserStatusForActivityVo extends BaseExportVo{
	//private Long userId;
	private String userStatus;
	// 构造方法
	public UserStatusForActivityVo(String userName, String userStatus) {
		this.userName = userName; // 继承自父类
		this.userStatus = userStatus;
	}
	// 实现抽象方法
	@Override
	public void fillRow(Row row) {
		row.createCell(0).setCellValue(this.userName);
		if (this.userStatus != null) {
			row.createCell(1).setCellValue(this.userStatus);
		}
	}
}
