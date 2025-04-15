package com.deeplove.community.common.core.response;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ApiResponse {
    /**
     * 全局响应码
     */
    SUCCESS(HttpStatus.OK, "00000", "响应成功"),
    /**
     * Authentic Service
     */
    SYSTEM_ERROR(HttpStatus.OK, "000001", "系统错误"),
    SMS_FAIL(HttpStatus.OK, "000002", "SMS服务发送错误"),
    INVAILD_PARAMETER(HttpStatus.OK, "000003", "参数不合法"),
    INVALID_ACCESS(HttpStatus.OK, "010000", "凭证无效"),
    USER_NOT_FOUND(HttpStatus.OK, "020000", "用户未找到"),
    AVATAR_UPLOAD_FAIL(HttpStatus.OK, "020004", "上传照片失败"),
    PHONE_VERIFY_LIMITED(HttpStatus.OK, "020001", "手机号验证码达到限制"),
    ACCOUNT_DELETE_UNFINISHED_ORDER(HttpStatus.OK, "020002", "用户有未完成订单"),
    ACCOUNT_DELETE_UNWITHDRAW(HttpStatus.OK, "020003", "用户有未体现余额"),
    UPDATE_DEFAULT_ADDRESS_FALED(HttpStatus.OK,"020005","修改该默认地址失败"),
    DELETE_ADDRESS_FALED(HttpStatus.OK,"020006","删除地址失败"),
    UPDATE_ADDRESS_FALED(HttpStatus.OK,"020007","更新地址失败"),
    SAVE_ADDRESS_FALED(HttpStatus.OK,"020008","新增地址失败"),
    NOT_FOUND_ADDRESS(HttpStatus.OK,"020009","该地址不存在"),
    /**
     * Order Service
     */
    ORDER_ACCEPTED(HttpStatus.OK, "030003", "订单已被邻工接取"),
    ORDER_STARTED(HttpStatus.OK, "030004", "服务已开始，无法取消"),
    ORDER_NOTFOUND(HttpStatus.OK, "030005", "订单不存在"),
    ORDER_OWNERROR(HttpStatus.OK, "030006", "订单不属于该用户，无法操作"),
    ORDER_STATUS_ERROR(HttpStatus.OK, "030007", "订单状态无法操作"),
    ORDER_OPERATE_ERROR(HttpStatus.OK, "030008", "订单操作失败"),
    ORDER_DIRECT_OPERATE_ERROR(HttpStatus.OK, "030009", "定向订单分配给其他用户"),
    ORDER_DIRECT_WORKER_ERROR(HttpStatus.OK, "030010", "定向订单未指定邻工"),
    ORDER_ACCEPT_GENDER_ERROR(HttpStatus.OK, "030011", "订单性别限制，不允许接单"),
    ORDER_ACCEPT_TIME_ERROR(HttpStatus.OK, "030012", "与已接订单时间存在冲突，不可接单"),

    /**
     * File Service
     */
    FILE_UPLOAD_FAILED(HttpStatus.OK, "0E0001", "文件上传失败"),
    FILE_GET_FAILED(HttpStatus.OK, "0E0002", "文件读取失败"),
    FILE_DELETE_FAILED(HttpStatus.OK, "0E0003", "文件删除失败"),

    /**
     * Foundation Service
     */
    FOUNDATION_UPLOAD_FAILED(HttpStatus.OK, "0F0001", "上传爱心基金文章失败"),
    FOUNDATION_UPDATE_FAILED(HttpStatus.OK, "0F0002", "更新爱心基金文章失败"),
    FOUNDATION_DELETE_FAILED(HttpStatus.OK, "0F0003", "删除爱心基金文章失败"),
    FOUNDATION_NOT_FOUND(HttpStatus.OK, "0F0004", "爱心基金文章不存在"),

    /**
     * charityScore Service
     */
    CHANGE_CHARITY_FAILED(HttpStatus.OK, "070003", "爱心积分余额不足"),

	/**
	 * Authentic Service start
	 */
	PUBLISH_ACTIVITY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0001", "发布活动失败"),
	STARTED_ACTIVITY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0003", "活动状态修改失败"),
	PUBLISH_REPORT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0005", "发布简报失败"),
	REGISTER_ACTIVITY_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D0007", "报名状态修改失败"),
	NO_REGISTERATION(HttpStatus.INTERNAL_SERVER_ERROR, "0D0009", "用户未报名"),
	DUPLICATE_CKECK(HttpStatus.INTERNAL_SERVER_ERROR, "0D000A", "用户重复签到"),
	CKECK_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000B", "签到失败"),
	COMMENT_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000C", "点评失败"),
	DUPLICATE_SUGGESTION(HttpStatus.INTERNAL_SERVER_ERROR, "0D000F", "用户重复建议"),
	SUGGEST_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000D", "提交建议失败"),
	FILE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "0D000E", "文件下载失败"),
	NO_DATA(HttpStatus.INTERNAL_SERVER_ERROR, "0D0002", "无数据导出"),
	USER_SERVICE_UNAVAILABLE(HttpStatus.INTERNAL_SERVER_ERROR, "0D0004", "用户服务调用失败"),
	File_SERVICE_UNAVAILABLE(HttpStatus.INTERNAL_SERVER_ERROR, "0D0006", "文件服务调用失败"),
	/**
	 * Authentic Service end
	 */

	/**
	 * Skill Service start
	 */
	TAG_LIST_NOT_FOUND(HttpStatus.NOT_FOUND, "'0A0001", "获取技能标签列表失败"),
	SKILL_LIST_NOT_FOUND(HttpStatus.NOT_FOUND, "'0A0002", "获取邻工的技能列表失败"),
	SKILL_SCHEDULE_LIST_NOT_FOUND(HttpStatus.NOT_FOUND, "'0A0003", "获取邻工的技能的排班列表失败"),
	CREATE_SKILL_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "'0A0004", "新增技能失败"),
	CHANGE_SKILL_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "'0A0005", "修改技能失败"),
	DELETE_SKILL_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "'0A0006", "删除技能失败"),
	CREATE_TAG_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "'0A0007", "管理员新增标签失败"),
	DELETE_TAG_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "'0A0008", "管理员删除标签失败");
	/**
	 * Skill Service end
	 */
    private HttpStatus httpCode;
    private String code;
    private String msg;

    ApiResponse(HttpStatus httpCode, String code, String msg) {
        this.httpCode = httpCode;
        this.code = code;
        this.msg = msg;
    }
}
