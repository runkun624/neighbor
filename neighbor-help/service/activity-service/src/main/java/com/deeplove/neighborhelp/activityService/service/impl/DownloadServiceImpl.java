package com.deeplove.neighborhelp.activityService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.activityService.Strategy.ExportStrategy;
import com.deeplove.neighborhelp.activityService.Strategy.ExportStrategyFactory;
import com.deeplove.neighborhelp.activityService.domain.dto.UserBasicInfo;
import com.deeplove.neighborhelp.activityService.domain.po.Activity;
import com.deeplove.neighborhelp.activityService.domain.po.ActivityUser;
import com.deeplove.neighborhelp.activityService.domain.query.CommentItem;
import com.deeplove.neighborhelp.activityService.domain.vo.BaseExportVo;
import com.deeplove.neighborhelp.activityService.domain.vo.SuggestionVo;
import com.deeplove.neighborhelp.activityService.domain.vo.TotalStatusVo;
import com.deeplove.neighborhelp.activityService.domain.vo.UserStatusForActivityVo;
import com.deeplove.neighborhelp.activityService.enums.UserPartStatus;
import com.deeplove.neighborhelp.activityService.enums.UserRoleEnum;
import com.deeplove.neighborhelp.activityService.exceptionhandle.ActivityOperateFailException;
//import com.deeplove.neighborhelp.activityService.interfaces.feignClient.FileFeignService;
//import com.deeplove.neighborhelp.activityService.interfaces.feignClient.UserFeignService;
import com.deeplove.neighborhelp.activityService.mapper.ActivityMapper;
import com.deeplove.neighborhelp.activityService.mapper.ActivityUserMapper;
import com.deeplove.neighborhelp.activityService.service.IDownloadService;
//import com.deeplove.neighborhelp.activityService.service.UserContextService;
import com.deeplove.neighborhelp.activityService.util.ConvertUtils;
import com.deeplove.neighborhelp.fileService.infrastructure.feignClient.IFileClient;
import com.deeplove.neighborhelp.userService.domain.aggregate.User;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserSysInfoVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteUserService;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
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
@RequiredArgsConstructor
@Slf4j
public class DownloadServiceImpl extends ServiceImpl<ActivityUserMapper, ActivityUser> implements IDownloadService {
	private final ActivityUserMapper activityUserMapper;
	private final ExportStrategyFactory exportStrategyFactory;
	private final ActivityMapper activityMapper;
	private final IFileClient fileFeignService;
	private final RemoteUserService remoteUserService;
	private final IUserClient userFeignService;


	@Override
	public byte[] generateExcelFile(Long activityId, String type) throws IOException {
		try (Workbook workbook = new XSSFWorkbook()) {  // 创建 Excel 工作簿（.xlsx 格式）
			// 1.根据类型获取数据
			List<BaseExportVo> dataList = switch (type) {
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
			//2. 创建 Sheet 并生成表头和数据行
			Sheet sheet = workbook.createSheet(type + "数据");
			// 使用策略模式生成内容
			ExportStrategy strategy = exportStrategyFactory.getStrategy(type);
			generateSheetContent(sheet, strategy, dataList);
			// 3. 将 Workbook 写入字节数组
			try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
				workbook.write(outputStream);
				return outputStream.toByteArray();
			}
		} catch (Exception e) {
			throw new RuntimeException("生成 Excel 失败: " + e.getMessage(), e);
		}
	}

	@Override
	public R<String> downloadQRCode(Long activityId) {
		//1.根据活动id查询qrcode
		String qrCode = activityMapper.selectOne(
				new LambdaQueryWrapper<Activity>()
						.eq(Activity::getId, activityId)
						.select(Activity::getQrcode)
		).getQrcode();
		//2.得到登录用户的id
		long userId = StpUtil.getLoginIdAsLong();
		//3.调用用户模块，得到用户信息
		R<LoginUser> userResult = remoteUserService.infoByUserId(userId);
		if (!Objects.equals(userResult.getCode(), "200")) {
			log.error("下载签到二维码时，调用用户模块失败");
			throw new ActivityOperateFailException(ApiResponse.SYSTEM_ERROR);
		}
		SysUser user = userResult.getData().getSysUser();
		String phone = user.getPhonenumber();
		//根据文件名调用文件模块的接口，得到url
		R<String> url = fileFeignService.getPhotoUrl(qrCode, phone);
		if (Objects.equals(url.getCode(), "200")) {
			//4.调用文件模块，得到url
			return R.ok(url.getData());
		}
		return R.fail("下载签到二维码失败");
	}

	private void generateSheetContent(Sheet sheet, ExportStrategy strategy, List<BaseExportVo> dataList) {
		// 生成表头
		String[] headers = strategy.getHeaders();
		Row headerRow = sheet.createRow(0);
		for (int i = 0; i < headers.length; i++) {
			headerRow.createCell(i).setCellValue(headers[i]);
		}
		// 填充数据
		for (int i = 0; i < dataList.size(); i++) {
			Row dataRow = sheet.createRow(i + 1);
			strategy.fillRow(dataRow, dataList.get(i));
		}
		// 自动调整列宽
		for (int i = 0; i < headers.length; i++) {
			sheet.autoSizeColumn(i);
		}
	}

