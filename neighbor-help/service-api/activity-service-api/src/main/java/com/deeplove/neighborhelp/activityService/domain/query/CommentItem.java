package com.deeplove.neighborhelp.activityService.domain.query;

/**
 * @author 邹璞
 * @className CommentItem
 * @description
 * @date 2025/3/27 下午4:32
 * @Version 1.0
 */

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentItem {
	/**
	 * 用户ID
	 */
	@JsonFormat(shape = JsonFormat.Shape.STRING)
	private Long userId;

	/**
	 * 用户昵称
	 */
	private String userName;

	/**
	 * 评价内容
	 */
	private String suggestion;

	/**
	 * 用户头像URL
	 */
	private String avatar;

	/**
	 * 评价时间（格式：yyyy-MM-dd HH:mm:ss）
	 */
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;
}
