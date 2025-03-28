package com.deeplove.neighborhelp.activityService.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.service.IDownloadService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author 邹璞
 * @className DownloadServiceImpl
 * @description
 * @date 2025/3/28 上午1:21
 * @Version 1.0
 */
@Service
public class DownloadServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IDownloadService {

	@Override
	public byte[] generateExcelFile(Long activityId, String type) {
		// 根据类型获取数据
		List<?> dataList;
		switch (type) {
			case "suggestion":
				//dataList = fetchSuggestionData(activityId);
				break;
			case "sigApplicants":
				dataList = fetchSigData(activityId, "Applicants", null);
				break;
			case "sigWorkers":
				dataList = fetchSigData(activityId, "Workers", null);
				break;
			case "sigEnterprises":
				dataList = fetchSigData(activityId, "Enterprises", null);
				break;
			case "attApplicants":
				dataList = fetchAttData(activityId, "Applicants", null);
				break;
			case "attWorkers":
				dataList = fetchAttData(activityId, "Workers", null);
				break;
			case "attEnterprises":
				dataList = fetchAttData(activityId, "Enterprises", null);
				break;
			case "total":
				dataList = fetchTotalData(activityId, "已报名", "已签到");
				break;
			default:
				throw new IllegalArgumentException("无效的下载类型: " + type);
		}

		return null;
	}

	private List<?> fetchTotalData(Long activityId, String 已报名, String 已签到) {
		return null;
	}

	private List<?> fetchAttData(Long activityId, String applicants, Object o) {
		return null;
	}

	private List<?> fetchSigData(Long activityId, String applicants, Object o) {
		return null;
	}

	//使用LambdaQueryWrapper的查询示例
//	private List<SuggestionVO> fetchSuggestionData(Long activityId) {
//		return activityUserMapper.selectList(
//				new LambdaQueryWrapper<ActivityUser>()
//						.eq(ActivityUser::getActivityId, activityId)
//						.select(ActivityUser::getRealname, ActivityUser::getComment, ActivityUser::getSuggestion)
//		).stream().map(entity ->
//				new SuggestionVO(entity.getRealname(), entity.getComment(), entity.getSuggestion())
//		).collect(Collectors.toList());
//	}
}

