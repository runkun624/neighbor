package com.deeplove.neighborhelp.skillService.domain.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author 邹璞
 * @className PageResult
 * @description
 * @date 2025/4/2 下午8:48
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResult<T> {
	private Long total;

	private List<T> records;
}
