package com.deeplove.neighborhelp.recommendService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.deeplove.neighborhelp.recommendService.mapper.RecommendMapper;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.deeplove.neighborhelp.recommendService.util.RecommentUtil;
import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;


@Service
public class RecommendServiceImpl extends ServiceImpl<RecommendMapper, Recommend> implements RecommendService {

    @Autowired
    private RecommendMapper recommendMapper;

    @Autowired
    private IUserClient iUserClient;

    @Autowired
    private RemoteSkillService remoteSkillService;

    /**
     * 根据用户id和邻工id查看是否存在记录
     *
     * @param workId
     * @return
     */
    @Override
    public boolean existRecommend(long workId) {
        long userId = RecommentUtil.getUserId();
        LambdaQueryWrapper<Recommend> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recommend::getUserId, userId);
        queryWrapper.eq(Recommend::getWorkerId, workId);
        return !recommendMapper.selectList(queryWrapper).isEmpty();
    }

    @Override
    public Page<WorkRecommend> bindWorkerIdAndSkill(int current, int size) {

        long userId = RecommentUtil.getUserId();
        Page<Recommend> recommendPageQuery = new Page<>(current, size);
        LambdaQueryWrapper<Recommend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Recommend::getUserId, userId);
        Page<Recommend> recommendPage = recommendMapper.selectPage(recommendPageQuery, wrapper);

        //获取用户推荐的邻工列表
        List<Recommend> recommendList = recommendPage.getRecords();
        //获取邻工列表
        List<Long> worderIdList = recommendList.stream().map(Recommend::getWorkerId).toList();
        List<LocalDateTime> updateTimeList = recommendList.stream().map(Recommend::getUpdateTime).toList();
        //获取邻工的信息，比如名字，电话号码等
        List<UserInfoByIdVo> nameList = iUserClient.getUserListByIds(worderIdList).getData();

        //获取邻工的技能列表撒
        List<TagListVo> skillList = remoteSkillService.getSkillTagsByIdList(worderIdList).getData();
        //定义返回的推荐邻工信息的列表
        List<WorkRecommend> list = new ArrayList<>();
        IntStream.range(0, worderIdList.size()).forEach(index -> {
            UserInfoByIdVo user = nameList.get(index);
            TagListVo tagList = skillList.get(index);
            List<String> skillName = tagList.getTags().stream().map(TagVo::getTagName).toList();
            WorkRecommend workRecommend = new WorkRecommend();
            workRecommend.setWorkerId(recommendList.get(index).getWorkerId());
            workRecommend.setWorkerName(user != null ? user.getRealName() : "");
            workRecommend.setPhoneNumber(user != null ? user.getPhoneNumber() : "");
            workRecommend.setSkillNameList(skillName);
            workRecommend.setUpdateTime(updateTimeList.get(index).toString());
            list.add(workRecommend);
        });

        Page<WorkRecommend> workerIdDetailPage = new Page<>();
        workerIdDetailPage.setCurrent(recommendPage.getCurrent());
        workerIdDetailPage.setSize(recommendPage.getSize());
        workerIdDetailPage.setRecords(list);
        workerIdDetailPage.setTotal(recommendPage.getTotal());
        return workerIdDetailPage;
    }

    /**
     * 取消推荐
     *
     * @param worderId
     * @return
     */
    @Override
    public boolean cancelRecommend(long worderId) {
        long userId = RecommentUtil.getUserId();
        LambdaQueryWrapper<Recommend> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recommend::getUserId, userId);
        queryWrapper.eq(Recommend::getWorkerId, worderId);
        return recommendMapper.delete(queryWrapper) == 1;
    }

    /**
     * 添加推荐
     *
     * @param worderId
     * @return
     */
    @Override
    public boolean addRecommend(long worderId) {
        long userId = RecommentUtil.getUserId();
        Recommend recommend = new Recommend();
        recommend.setUserId(userId);
        recommend.setWorkerId(worderId);
        return recommendMapper.insert(recommend) == 1;
    }

    @Override
    public long getRecommendCounts(long workerId) {
        LambdaQueryWrapper<Recommend> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recommend::getWorkerId, workerId);
        return recommendMapper.selectCount(queryWrapper);
    }
}
