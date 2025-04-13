package com.deeplove.neighborhelp.skillService.domain.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author 邹璞
 * @className TagListVo
 * @description
 * @date 2025/4/13 18:50
 * @Version 1.0
 */
@Data
@Accessors(chain = true)
public class TagListVo {
	private Long userId;
	private List<TagVo> tags;
}
