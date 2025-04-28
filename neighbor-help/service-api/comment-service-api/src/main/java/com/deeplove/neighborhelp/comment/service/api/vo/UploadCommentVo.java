package com.deeplove.neighborhelp.comment.service.api.vo;


import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;


/**
 * 上传订单评价 VO
 */
@Data
public class UploadCommentVo {
    
    /** 关联订单ID */
    @NotNull(message = "订单ID不能为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    /** 被评价邻工ID */
    @NotNull(message = "被评价邻工ID不能为空")
    private Long workerId;
    
    /** 评价描述 */
    @NotBlank(message = "评价描述不能为空")
    @Size(max = 255, message = "评价描述不能超过255个字符")
    private String description;
    
    /** 效率评分(1-5星) */
    @NotNull(message = "效率评分不能为空")
    @Min(value = 1, message = "效率评分不能小于1")
    @Max(value = 5, message = "效率评分不能大于5")
    private Integer efficiencyScore;
    
    /** 质量评分(1-5星) */
    @NotNull(message = "质量评分不能为空")
    @Min(value = 1, message = "质量评分不能小于1")
    @Max(value = 5, message = "质量评分不能大于5")
    private Integer qualityScore;
    
    /** 性价比评分(1-5星) */
    @NotNull(message = "性价比评分不能为空")
    @Min(value = 1, message = "性价比评分不能小于1")
    @Max(value = 5, message = "性价比评分不能大于5")
    private Integer costEffectiveScore;
    
    /** 评价附件1(图片URL) */
    private String attachment1;
    
    /** 评价附件2 */
    private String attachment2;
    
    /** 评价附件3 */
    private String attachment3;
    
    /** 评价附件4 */
    private String attachment4;
    
    /** 评价附件5 */
    private String attachment5;
    
    /** 评价附件6 */
    private String attachment6;

    public Comment toComment(UploadCommentVo uploadCommentVo) {
        Comment comment = new Comment();
        comment.setOrderId(uploadCommentVo.getOrderId());
        comment.setWorkerId(uploadCommentVo.getWorkerId());
        comment.setDescription(uploadCommentVo.getDescription());
        comment.setEfficiencyScore(uploadCommentVo.getEfficiencyScore());
        comment.setQualityScore(uploadCommentVo.getQualityScore());
        comment.setCostEffectiveScore(uploadCommentVo.getCostEffectiveScore());
        comment.setAttachment1(uploadCommentVo.getAttachment1());
        comment.setAttachment2(uploadCommentVo.getAttachment2());
        comment.setAttachment3(uploadCommentVo.getAttachment3());
        comment.setAttachment4(uploadCommentVo.getAttachment4());
        comment.setAttachment5(uploadCommentVo.getAttachment5());
        comment.setAttachment6(uploadCommentVo.getAttachment6());
        return comment;
    }
    /**
     * 计算平均值是否大于 2.5,是则为正向评价，否则为负向评价
     * @return 平均值大于 2.5 返回 true，否则返回 false
     */
    public boolean isAverageScoreGreaterThan2_5() {
        if (efficiencyScore == null || qualityScore == null || costEffectiveScore == null) {
            // 任意一个为 null，不计算均值，返回 false
            return false;
        }
        double average = (efficiencyScore + qualityScore + costEffectiveScore) / 3.0;
        return average > 2.5;
    }


}
