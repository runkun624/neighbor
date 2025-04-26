package com.deeplove.neighborhelp.ordermatchservice.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.deeplove.community.common.core.exceptionhandle.exceptions.OrderOperateFailException;
import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.community.common.core.type.Gender;
import com.deeplove.community.common.core.type.OrderStatus;
import com.deeplove.community.common.core.utils.NumberParseUtils;
import com.deeplove.neighborhelp.comment.service.api.RemoteCommentService;
import com.deeplove.neighborhelp.comment.service.api.vo.UserCommentScoreVo;
import com.deeplove.neighborhelp.order.service.api.RemoteOrderService;
import com.deeplove.neighborhelp.order.service.api.constant.OrderConstant;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderTag;
import com.deeplove.neighborhelp.ordermatch.service.api.model.CommunityOrderVo;
import com.deeplove.neighborhelp.ordermatch.service.api.model.MatchWorkerInput;
import com.deeplove.neighborhelp.ordermatch.service.api.model.WorkerVo;
import com.deeplove.neighborhelp.ordermatchservice.service.IOrderMatchService;
import com.deeplove.neighborhelp.ordermatchservice.util.OrderMatchUtil;
import com.deeplove.neighborhelp.skillService.domain.vo.TagListVo;
import com.deeplove.neighborhelp.skillService.domain.vo.TagVo;
import com.deeplove.neighborhelp.skillService.interfaces.feignClient.RemoteSkillService;
import com.deeplove.neighborhelp.userService.domain.entity.UserAddress;
import com.deeplove.neighborhelp.userService.infrastructure.feignClient.IUserClient;
import com.deeplove.neighborhelp.userService.interfaces.vo.UserProfileVo;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static com.deeplove.neighborhelp.ordermatch.service.api.constant.OrderMatchConstant.*;

/**
 * @Author wangxinran1
 * @Date 2025/3/23 11:10
 **/
@Slf4j
@Service
public class OrderMatchServiceImpl implements IOrderMatchService {
    @Autowired
    RedisService redisService;

    @Autowired
    RemoteOrderService remoteOrderService;

    @Autowired
    IUserClient userClient;

    @Autowired
    RemoteCommentService commentService;

    @Autowired
    RemoteSkillService skillService;

