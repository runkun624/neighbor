package com.deeplove.neighborhelp.comment.service.api;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.deeplove.neighborhelp.comment.service.api.vo.UserCommentScoreVo;
import com.deeplove.neighborhelp.comment.service.api.vo.UploadCommentVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(contextId = "remoteCommentService", value = ServiceNameConstants.COMMENT_SERVICE)
public interface RemoteCommentService {

    /**
     * 根据用户ID 获取评论列表，并支持分页查询。
     *
     * @param workerId 工人的 ID，用于筛选评论所属的工人。
     * @param pageNum  当前页码，从 1 开始计数。
     * @param pageSize 每页显示的评论数量。
     * @return 返回一个包含分页评论列表的响应对象，状态码为成功。
     */
    @GetMapping("/comment/worker")
    R<Page<Comment>> getCommentByWorkerId(@RequestParam Long workerId, @RequestParam int pageNum, @RequestParam int pageSize);

    /**
     * 根据用户ID 获取评论列表，并支持分页查询。
     * @param pageNum  当前页码，从 1 开始计数。
     * @param pageSize 每页显示的评论数量。
     * @return 返回一个包含分页评论列表的响应对象，状态码为成功。
     */
    @GetMapping("/mycomment")
    R<Page<Comment>> getCommentByUserId(@RequestParam int pageNum, @RequestParam int pageSize);

    /**
     * 根据用户ID获取用户评论得分信息。
     *
     * @param userId 用户的ID，用于查询该用户的评论得分信息。
     * @return 返回一个包含用户评论得分信息的响应对象，状态码为成功。
     */
    @GetMapping("/comment/score")
    R<UserCommentScoreVo> getCommentScoreByUserId(@RequestParam Long userId);

    /**
     * TODO 请求地址未定义
     * 对订单进行评论操作。
     * 该方法接收一个包含评论信息的上传评论对象，调用评论服务的上传评论方法将评论信息保存，
     * 并返回一个操作成功的响应对象。
     *
     * @param uploadCommentVo 包含评论信息的上传评论对象，用于传递评论的具体内容。
     * @return 返回一个操作成功的响应对象，不包含具体的数据内容。
     */
    @PostMapping("/tobedefinne")
    R<Void> commentOrder(UploadCommentVo uploadCommentVo);


    /**
     * 根据工人ID和订单ID获取指定订单的评论信息。
     *
     * @param workerId 工人的ID，用于筛选评论所属的工人。
     * @param orderId  订单的ID，用于定位具体的订单评论。
     * @return 返回一个包含指定订单评论信息的响应对象，状态码为成功。
     */
    @GetMapping("/comment/order")
    R<Comment> getCommentByOrderId(@RequestParam Long workerId, @RequestParam Long orderId);

}
