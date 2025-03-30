package com.deeplove.neighborhelp.commentService;


import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.commentService.mapper.CommentMapper;
import com.deeplove.neighborhelp.commentService.mapper.UserCommentScoreMapper;
import com.deeplove.neighborhelp.commentService.service.Impl.CommentService;
import com.deeplove.neighborhelp.comment.service.api.domain.Comment;
import com.deeplove.neighborhelp.comment.service.api.domain.UserCommentScore;
import com.deeplove.neighborhelp.comment.service.api.vo.UploadCommentVo;
import com.deeplove.neighborhelp.comment.service.api.vo.UserCommentScoreVo;
import com.ruoyi.common.core.utils.SpringUtils;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

@SpringBootTest
public class CommentTest {
    @Resource
    private CommentService commentService;
    @Resource
    private CommentMapper commentMapper;

    @Resource
    UserCommentScoreMapper userCommentScoreMapper;

//    @Autowired
//    private RemoteOrderService remoteOrderService;

    private static final String REDIS_PREFIX = "comment_score:";

    @Autowired
    @Qualifier("stringObjectRedisTemplate")
    RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private SpringUtils springUtils;

    @Transactional
    public void uploadComment(UploadCommentVo uploadCommentVo) {
        if(!(StpUtil.getLoginId() instanceof Long)){
            return;
        }
        long userId = (Long) StpUtil.getLoginId();
        Comment comment = uploadCommentVo.toComment(uploadCommentVo);
        comment.setUserId(userId);              //这个评价用户id，workerId是被评价用户id
        comment.setCreateTime(LocalDateTime.now());
        comment.setUpdateTime(LocalDateTime.now());
        updateCommentAndScore(comment);
    }

    @Transactional
    public void updateCommentAndScore(Comment comment) {
        //在comment表中插入一条记录
        try {
            int insertNum = commentMapper.insert(comment);
            if(insertNum <=0) {
                throw new Exception("插入数据失败");
            }
        }catch (Exception e){
            throw new RuntimeException("插入评价失败");
        }
        //修改user_comment_score表
        UserCommentScoreVo userCommentScoreVo = getUserCommentScore(comment.getWorkerId());
        if (userCommentScoreVo == null) {
            //表中没有记录，插入记录
            UserCommentScore userCommentScore = new UserCommentScore();
            userCommentScore.setUserId(comment.getWorkerId());
            userCommentScore.setCount(1);
            userCommentScore.setFinalEfficiencyScore(BigDecimal.valueOf(comment.getEfficiencyScore()));
            userCommentScore.setFinalQuantityScore(BigDecimal.valueOf(comment.getQualityScore()));
            userCommentScore.setFinalCostEffectiveScore(BigDecimal.valueOf(comment.getCostEffectiveScore()));
            userCommentScore.setFinalScore(BigDecimal.valueOf(comment.getEfficiencyScore())
                    .add(BigDecimal.valueOf(comment.getQualityScore()))
                    .add(BigDecimal.valueOf(comment.getCostEffectiveScore()))
                    .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP));
            userCommentScore.setCreateTime(LocalDateTime.now());
            userCommentScore.setUpdateTime(LocalDateTime.now());
            userCommentScoreMapper.insert(userCommentScore);
        } else {
            //表中有记录更新记录
            UserCommentScoreVo newUserCommentScoreVo = calculateUpdatedUserScore(userCommentScoreVo, comment);
            UserCommentScore userCommentScore = newUserCommentScoreVo.toUserCommentScore();
            userCommentScore.setUpdateTime(LocalDateTime.now());
            QueryWrapper<UserCommentScore> queryWrapper = new QueryWrapper<UserCommentScore>()
                    .eq("user_id", comment.getWorkerId());
            //更新redis
            String redisKey = REDIS_PREFIX + comment.getWorkerId();
            redisTemplate.opsForValue().set(redisKey, Map.of(
                    "count", newUserCommentScoreVo.getCount(),
                    "final_efficiency_score", newUserCommentScoreVo.getFinalEfficiencyScore(),
                    "final_quantity_score", newUserCommentScoreVo.getFinalQuantityScore(),
                    "final_cost_effective_score", newUserCommentScoreVo.getFinalCostEffectiveScore(),
                    "final_score", newUserCommentScoreVo.getFinalScore()
            ), Duration.ofHours(6));
        }


        //调用远程服务，修改order表
//        CommunityOrder communityOrder = new CommunityOrder();
//        communityOrder.setCommented(true);
//        remoteOrderService.updateOrderDetail(comment.getOrderId(), communityOrder);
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
    @Test
    @Transactional
    public void test() {
        StpUtil.login(1L);
        UploadCommentVo uploadCommentVo = new UploadCommentVo();
        uploadCommentVo.setDescription("test");
        uploadCommentVo.setEfficiencyScore(5);
        uploadCommentVo.setQualityScore(5);
        uploadCommentVo.setCostEffectiveScore(5);
        uploadCommentVo.setWorkerId(1L);
        uploadCommentVo.setOrderId(1L);
        this.uploadComment(uploadCommentVo);
    }
}
