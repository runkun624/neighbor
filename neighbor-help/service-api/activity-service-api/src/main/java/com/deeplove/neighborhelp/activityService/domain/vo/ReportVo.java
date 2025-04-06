package com.deeplove.neighborhelp.activityService.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className ReportVo
 * @description
 * @date 2025/3/27 下午2:55
 * @Version 1.0
 */
@Data
public class ReportVo {
	private String type;
	private String description;
	private String recordTime;
	private List<String> attachmentUrls;
}
