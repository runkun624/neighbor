package com.deeplove.neighborhelp.commentService.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.stream.Collectors;

import com.deeplove.neighborhelp.comment.service.api.vo.CommentResponseVo;
import com.deeplove.neighborhelp.commentService.mapper.CommentMapper;
import com.deeplove.neighborhelp.commentService.mapper.UserCommentScoreMapper;
import com.deeplove.neighborhelp.commentService.service.ICommentService;
import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.deeplove.neighborhelp.comment.service.api.domain.UserCommentScore;
import com.deeplove.neighborhelp.comment.service.api.vo.UploadCommentVo;
import com.deeplove.neighborhelp.comment.service.api.vo.UserCommentScoreVo;
import com.deeplove.neighborhelp.order.service.api.RemoteOrderService;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.ruoyi.system.api.RemoteUserService;
import io.seata.spring.annotation.GlobalTransactional;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.util.List;
import java.util.Map;


@Service
public class CommentService implements ICommentService {

    @Resource
    private CommentMapper commentMapper;

    @Resource
    UserCommentScoreMapper userCommentScoreMapper;

    @Autowired
    private RemoteOrderService remoteOrderService;

    @Autowired
    private IUserClient remoteUserClient;

    private static final String REDIS_PREFIX = "comment_score:";

    @Autowired
    RedisTemplate<String,Object> redisTemplate;

    @GlobalTransactional(name = "comment-service-upload-comment",rollbackFor = Exception.class)
    @Override
    public void uploadComment(UploadCommentVo uploadCommentVo) {
        Long userId =  StpUtil.getLoginIdAsLong();
        Snowflake snowflake = IdUtil.getSnowflake();
        Comment comment = uploadCommentVo.toComment(uploadCommentVo);
        comment.setUserId(userId);              //这个评价用户id，workerId是被评价用户id
        comment.setId(snowflake.nextId());
        try {
            updateCommentAndScore(comment);
        }catch (Exception e){
            throw new RuntimeException("上传评论失败",e);
        }
    }

