package com.deeplove.neighborhelp.activityService.domain.query;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className Report
 * @description
 * @date 2025/3/26 下午11:25
 * @Version 1.0
 */

@Data
public class ReportItem {
	private Long activityId;

	private String description;

	private String recordTime;
//简报类型，activity_detail为简报详情, activity_activist为积极分子风采
	private String type;
	private List<String> attachmentUrls; // 合并后的附件 URL 列表


}
