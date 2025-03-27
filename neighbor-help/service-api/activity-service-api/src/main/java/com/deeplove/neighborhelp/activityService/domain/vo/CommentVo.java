package com.deeplove.neighborhelp.activityService.domain.vo;

import com.deeplove.neighborhelp.activityService.domain.query.CommentItem;
import lombok.Data;

import java.util.List;

/**
 * @author 邹璞
 * @className CommentVo
 * @description
 * @date 2025/3/27 下午4:27
 * @Version 1.0
 */
@Data
public class CommentVo {

	/**
	 * 参与评价率
	 */
	private Double reviewRate;

	/**
	 * 好评率（
	 */
	private Double positiveRating;

	/**
	 * 总评价数量
	 */
	private Integer total;

	/**
	 * 评价明细列表
	 */
	private List<CommentItem> list;


}
