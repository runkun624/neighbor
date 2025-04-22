package com.deeplove.neighborhelp.comment.service.api.vo;


import com.deeplove.neighborhelp.comment.service.api.domain.UserCommentScore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserCommentScoreVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private Integer count;
    private BigDecimal finalEfficiencyScore;
    private BigDecimal finalQuantityScore;
    private BigDecimal finalCostEffectiveScore;
    private BigDecimal finalScore;
    /**
     * 将 UserCommentScoreVo 转换为 UserCommentScore
     */
    public UserCommentScore toUserCommentScore() {
        UserCommentScore userCommentScore = new UserCommentScore();
        userCommentScore.setUserId(this.userId);
        userCommentScore.setCount(this.count);
        userCommentScore.setFinalEfficiencyScore(this.finalEfficiencyScore);
        userCommentScore.setFinalQuantityScore(this.finalQuantityScore);
        userCommentScore.setFinalCostEffectiveScore(this.finalCostEffectiveScore);
        userCommentScore.setFinalScore(this.finalScore);
        return userCommentScore;
    }
}
