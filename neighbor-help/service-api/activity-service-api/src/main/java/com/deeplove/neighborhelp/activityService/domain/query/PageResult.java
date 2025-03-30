package com.deeplove.neighborhelp.activityService.domain.query;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author 邹璞
 * @className PageResult
 * @description
 * @date 2025/3/30 下午2:22
 * @Version 1.0
 */
@Data
@AllArgsConstructor
public class PageResult<T> {
	private Integer total;     // 总记录数
	private Integer page;      // 当前页码
	private Integer pageSize;  // 每页大小
	private T data;           // 分页数据
}
