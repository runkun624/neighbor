package com.deeplove.neighborhelp.activityService.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author 邹璞
 * @className SuggestionVo
 * @description
 * @date 2025/3/29 上午11:20
 * @Version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuggestionVo {
	private String suggestion;
	private String userName;
	@JsonFormat(pattern = "yyyy-MM-ddTHH:mm:ss")
	private LocalDateTime createTime;


}