    public void updateCommentAndScore(Comment comment) {
        //Todo:分布式事务确保一致性

        //1、在comment表中插入一条记录
        try {
            int insertNum = commentMapper.insert(comment);
            if (insertNum <= 0) {
                throw new Exception("插入数据失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("插入评价失败", e);
        }

        // 2. 修改user_comment_score表
        UserCommentScoreVo userCommentScoreVo = getUserCommentScore(comment.getWorkerId());
        if (userCommentScoreVo == null) {
            insertNewUserCommentScore(comment);
        } else {
            updateExistingUserCommentScore(comment, userCommentScoreVo);
        }

        // 3. 调用远程服务，更新订单状态
        updateOrderCommentStatus(comment);
    }


    private void insertNewUserCommentScore(Comment comment) {
        Snowflake snowflake = IdUtil.getSnowflake();
        UserCommentScore userCommentScore = new UserCommentScore();
        userCommentScore.setId(snowflake.nextId());
        userCommentScore.setUserId(comment.getWorkerId());
        userCommentScore.setCount(1);
        userCommentScore.setFinalEfficiencyScore(BigDecimal.valueOf(comment.getEfficiencyScore()));
        userCommentScore.setFinalQuantityScore(BigDecimal.valueOf(comment.getQualityScore()));
        userCommentScore.setFinalCostEffectiveScore(BigDecimal.valueOf(comment.getCostEffectiveScore()));
        userCommentScore.setFinalScore(calculateFinalScore(comment));

        userCommentScoreMapper.insert(userCommentScore);
    }

    private void updateExistingUserCommentScore(Comment comment, UserCommentScoreVo userCommentScoreVo) {
        UserCommentScoreVo newUserCommentScoreVo = calculateUpdatedUserScore(userCommentScoreVo, comment);
        UserCommentScore userCommentScore = newUserCommentScoreVo.toUserCommentScore();
        QueryWrapper<UserCommentScore> queryWrapper = new QueryWrapper<UserCommentScore>()
                .eq("user_id", comment.getWorkerId());
        userCommentScoreMapper.update(userCommentScore, queryWrapper);
        String redisKey = REDIS_PREFIX + comment.getWorkerId();
        redisTemplate.opsForValue().set(redisKey, Map.of(
                "count", newUserCommentScoreVo.getCount(),
                "final_efficiency_score", newUserCommentScoreVo.getFinalEfficiencyScore(),
                "final_quantity_score", newUserCommentScoreVo.getFinalQuantityScore(),
                "final_cost_effective_score", newUserCommentScoreVo.getFinalCostEffectiveScore(),
                "final_score", newUserCommentScoreVo.getFinalScore()
        ), Duration.ofHours(6));
    }

    private void updateOrderCommentStatus(Comment comment) {
        CommunityOrder communityOrder = new CommunityOrder();
        communityOrder.setCommented(true);
        remoteOrderService.updateOrderDetail(comment.getOrderId(), communityOrder);
    }

    private BigDecimal calculateFinalScore(Comment comment) {
        return BigDecimal.valueOf(comment.getEfficiencyScore())
                .add(BigDecimal.valueOf(comment.getQualityScore()))
                .add(BigDecimal.valueOf(comment.getCostEffectiveScore()))
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }

    private UserCommentScoreVo calculateUpdatedUserScore(UserCommentScoreVo userCommentScoreVo, Comment comment) {
        int newCount = userCommentScoreVo.getCount() + 1;

        BigDecimal newFinalEfficiencyScore = userCommentScoreVo.getFinalEfficiencyScore()
                .multiply(BigDecimal.valueOf(userCommentScoreVo.getCount()))
                .add(BigDecimal.valueOf(comment.getEfficiencyScore()))
                .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);

        BigDecimal newFinalQuantityScore = userCommentScoreVo.getFinalQuantityScore()
                .multiply(BigDecimal.valueOf(userCommentScoreVo.getCount()))
                .add(BigDecimal.valueOf(comment.getQualityScore()))
                .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);

        BigDecimal newFinalCostEffectiveScore = userCommentScoreVo.getFinalCostEffectiveScore()
                .multiply(BigDecimal.valueOf(userCommentScoreVo.getCount()))
                .add(BigDecimal.valueOf(comment.getCostEffectiveScore()))
                .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);

        BigDecimal newFinalScore = newFinalEfficiencyScore.add(newFinalQuantityScore).add(newFinalCostEffectiveScore)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

