package com.deeplove.neighborhelp.commentService.service;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.deeplove.neighborhelp.comment.service.api.vo.CommentResponseVo;
import com.deeplove.neighborhelp.comment.service.api.vo.UploadCommentVo;
import com.deeplove.neighborhelp.comment.service.api.vo.UserCommentScoreVo;
import org.springframework.transaction.annotation.Transactional;

public interface ICommentService {

    @Transactional
    void uploadComment(UploadCommentVo uploadCommentVo);

    Page<CommentResponseVo> getCommentsByUserId(int pageNum, int pageSize);

    Page<CommentResponseVo> getCommentsByWorkerId(Long workerId, int pageNum, int pageSize);


    Comment getCommentsByWorkerIdMy(Long workerId, Long orderId);

    Comment getOrderComment(Long workerId, Long orderId);


    Integer deleteComment(Long orderId);

    Page<CommentResponseVo> getCommentsByWorkerIdOthers(Long workerId, int pageNum, int pageSize);

    UserCommentScoreVo getUserCommentScore(Long userId);
}
