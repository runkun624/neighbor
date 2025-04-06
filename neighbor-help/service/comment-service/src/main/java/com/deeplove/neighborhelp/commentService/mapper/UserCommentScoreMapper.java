package com.deeplove.neighborhelp.commentService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.deeplove.neighborhelp.comment.service.api.domain.UserCommentScore;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserCommentScoreMapper extends BaseMapper<UserCommentScore> {
}