        return UserCommentScoreVo.builder()
                .userId(userCommentScoreVo.getUserId())
                .count(newCount)
                .finalEfficiencyScore(newFinalEfficiencyScore)
                .finalQuantityScore(newFinalQuantityScore)
                .finalCostEffectiveScore(newFinalCostEffectiveScore)
                .finalScore(newFinalScore)
                .build();
    }

    @Override
    public Page<Comment> getCommentsByUserId(int pageNum, int pageSize) {
        Long userId =  StpUtil.getLoginIdAsLong();
        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getUserId, userId)
               .orderByDesc(Comment::getCreateTime);
        return commentMapper.selectPage(page, queryWrapper);
    }


    @Override
    public Page<Comment> getCommentsByWorkerId(Long workerId, int pageNum, int pageSize) {
        if (workerId == null || pageNum < 1 || pageSize < 1) {
            throw new IllegalArgumentException("参数不合法");
        }

        // 创建分页对象
        Page<Comment> page = new Page<>(pageNum, pageSize);

        // 创建 LambdaQueryWrapper 查询条件
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getWorkerId, workerId)
                .orderByDesc(Comment::getCreateTime); // 按创建时间降序排列

        // 使用 commentMapper 进行分页查询
        return commentMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Comment getCommentsByWorkerIdMy(Long workerId, Long orderId) {
        Long userId = StpUtil.getLoginIdAsLong();
        // 创建 LambdaQueryWrapper 查询条件
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getWorkerId, workerId)
                .eq(Comment::getOrderId, orderId)
                .eq(Comment::getUserId, userId);// 按创建时间降序排列

        // 使用 commentMapper 进行分页查询
        return commentMapper.selectOne(queryWrapper);
    }

    @Override
    public Comment getOrderComment(Long workerId, Long orderId) {
        return commentMapper.selectOne(new LambdaQueryWrapper<Comment>()
               .eq(Comment::getWorkerId, workerId)
               .eq(Comment::getOrderId, orderId));
    }

    @Override
    public Integer deleteComment(Long orderId) {
        Long userId = StpUtil.getLoginIdAsLong();
        return commentMapper.delete(new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getUserId, userId)
                        .eq(Comment::getOrderId, orderId));
    }


    @Override
    public Page<Comment> getCommentsByWorkerIdOthers(Long workerId, int pageNum, int pageSize) {
        if (workerId == null || pageNum < 1 || pageSize < 1) {
            throw new IllegalArgumentException("参数不合法");
        }
        Long userId = StpUtil.getLoginIdAsLong();
        // 创建分页对象
        Page<Comment> page = new Page<>(pageNum, pageSize);

        // 创建 LambdaQueryWrapper 查询条件
        LambdaQueryWrapper<Comment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comment::getWorkerId, workerId)
                .ne(Comment::getUserId, userId)
                .orderByDesc(Comment::getCreateTime); // 按创建时间降序排列

        // 使用 commentMapper 进行分页查询
        return commentMapper.selectPage(page, queryWrapper);

    }


    @Override
    public UserCommentScoreVo getUserCommentScore(Long userId) {
        String redisKey = REDIS_PREFIX + userId;
        // 2. 先查询 Redis
        Object redisValue = redisTemplate.opsForValue().get(redisKey);
        if (redisValue instanceof Map) {
            return mapToVo(userId, (Map<?, ?>) redisValue);
        }

        // 3. 查询数据库
        UserCommentScore score = userCommentScoreMapper.selectOne(
                new LambdaQueryWrapper<UserCommentScore>().eq(UserCommentScore::getUserId, userId)
        );

        if (score == null) {
            return null; // 数据库也无数据，返回空
        }

        // 4. 存入 Redis（防止缓存穿透）
        Map<String, Object> scoreMap = Map.of(
                "count", score.getCount(),
                "final_efficiency_score", score.getFinalEfficiencyScore(),
                "final_quantity_score", score.getFinalQuantityScore(),
                "final_cost_effective_score", score.getFinalCostEffectiveScore(),
                "final_score", score.getFinalScore()
        );

        redisTemplate.opsForValue().set(redisKey, scoreMap, Duration.ofHours(6)); // 设置 6 小时过期时间

        // 5. 返回结果
        return mapToVo(userId, scoreMap);

    }

    private UserCommentScoreVo mapToVo(Long userId, Map<?, ?> scoreMap) {
        return UserCommentScoreVo.builder()
                .userId(userId)
                .count((Integer) scoreMap.get("count"))
                .finalEfficiencyScore(toBigDecimal(scoreMap.get("final_efficiency_score")))
                .finalQuantityScore(toBigDecimal(scoreMap.get("final_quantity_score")))
                .finalCostEffectiveScore(toBigDecimal(scoreMap.get("final_cost_effective_score")))
                .finalScore(toBigDecimal(scoreMap.get("final_score")))
                .build();
    }

    private BigDecimal toBigDecimal(Object value) {
        return value != null ? new BigDecimal(value.toString()) : BigDecimal.ZERO;
    }

    private CommentResponseVo commentToResponseVo(List<Comment> comment) {
        List<Long> userIds = comment.stream().map(Comment::getUserId).collect(Collectors.toList());
        remoteUserClient.getUserListByIds(userIds);
    }

}
