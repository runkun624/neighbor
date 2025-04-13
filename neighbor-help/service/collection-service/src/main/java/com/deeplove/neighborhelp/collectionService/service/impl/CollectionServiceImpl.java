package com.deeplove.neighborhelp.collectionService.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;
import com.deeplove.neighborhelp.collectionService.mapper.CollectionMapper;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserInfoByIdVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CollectionServiceImpl extends ServiceImpl<CollectionMapper, Collection> implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;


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
    public boolean existCollection(long userId, long workId) {
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, userId);
        queryWrapper.eq(Collection::getWorkerId, workId);
        return !collectionMapper.selectList(queryWrapper).isEmpty();
    }

    @Override
    public Page<WorkerIdDetail> bindWorkerIdAndSkill(Page<Collection> page1) {
        List<WorkerIdDetail> list = new ArrayList<>();
        List<Long> workidList = new ArrayList<>();
        for (Collection collection : page1.getRecords()) {
            //获取查询到的邻工id
            long wordId = collection.getId();
            //添加到list中,用以调用查询姓名,查询技能列表使用
            workidList.add(wordId);

            WorkerIdDetail workerIdDetail = new WorkerIdDetail();
            workerIdDetail.setWorkerId(wordId);

            //TODO 根据用户id列表获取技能列表
            List<String> skillList = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                skillList.add("skill" + i);
            }

            workerIdDetail.setSkillNameList(skillList);
            list.add(workerIdDetail);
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

        Page<WorkerIdDetail> workerIdDetailPage = new Page<>();
        workerIdDetailPage.setCurrent(page1.getCurrent());
        workerIdDetailPage.setSize(page1.getSize());
        workerIdDetailPage.setRecords(list);
        workerIdDetailPage.setTotal(page1.getTotal());
        return null;
    }
}