	/**
	 * 下载所有报名的人员名单
	 *
	 * @param activityId
	 * @return
	 */
	private List<BaseExportVo> fetchTotalData(Long activityId) {
		List<ActivityUser> activityUsers = activityUserMapper.selectList(
				new LambdaQueryWrapper<ActivityUser>()
						.eq(ActivityUser::getActivityId, activityId)
		);
		// 2. 提取用户ID集合
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());

		// 3. 批量获取用户实名信息（优化点）
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);
		return activityUsers.stream()
				.map(entity -> {
					String checkInStatus = Objects.equals(entity.getUserStatus(),
							UserPartStatus.CHECKED_IN.getValue()) ? "已签到" : "未签到";
					String userName = userRealnameMap.getOrDefault(entity.getUserId(), "未知用户");
					return (BaseExportVo) new TotalStatusVo(userName, checkInStatus);
				})
				.collect(Collectors.toList());
	}

	/**
	 * 根据身份下载参与（已签到）的人员名单
	 *
	 * @param activityId
	 * @param type
	 * @return
	 */
	private List<BaseExportVo> fetchAttData(Long activityId, String type) {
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
	 *
	 * @param activityId
	 * @param type
	 * @return
	 */
	private List<BaseExportVo> fetchSigData(Long activityId, String type) {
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
	 *
	 * @param activityId
	 * @return
	 */
	private List<BaseExportVo> fetchSuggestionData(Long activityId) {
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
				.map(entity -> (BaseExportVo) new SuggestionVo(
						userRealnameMap.getOrDefault(entity.getUserId(), "未知用户"),
						entity.getSuggestion(),
						entity.getCreateTime()
				))
				.collect(Collectors.toList());
	}

	/**
	 * 调用用户模块获取用户姓名
	 *
	 * @param userIds
	 * @return
	 */
	private Map<Long, String> getUserRealnameMap(Set<Long> userIds) {
		if (userIds.isEmpty()) {
			return Collections.emptyMap();
		}
		List<UserInfoByIdVo> userInfos = Collections.emptyList();
		try {
			R<List<UserInfoByIdVo>> result = userFeignService.getUserListByIds(new ArrayList<>(userIds));

			if (result != null && Objects.equals(result.getCode(), "200") && !CollectionUtils.isEmpty(result.getData())) {
				userInfos = result.getData();
			} else {
				log.error("下载清单时，调用用户模块接口失败,  code={}", result != null ? result.getCode() : "N/A");
				throw new ActivityOperateFailException(ApiResponse.SYSTEM_ERROR);
			}
			final List<UserInfoByIdVo> finalUserList = new ArrayList<>(userInfos);
			// 2. 构建映射关系（自动处理顺序问题）
			Map<Long, String> resultMap = new HashMap<>();
			// 3. 双重校验保证数据完整性
			Set<Long> receivedIds = finalUserList.stream()
					.filter(Objects::nonNull)
					.map(UserInfoByIdVo::getUserId)
					.collect(Collectors.toSet());
			userIds.forEach(id -> {
				UserInfoByIdVo user = finalUserList.stream()
						.filter(u -> u != null && id.equals(u.getUserId()))
						.findFirst()
						.orElse(null);
				resultMap.put(id, user != null ?
						Optional.ofNullable(user.getNickName())
								.orElse("未知用户") : "用户不存在");
			});
			// 4. 数据一致性检查
			if (resultMap.size() != userIds.size()) {
				log.info("用户数据不完整 请求数:{} 响应数:{}",
						userIds.size(), receivedIds.size());
			}
			return resultMap;
		} catch (Exception e) {
			log.info("获取用户实名信息失败，返回空映射");
			return Collections.emptyMap();
		}
	}

	/**
	 * 填充用户参与状态
	 *
	 * @param userStatus
	 * @return
	 */
	private String convertUserStatus(String userStatus) {
		if (userStatus == null) return UserPartStatus.UN_KNOWN.getDescription();
		// 假设 user_status 的可能值为 "registered"（已报名）和 "checked_in"（已签到）
		// 根据传入的参数动态匹配（或直接定义常量）
		if (UserPartStatus.REGISTERED.getValue().equals(userStatus)) {
			return UserPartStatus.REGISTERED.getDescription();
		} else if (UserPartStatus.CHECKED_IN.getValue().equals(userStatus)) {
			return UserPartStatus.CHECKED_IN.getDescription();
		} else {
			return UserPartStatus.UN_KNOWN.getDescription();
		}
	}

	/**
	 * 复用查询逻辑
	 *
	 * @param activityUsers
	 * @param statusConverter
	 * @return
	 */
	private List<BaseExportVo> convertToVoList(
			List<ActivityUser> activityUsers,
			Function<ActivityUser, String> statusConverter
	) {
		Set<Long> userIds = activityUsers.stream()
				.map(ActivityUser::getUserId)
				.collect(Collectors.toSet());
		Map<Long, String> userRealnameMap = getUserRealnameMap(userIds);

		return activityUsers.stream()
				.map(entity -> {
					UserStatusForActivityVo vo = new UserStatusForActivityVo(
							userRealnameMap.getOrDefault(entity.getUserId(), "未知用户"),
							statusConverter.apply(entity)
					);
					return (BaseExportVo) vo;
				})
				.collect(Collectors.toList());
	}
}

