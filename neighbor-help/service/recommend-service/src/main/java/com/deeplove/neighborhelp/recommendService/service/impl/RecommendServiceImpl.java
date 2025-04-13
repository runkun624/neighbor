package com.deeplove.neighborhelp.recommendService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.recommendService.domain.entity.Recommend;
import com.deeplove.neighborhelp.recommendService.interfaces.dto.response.WorkRecommend;
import com.deeplove.neighborhelp.recommendService.mapper.RecommendMapper;
import com.deeplove.neighborhelp.recommendService.service.RecommendService;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class RecommendServiceImpl extends ServiceImpl<RecommendMapper,Recommend> implements RecommendService {

    @Autowired
    private RecommendMapper recommendMapper;

    @Autowired
    private IUserClient iUserClient;

    /**
     * 根据用户id和邻工id查看是否存在记录
     *
     * @param userId
     * @param workId
     * @return
     */
    @Override
    public boolean existRecommend(long userId, long workId) {
        LambdaQueryWrapper<Recommend> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Recommend::getUserId, userId);
        queryWrapper.eq(Recommend::getWorkerId, workId);
        return !recommendMapper.selectList(queryWrapper).isEmpty();
    }

    @Override
    public Page<WorkRecommend> bindWorkerIdAndSkill(Page<Recommend> page1) {
        List<WorkRecommend> list = new ArrayList<>();
        List<Long> workidList = new ArrayList<>();
        for (Recommend recommend : page1.getRecords()) {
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
        workerIdDetailPage.setCurrent(page1.getCurrent());
        workerIdDetailPage.setSize(page1.getSize());
        workerIdDetailPage.setRecords(list);
        workerIdDetailPage.setTotal(page1.getTotal());
        return workerIdDetailPage;
    }
}
