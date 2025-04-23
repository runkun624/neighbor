package com.deeplove.neighborhelp.collectionService.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.deeplove.neighborhelp.collectionService.domain.entity.Collection;
import com.deeplove.neighborhelp.collectionService.interfaces.dto.response.WorkerIdDetail;
import com.deeplove.neighborhelp.collectionService.mapper.CollectionMapper;
import com.deeplove.neighborhelp.collectionService.service.CollectionService;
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
import java.util.stream.IntStream;

@Service
public class CollectionServiceImpl extends ServiceImpl<CollectionMapper, Collection> implements CollectionService {

    @Autowired
    private CollectionMapper collectionMapper;

    @Autowired
    private IUserClient iUserClient;

    @Autowired
    private RemoteSkillService remoteSkillService;

    /**
     * 根据用户id和邻工id查看是否存在记录
     *
     * @param workerId 邻工id
     * @return
     */
    @Override
    public boolean existCollection(long workerId) {
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, StpUtil.getLoginIdAsLong());
        queryWrapper.eq(Collection::getWorkerId, workerId);
        return collectionMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public Page<WorkerIdDetail> getWorkerIdDetails(int current, int size) {
        Page<Collection> recommendPageQuery = new Page<>(current, size);
        LambdaQueryWrapper<Collection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Collection::getUserId, StpUtil.getLoginIdAsLong());
        Page<Collection> recommendPage = collectionMapper.selectPage(recommendPageQuery, wrapper);

        //获取用户收藏的邻工列表
        List<Collection> collectionList = recommendPage.getRecords();
        //获取邻工列表
        List<Long> worderIdList = collectionList.stream().map(Collection::getWorkerId).toList();
        List<LocalDateTime> updateTimeList = collectionList.stream().map(Collection::getUpdateTime).toList();
        //获取邻工的信息，比如名字，电话号码等
        List<UserInfoByIdVo> nameList = iUserClient.getUserListByIds(worderIdList).getData();

        //获取邻工的技能列表撒
        List<TagListVo> skillList = remoteSkillService.getSkillTagsByIdList(worderIdList).getData();
        //定义返回的收藏邻工信息的列表
        List<WorkerIdDetail> list = new ArrayList<>();
        IntStream.range(0, worderIdList.size()).forEach(index -> {
            UserInfoByIdVo user = nameList.get(index);
            TagListVo tagList = skillList.get(index);
            List<String> skillName = tagList.getTags().stream().map(TagVo::getTagName).toList();
            WorkerIdDetail workRecommend = new WorkerIdDetail();
            workRecommend.setWorkerId(collectionList.get(index).getWorkerId());
            workRecommend.setWorkerName(user != null ? user.getRealName() : "");
            workRecommend.setWorkerPhone(user != null ? user.getPhoneNumber() : "");
            workRecommend.setSkillNameList(skillName);
            workRecommend.setUpdateTime(updateTimeList.get(index).toString());
            list.add(workRecommend);
        });

        Page<WorkerIdDetail> workerIdDetailPage = new Page<>();
        workerIdDetailPage.setCurrent(recommendPage.getCurrent());
        workerIdDetailPage.setSize(recommendPage.getSize());
        workerIdDetailPage.setRecords(list);
        workerIdDetailPage.setTotal(recommendPage.getTotal());
        return workerIdDetailPage;

    }

    /**
     * 添加收藏
     *
     * @param workerId
     * @return
     */
    @Override
    public boolean addCollection(long workerId) {
        Collection collection = new Collection();
        collection.setUserId(StpUtil.getLoginIdAsLong());
        collection.setWorkerId(workerId);
        return collectionMapper.insert(collection) == 1;
    }

    @Override
    public boolean cancelCollection(long workerId) {
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getUserId, StpUtil.getLoginIdAsLong());
        queryWrapper.eq(Collection::getWorkerId, workerId);
        return collectionMapper.delete(queryWrapper) == 1;
    }

    @Override
    public long getCollectionCount(long workerId) {
        LambdaQueryWrapper<Collection> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collection::getWorkerId, workerId);
        return collectionMapper.selectCount(queryWrapper);
    }
}
