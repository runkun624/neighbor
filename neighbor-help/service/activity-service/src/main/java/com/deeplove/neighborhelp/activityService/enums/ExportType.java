package com.deeplove.neighborhelp.activityService.enums;

import java.util.Arrays;

/**
 * @author 邹璞
 * @className ExportType
 * @description
 * @date 2025/4/1 下午7:03
 * @Version 1.0
 */
public enum ExportType {
	SUGGESTION("suggestion", new String[]{"提交人", "内容", "提交时间"}),
	SIG_APPLICANTS("sigApplicants", new String[]{"姓名"}),
	TOTAL("total", new String[]{"姓名", "账号身份", "报名/参与"});

	private final String type;
	private final String[] headers;

	ExportType(String type, String[] headers) {
		this.type = type;
		this.headers = headers;
	}

	public static String[] getHeaders(String type) {
		return Arrays.stream(values())
				.filter(e -> e.type.equals(type))
				.findFirst()
				.map(e -> e.headers)
				.orElse(new String[]{"未知类型"});
	}
}