    @Override
    public List<CommunityOrderVo> getNearbyOrderList(int level, String centGeoHash) {
        long userId = StpUtil.getLoginIdAsLong();
        if (userId == 0) {
            throw new OrderOperateFailException(ApiResponse.USER_NOT_FOUND);
        }
        List<CommunityOrderVo> orderVoList = getOrderVoList(centGeoHash, level, userId);
        if(orderVoList.isEmpty()){
            return new ArrayList<>();
        }
        orderVoList = orderVoList.stream().collect(Collectors.collectingAndThen(Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(CommunityOrderVo::getOrderId))),ArrayList::new));
        orderVoList.sort(Comparator.comparingDouble(CommunityOrderVo::getOrderStatus));
        return orderVoList;
    }

    @Override
    public Map<String, List<WorkerVo>> getNearbyWorkerList(int level, String centGeoHash) {
        String prefix = centGeoHash.substring(0, GEO_LEVEL_NUM - level);
        String geoWorkerRedisKey = WORKER_MATCH_REDIS_GEO_PREFIX + prefix;
        List<WorkerVo> workerVos = getWorkVoFromRedis(geoWorkerRedisKey);
        if (!CollectionUtils.isEmpty(workerVos)) {
            return workerVos.stream()
                    .collect(Collectors.groupingBy(WorkerVo::getGeoHash));
        }
        // 1 调用用户模块接口，获取附近的用户
        Map<String, List<UserProfileVo>> userMap = userClient.getNearbyUser(level, centGeoHash).getData();
        if (CollectionUtils.isEmpty(userMap)) {
            return new HashMap<>();
        }
        // 组装workervo
        Map<String, List<WorkerVo>> result = new HashMap<>();
        userMap.forEach((geohash, userList) -> {
            List<WorkerVo> workerVoList = userList.stream().map(this::createWorkerVO).toList();
            result.put(geohash, workerVoList);
            redisService.addWithPrefix(prefix, geohash.substring(prefix.length()), result);//和上面get的key不一样。写错了？前缀是不是应该用WORKER_MATCH_REDIS_GEO_PREFIX？
        });
        Map<Long, WorkerVo> workerVoMap = result.values().stream().flatMap(Collection::stream).collect(Collectors.toMap(WorkerVo::getUserId, worker -> worker, (oldVal, newVal) -> oldVal));
        Set<Long> userIds = workerVoMap.keySet();
        List<Long> userIdList = new ArrayList<>(userIds);
        List<TagListVo> skillList = skillService.getSkillTagsByIdList(userIdList).getData();
        skillList.forEach(tagListVo -> {
            workerVoMap.get(tagListVo.getUserId()).setSkills(tagListVo.getTags().stream().map(TagVo::getTagName).collect(Collectors.toList()));
        });
        return result;
    }

    private WorkerVo createWorkerVO(UserProfileVo user) {
        if (user == null) {
            return null;
        }
        UserCommentScoreVo userCommentScoreVo = commentService.getCommentScoreByUserId(user.getUserId()).getData();
        return WorkerVo.builder()
                .userId(user.getUserId())
                .userName(user.getRealName())
                .sex(user.getSex())
                .age(String.valueOf(user.getAge()))
                .avatar(user.getAvatar())
                .distance(getDistance(user.getAddresses()))
                .finalScore(userCommentScoreVo != null ? userCommentScoreVo.getFinalScore() : BigDecimal.ZERO)
                .skills(getSkills(user.getUserId()))
                .phone(user.getPhone())
                .build();
    }

    private List<String> getSkills(Long userId) {
        List<TagVo> skills = skillService.getSkillsByUserId(userId).getData();
        if (CollectionUtils.isEmpty(skills)) {
            return new ArrayList<>();
        }
        return skills.stream().map(TagVo::getTagName).collect(Collectors.toList());
    }

    private Double[] getDistance(UserAddress userAddress) {
        if (userAddress == null || userAddress.getLatitude() == null || userAddress.getLongitude() == null) {
            return new Double[2];
        }
        Double[] result = new Double[2];
        result[0] = NumberParseUtils.parseDouble(userAddress.getLongitude());
        result[1] = NumberParseUtils.parseDouble(userAddress.getLatitude());
        return result;
    }

    @Override
    public List<WorkerVo> getMatchWorkerList(MatchWorkerInput matchInput) {
        // 根据文档暂时按照最大距离处理，即取level为3的geohash前缀，默认按照距离排序，
        // 为广播订单推荐邻工，返回前3个即可
        Map<String, List<WorkerVo>> workerMap = getNearbyWorkerList(3, matchInput.getGeoHash());
        if (workerMap == null || workerMap.isEmpty()) {
            return new ArrayList<>();
        }
        // 去重
        List<WorkerVo> workerVoList = workerMap.values().stream().flatMap(Collection::stream)
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(WorkerVo::getUserId, worker -> worker, (oldValue, newValue) -> oldValue),
                        map -> new ArrayList<>(map.values())
                ));
        // 根据skill 、comment、distance排序
        workerVoList.sort(Comparator.comparingDouble(worker -> getMatchSortScore(worker, matchInput)));
        Collections.reverse(workerVoList);
        if (workerVoList.size() > 3) {
            workerVoList = workerVoList.subList(0, 3);
        }
        return workerVoList;
    }

    @Override
    public Map<Long, WorkerVo> getWorkerVo(List<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            throw new OrderOperateFailException(ApiResponse.USER_NOT_FOUND);
        }
        return idList.stream().map(user -> createWorkerVO(userClient.getUserPublicProfile(user).getData()))
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(WorkerVo::getUserId, user -> user, (key1, key2) -> key1));
    }

    private double getMatchSortScore(WorkerVo worker, MatchWorkerInput matchInput) {
        List<String> skill = new ArrayList<>(worker.getSkills());
        skill.retainAll(matchInput.getSkills());
        int skillScore = skill.size();
        double prefixLength = (double) commonPrefixLength(worker.getGeoHash(), matchInput.getGeoHash()) / OrderConstant.GEO_HASH_LENGTH;
        BigDecimal score = worker.getFinalScore();
        //评判公式是否合理？业务待确定
        return skillScore * prefixLength * score.doubleValue();
    }

    private List<WorkerVo> getWorkVoFromRedis(String geoWorkerRedisKey) {
        return redisService.getValuesByPrefix(geoWorkerRedisKey);
    }

    private List<CommunityOrderVo> getOrderVoList(String centGeoHash, int level, long userId) {
        // 1 从缓存中获取
        String prefix = centGeoHash.substring(0, GEO_LEVEL_NUM - level);
        String geoOrderRedisKey = ORDER_MATCH_REDIS_GEO_PREFIX + prefix;
        List<CommunityOrderVo> orderVoList = getOrderFromRedis(geoOrderRedisKey, userId);
        if (!CollectionUtils.isEmpty(orderVoList)) {
            return orderVoList;
        }
        // 2 从订单管理模块接口查询，
        orderVoList = getOrderFromOrderService(userId, centGeoHash, level);
        if (!CollectionUtils.isEmpty(orderVoList)) {
            redisService.setCacheSet(geoOrderRedisKey, orderVoList.stream()
                    .map(CommunityOrderVo::getOrderId).collect(Collectors.toSet()));
        }
        return CollectionUtils.isEmpty(orderVoList) ? new ArrayList<>() : orderVoList;
    }

    private List<CommunityOrderVo> getOrderFromOrderService(long userId, String centGeoHash, int level) {
        // 包含两部分，一部分定向订单，一部分附近匹配订单，
        List<OrderDetail> directOrderList = remoteOrderService.getDirectOrderList(userId).getData();
        // 匹配订单需要根据worker属性过滤
        List<OrderDetail> nearbyOrderList = remoteOrderService.getNearbyOrderList(userId, centGeoHash, level).getData();
        UserProfileVo user = userClient.getUserPublicProfile(userId).getData();
        nearbyOrderList = filterMatchOrder(nearbyOrderList, user);
        //返回的nearbyOrderList为不可变列表，使用removeIf会报错UnsupportedOperationException，将nearbyOrderList转为可变列表-zy 2025/04/24
        List<OrderDetail> newNearbyOrderList = new ArrayList<>(nearbyOrderList);
        newNearbyOrderList.removeIf(orderDetail ->orderDetail.getOrderStatus() != OrderStatus.PUBLISHED.getStatus());
        List<CommunityOrderVo> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(directOrderList)) {
            result.addAll(directOrderList.stream().map(OrderMatchUtil::getCommunityOrderVo).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(newNearbyOrderList)) {
            result.addAll(newNearbyOrderList.stream().map(OrderMatchUtil::getCommunityOrderVo).collect(Collectors.toList()));
        }
        return result;
    }

    private List<OrderDetail> filterMatchOrder(List<OrderDetail> nearbyOrderList, UserProfileVo user) {
        if (nearbyOrderList == null || nearbyOrderList.isEmpty()) {
            return new ArrayList<>();
        }
        // 先不缓存了，找不到更新时机
        // 性别直接过滤
        nearbyOrderList = nearbyOrderList.stream().filter(orderDetail -> filterSex(orderDetail, user))
                .toList();
        // age tag  rate 如果滤完没有了，需要回退
        List<OrderDetail> result = nearbyOrderList.stream().filter(orderDetail -> tryFilterPrefer(orderDetail, user)).toList();
        if (CollectionUtils.isEmpty(result)) {
            result = nearbyOrderList;
        }
        return result;
    }


    private boolean tryFilterPrefer(OrderDetail orderDetail, UserProfileVo user) {
        // 过滤年龄
        int age = user.getAge();
        if (age < orderDetail.getPreferMinAge() || age > orderDetail.getPreferMaxAge()) {
            return false;
        }
        UserCommentScoreVo userCommentScoreVo = commentService.getCommentScoreByUserId(user.getUserId()).getData();
        BigDecimal score = BigDecimal.ZERO;
        if (userCommentScoreVo != null) {
            score = userCommentScoreVo.getFinalScore();
        }

        if (score == null || score.intValue() < orderDetail.getPreferMinRate()) {
            return false;
        }
        List<OrderTag> orderTags = remoteOrderService.getOrderTagListByOrder(orderDetail.getId()).getData();
        if (CollectionUtils.isEmpty(orderTags)) {
            return true;
        }
        List<TagVo> skillDetails = skillService.getSkillsByUserId(user.getUserId()).getData();
        if (CollectionUtils.isEmpty(skillDetails)) {
            return false;
        }
        // 邻工具备订单的一个技能即可
        return orderTags.stream().anyMatch(orderTag -> skillDetails.stream()
                .anyMatch(workerSkill -> Objects.equals(workerSkill.getTagName(),
                        orderTag.getTagName())));
    }

    private boolean filterSex(OrderDetail orderDetail, UserProfileVo user) {
        if (orderDetail.getBroadcast() != null && !orderDetail.getBroadcast()) {
            return true;
        }
        if (orderDetail.getPreferGender() != null && orderDetail.getPreferGender() != Gender.none) {
            if (orderDetail.getPreferGender().getValue() == Integer.parseInt(user.getSex())) {
                return false;
            }
        }
        return true;
    }

    /**
     * 前缀匹配key
     *
     * @param geoOrder 前缀
     * @param userId
     * @return
     */
    private List<CommunityOrderVo> getOrderFromRedis(String geoOrder, long userId) {
        Set<Long> orderIdList = redisService.getCacheSet(geoOrder);
        if (CollectionUtils.isEmpty(orderIdList)) {
            return List.of();
        }
        redisService.setCacheSet(geoOrder, orderIdList.stream().collect(Collectors.toSet()));
        List<OrderDetail> orders = remoteOrderService.getOrderListByIdList(orderIdList.stream().toList()).getData();
        if (CollectionUtils.isEmpty(orders)) {
            return List.of();
        }
        orders = filterMatchOrder(orders, userClient.getUserPublicProfile(userId).getData());
        return orders.stream().map(OrderMatchUtil::getCommunityOrderVo).collect(Collectors.toList());
    }

    public static int commonPrefixLength(String s1, String s2) {
        int minLength = Math.min(s1.length(), s2.length());
        int commonLength = 0;

        for (int i = 0; i < minLength; i++) {
            if (s1.charAt(i) == s2.charAt(i)) {
                commonLength++;
            } else {
                break;
            }
        }
        return commonLength;
    }
}
