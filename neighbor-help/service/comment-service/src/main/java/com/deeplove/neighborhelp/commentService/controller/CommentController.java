package com.deeplove.neighborhelp.commentService.controller;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.comment.service.api.vo.CommentResponseVo;
import com.deeplove.neighborhelp.commentService.service.ICommentService;
import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.deeplove.neighborhelp.comment.service.api.vo.UploadCommentVo;
import com.deeplove.neighborhelp.comment.service.api.vo.UserCommentScoreVo;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/comment")
public class CommentController {
    @Resource
    private ICommentService commentService;

    @Autowired
    @Qualifier("stringObjectRedisTemplate")
    RedisTemplate<String,Object> redisTemplate;

    /**
     * 根据用户ID 获取评论列表，并支持分页查询。
     *
     * @param workerId 工人的 ID，用于筛选评论所属的工人。
     * @param pageNum  当前页码，从 1 开始计数。
     * @param pageSize 每页显示的评论数量。
     * @return 返回一个包含分页评论列表的响应对象，状态码为成功。
     */
    @GetMapping("")
    public R<Page<CommentResponseVo>> getCommentByWorkerId(Long workerId, int pageNum, int pageSize){
        return R.ok(commentService.getCommentsByWorkerId(workerId,pageNum,pageSize));
    }

    /**
     * 根据用户ID 获取评论列表，并支持分页查询。
     * @param pageNum  当前页码，从 1 开始计数。
     * @param pageSize 每页显示的评论数量。
     * @return 返回一个包含分页评论列表的响应对象，状态码为成功。
     */
    @GetMapping("/mycomment")
    public R<Page<CommentResponseVo>> getCommentByUserId(int pageNum, int pageSize){
        return R.ok(commentService.getCommentsByUserId(pageNum,pageSize));
    }

    @GetMapping("/byWorkdId/my")
    public R<Comment> getCommentByWorkdIdMy(Long workerId,Long orderId){
        return R.ok(commentService.getCommentsByWorkerIdMy(workerId, orderId));
    }

    @GetMapping("/byWorkdId/others")
    public R<Page<CommentResponseVo>> getCommentByWorkdIdOthers(Long workerId, int pageNum, int pageSize){
        return R.ok(commentService.getCommentsByWorkerIdOthers(workerId,pageNum,pageSize));
    }


    /**
     * 根据用户ID获取用户评论得分信息。
     *
     * @param userId 用户的ID，用于查询该用户的评论得分信息。
     * @return 返回一个包含用户评论得分信息的响应对象，状态码为成功。
     */
    @GetMapping("/score")
    public R<UserCommentScoreVo> getCommentScoreByUserId(@RequestParam Long userId){
        return R.ok(commentService.getUserCommentScore(userId));
    }


    /**
     * 对订单进行评论操作。
     * 该方法接收一个包含评论信息的上传评论对象，调用评论服务的上传评论方法将评论信息保存，
     * 并返回一个操作成功的响应对象。
     *
     * @param uploadCommentVo 包含评论信息的上传评论对象，用于传递评论的具体内容。
     * @return 返回一个操作成功的响应对象，不包含具体的数据内容。
     */
    @PostMapping("")
    public R<Void> commentOrder(UploadCommentVo uploadCommentVo){
        commentService.uploadComment(uploadCommentVo);
        return R.ok();
    }


    /**
     * 根据工人ID和订单ID获取指定订单的评论信息。
     *
     * @param workerId 工人的ID，用于筛选评论所属的工人。
     * @param orderId  订单的ID，用于定位具体的订单评论。
     * @return 返回一个包含指定订单评论信息的响应对象，状态码为成功。
     */
    @GetMapping("/comment/order")
    public R<Comment> getCommentByOrderId(Long workerId,Long orderId){
        return R.ok(commentService.getOrderComment(workerId,orderId));
    }

    /**
     * 根据工人ID和订单ID获取指定订单的评论信息。
     *
     * @param orderId  订单的ID，用于定位具体的订单评论。
     * @return 返回一个包含指定订单评论信息的响应对象，状态码为成功。
     */
    @GetMapping("/delete")
    public R<Integer> deleteCommentById(@RequestParam Long orderId){
        return R.ok(commentService.deleteComment(orderId));
    }
}
