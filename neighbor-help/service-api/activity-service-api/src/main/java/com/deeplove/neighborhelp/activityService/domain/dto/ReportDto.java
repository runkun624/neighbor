package com.deeplove.neighborhelp.activityService.domain.dto;

import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className ReportDto
 * @description
 * @date 2025/3/27 下午2:58
 * @Version 1.0
 */
@Data
public class ReportDto {
	private String type;
	private String description;
	private Integer total;
	private List<String> attachmentUrls;
}
