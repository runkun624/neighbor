package com.deeplove.neighborhelp.activityService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.domain.vo.SuggestionVo;
import com.deeplove.neighborhelp.activityService.domain.vo.UserStatusForActivityVo;
import com.deeplove.neighborhelp.activityService.enums.ExportType;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.service.IDownloadService;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayOutputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.Collections;
import java.util.function.Function;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author 邹璞
 * @className DownloadServiceImpl
 * @description
 * @date 2025/3/28 上午1:21
 * @Version 1.0
 */
@Service
public class DownloadServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IDownloadService {
	@Autowired
	private ActivityUserMapper activityUserMapper;

	@Override
	public byte[] generateExcelFile(Long activityId, String type) throws IOException {
		try (Workbook workbook = new XSSFWorkbook()) {  // 创建 Excel 工作簿（.xlsx 格式）
			// 1.根据类型获取数据
			List<?> dataList = switch (type) {
				case "suggestion" -> fetchSuggestionData(activityId);
				case "sigApplicants" -> fetchSigData(activityId, "all");
				case "sigWorkers" -> fetchSigData(activityId, UserRoleEnum.WORKER.getValue());
				case "sigEnterprises" -> fetchSigData(activityId, UserRoleEnum.ORGANIZATION.getValue());
				case "attApplicants" -> fetchAttData(activityId, "all");
				case "attWorkers" -> fetchAttData(activityId, UserRoleEnum.WORKER.getValue());
				case "attEnterprises" -> fetchAttData(activityId, UserRoleEnum.ORGANIZATION.getValue());
				case "total" -> fetchTotalData(activityId);
				default -> throw new IllegalArgumentException("无效的下载类型: " + type);
			};
			if (dataList == null || dataList.isEmpty()) {
				return null;  // 或返回空文件提示
			}
			//TODO 生成excel文件
			//2. 创建 Sheet 并生成表头和数据行
			Sheet sheet = workbook.createSheet(type + "数据");
			generateSheetContent(sheet, type, dataList);
			// 3. 将 Workbook 写入字节数组
			try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
				workbook.write(outputStream);
				return outputStream.toByteArray();
			}
		} catch (Exception e) {
			throw new RuntimeException("生成 Excel 失败: " + e.getMessage(), e);
		}
	}

	/**
	 * 生成表头，并填充数据
	 * @param sheet
	 * @param type
	 * @param dataList
	 */
	private void generateSheetContent(Sheet sheet, String type, List<?> dataList) {
		String[] headers = ExportType.getHeaders(type);
		// 创建表头行
		Row headerRow = sheet.createRow(0);
		for (int i = 0; i < headers.length; i++) {
			Cell cell = headerRow.createCell(i);
			cell.setCellValue(headers[i]);
		}
		// 填充数据
		for (int i = 0; i < dataList.size(); i++) {
			Row dataRow = sheet.createRow(i + 1);
			Object data = dataList.get(i);
			if (data instanceof SuggestionVo suggestion) {
				dataRow.createCell(0).setCellValue(suggestion.getUserName());
				dataRow.createCell(1).setCellValue(suggestion.getSuggestion());
				dataRow.createCell(2).setCellValue(suggestion.getCreateTime().toString());
			} else if (data instanceof UserStatusForActivityVo userVo) {
				dataRow.createCell(0).setCellValue(userVo.getUserName());
				if ("total".equals(type)) {
					//dataRow.createCell(1).setCellValue(userVo.getUserRole()); // 需补充字段
					dataRow.createCell(2).setCellValue(userVo.getUserStatus());
				}
			}
		}
		// 自动调整列宽
		for (int i = 0; i < headers.length; i++) {
			sheet.autoSizeColumn(i);
		}
	}

	/**
	 * 下载所有报名的人员名单
	 * @param activityId
	 * @return
	 */
	private List<UserStatusForActivityVo> fetchTotalData(Long activityId) {
		List<ActivityUser> activityUsers = activityUserMapper.selectList(
				new LambdaQueryWrapper<ActivityUser>()
						.eq(ActivityUser::getActivityId, activityId)
		);
		return convertToVoList(activityUsers, entity -> convertUserStatus(entity.getUserStatus()));
	}

	/**
	 * 根据身份下载参与（已签到）的人员名单
	 * @param activityId
	 * @param type
	 * @return
	 */
	private List<?> fetchAttData(Long activityId, String type) {
		LambdaQueryWrapper<ActivityUser> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(ActivityUser::getActivityId, activityId)
				.eq(ActivityUser::getUserStatus, UserPartStatus.CHECKED_IN.getValue());
		if (!"all".equalsIgnoreCase(type)) {
			wrapper.eq(ActivityUser::getRoleName, type);
		}
		List<ActivityUser> activityUsers = activityUserMapper.selectList(wrapper);
		return convertToVoList(activityUsers, entity -> convertUserStatus(entity.getUserStatus()));
	}

	/**
	 * 根据身份下载报名的人员名单
	 * @param activityId
	 * @param type
	 * @return
	 */
	private List<?> fetchSigData(Long activityId, String type) {
		LambdaQueryWrapper<ActivityUser> wrapper = Wrappers.lambdaQuery();
		wrapper.eq(ActivityUser::getActivityId, activityId);
		if (!"all".equalsIgnoreCase(type)) {
			wrapper.eq(ActivityUser::getRoleName, type);
		}
		List<ActivityUser> activityUsers = activityUserMapper.selectList(wrapper);
		return convertToVoList(activityUsers, entity -> convertUserStatus(entity.getUserStatus()));
	}

	/**
	 * 下载建议信息
	 * @param activityId
	 * @return
	 */
	private List<SuggestionVo> fetchSuggestionData(Long activityId) {
		// 查询基础数据
		List<ActivityUser> activityUsers = activityUserMapper.selectList(
				new LambdaQueryWrapper<ActivityUser>()
						.eq(ActivityUser::getActivityId, activityId)
						.select(
								ActivityUser::getUserId,
								ActivityUser::getSuggestion,
								ActivityUser::getCreateTime
						)
		);
		// 提取用户ID并获取实名信息
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);

		// 转换为 SuggestionVo
		return activityUsers.stream()
				.map(entity -> new SuggestionVo(
						userRealnameMap.getOrDefault(entity.getUserId(), "未知用户"),
						entity.getSuggestion(),
						entity.getCreateTime()
				))
				.collect(Collectors.toList());
	}

	/**
	 * 调用用户模块获取用户姓名
	 * @param userIds
	 * @return
	 */
	private Map<Long, String> getUserRealnameMap(Set<Long> userIds) {
		if (userIds.isEmpty()) {
			return Collections.emptyMap();
		}
		//TODO user-service模块或ruoyi-api-system模块没有提供批量查询用户名的接口
		try {
			// 模拟远程调用（伪代码）
			// return userServiceClient.batchGetRealnames(userIds);
			return userIds.stream()
					.collect(Collectors.toMap(id -> id, id -> "模拟用户_" + id));
		} catch (Exception e) {
			log.warn("获取用户实名信息失败，返回空映射");
			return Collections.emptyMap();
		}
	}

	/**
	 * 填充用户参与状态
	 * @param userStatus
	 * @return
	 */
	private String convertUserStatus(String userStatus) {
		if (userStatus == null) return "未知状态";
		// 假设 user_status 的可能值为 "registered"（已报名）和 "checked_in"（已签到）
		// 根据传入的参数动态匹配（或直接定义常量）
		if (UserPartStatus.REGISTERED.getValue().equals(userStatus)) {
			return "已报名";
		} else if (UserPartStatus.CHECKED_IN.getValue().equals(userStatus)) {
			return "已签到";
		} else {
			return "未知状态";
		}
	}

	/**
	 * 复用查询逻辑
	 * @param activityUsers
	 * @param statusConverter
	 * @return
	 */
	private List<UserStatusForActivityVo> convertToVoList(
			List<ActivityUser> activityUsers,
			Function<ActivityUser, String> statusConverter
	) {
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);

		return activityUsers.stream()
				.map(entity -> {
					UserStatusForActivityVo vo = new UserStatusForActivityVo();
					vo.setUserId(entity.getUserId());
					vo.setUserName(userRealnameMap.getOrDefault(entity.getUserId(), "未知用户"));
					vo.setUserStatus(statusConverter.apply(entity));
					return vo;
				})
				.collect(Collectors.toList());
	}
}

