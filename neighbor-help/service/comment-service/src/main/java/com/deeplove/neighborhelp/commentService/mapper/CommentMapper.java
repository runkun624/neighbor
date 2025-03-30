package com.deeplove.neighborhelp.commentService.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
