package com.deeplove.neighborhelp.activityService.domain.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.List;


/**
 * @author 邹璞
 * @className Report
 * @description
 * @date 2025/3/26 下午11:25
 * @Version 1.0
 */

@Data
public class ReportItem {
	@JsonFormat(shape = JsonFormat.Shape.STRING)
	private Long activityId;
	private String description;
	private String recordTime;
    //简报类型，activity_detail为简报详情, activity_activist为积极分子风采
	private String type;
	private List<String> attachmentUrls; // 合并后的附件 URL 列表
}
