package com.deeplove.neighborhelp.recommendService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.deeplove.neighborhelp.recommendService.mapper.RecommendMapper;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.deeplove.neighborhelp.recommendService.util.RecommentUtil;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class RecommendServiceImpl extends ServiceImpl<RecommendMapper, Recommend> implements RecommendService {

    @Autowired
    private RecommendMapper recommendMapper;

    @Autowired
    private IUserClient iUserClient;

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
        Page<Recommend> recoomendPage = recommendMapper.selectPage(recommendPageQuery, wrapper);

        List<WorkRecommend> list = new ArrayList<>();
        List<Long> workidList = new ArrayList<>();
        for (Recommend recommend : recoomendPage.getRecords()) {
            long wordId = recommend.getId();
            workidList.add(wordId);

            WorkRecommend workRecommend = new WorkRecommend();
            workRecommend.setWorkerId(wordId);

            List<String> skillList = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                skillList.add("skill" + i);
            }
            workRecommend.setSkillNameList(skillList);
            list.add(workRecommend);
        }

        //绑定零工id和真实姓名
        List<UserInfoByIdVo> nameList = iUserClient.getUserListByIds(workidList).getData();
        for (int i = 0; i < list.size(); i++) {
            if (nameList != null && !nameList.isEmpty()) {
                list.get(i).setWorkerName(nameList.get(i).getRealName());
            } else {
                list.get(i).setWorkerName("");
            }
        }

        Page<WorkRecommend> workerIdDetailPage = new Page<>();
        workerIdDetailPage.setCurrent(recoomendPage.getCurrent());
        workerIdDetailPage.setSize(recoomendPage.getSize());
        workerIdDetailPage.setRecords(list);
        workerIdDetailPage.setTotal(recoomendPage.getTotal());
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
}
