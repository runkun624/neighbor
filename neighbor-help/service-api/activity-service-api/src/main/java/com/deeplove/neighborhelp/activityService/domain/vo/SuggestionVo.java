package com.deeplove.neighborhelp.activityService.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.Row;

import java.time.LocalDateTime;

/**
 * @author 邹璞
 * @className SuggestionVo
 * @description
 * @date 2025/3/29 上午11:20
 * @Version 1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuggestionVo extends BaseExportVo{
	private String suggestion;
	@JsonFormat(pattern = "yyyy-MM-ddTHH:mm:ss")
	private LocalDateTime createTime;
	// 构造方法
	public SuggestionVo(String userName, String suggestion, LocalDateTime createTime) {
		this.userName = userName; // 继承自父类
		this.suggestion = suggestion;
		this.createTime = createTime;
	}

	// 实现抽象方法
	@Override
	public void fillRow(Row row) {
		row.createCell(0).setCellValue(this.userName);
		row.createCell(1).setCellValue(this.suggestion);
		row.createCell(2).setCellValue(this.createTime.toString());
	}
}
