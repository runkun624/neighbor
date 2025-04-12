package com.deeplove.neighborhelp.pricingService.service.Impl;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.neighborhelp.pricing.serivce.api.constant.PricingConstants;
import com.deeplove.neighborhelp.pricing.serivce.api.domain.PriceSetting;
import com.deeplove.neighborhelp.pricing.serivce.api.vo.PricingRequestVo;
import com.deeplove.neighborhelp.pricingService.mapper.PriceSettingMapper;
import com.deeplove.neighborhelp.pricingService.service.IPricingService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PricingServiceImpl implements IPricingService {

    @Resource
    private PriceSettingMapper priceSettingMapper;

    @Autowired
    @Qualifier("stringObjectRedisTemplate")
    RedisTemplate<String,Object> redisTemplate;

    private static final String REDIS_PREFIX = "pricesetting:";

    @Override
    public Integer getMinFeeByCityCode(int cityCode) {
        String redisKey = REDIS_PREFIX + cityCode;

        // 1. 从 Redis 获取
        Object cachedValue = redisTemplate.opsForValue().get(redisKey);
        if (cachedValue != null) {
            return Integer.parseInt(cachedValue.toString()); // Redis 中返回的是字符串或 Long
        }

        // 2. Redis 未命中，从数据库查询
        LambdaQueryWrapper<PriceSetting> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PriceSetting::getCityCode, cityCode);
        PriceSetting priceSetting = priceSettingMapper.selectOne(queryWrapper);
        if (priceSetting != null) {
            // 3. 查询到数据库记录，写入 Redis，设置过期时间
            Integer minFee = priceSetting.getMinFee();
            redisTemplate.opsForValue().set(redisKey, minFee, Duration.ofHours(6));
            return minFee;
        }
        // 4. 数据库也无记录，返回-1
        return -1;
    }

    @Override
    public Long getPriceByGeohashAndTag(PricingRequestVo pricingRequestVo) {
        String geohash = pricingRequestVo.getGeohash();
        List<Long> tagIds = pricingRequestVo.getTagIds();
        Map<Long, Long> result = new HashMap<>();
        String redisKey = REDIS_PREFIX + geohash;

        // 从 Redis 获取缓存的数据
        Map<Object, Object> redisCache = redisTemplate.opsForHash().entries(redisKey);

        List<Long> missingTagIds = new ArrayList<>();

        for (Long tagId : tagIds) {
            String tagIdStr = tagId.toString();
            if (redisCache.containsKey(tagIdStr)) {
                result.put(tagId, Long.parseLong(redisCache.get(tagIdStr).toString()));
            } else {
                missingTagIds.add(tagId);
            }
        }

        // 查询 Redis 中缺失的 tagId 对应的均价，并更新 Redis
        if (!missingTagIds.isEmpty()) {
            Map<String, Long> toRedisMap = new HashMap<>();
            for (Long tagId : missingTagIds) {
                BigDecimal avgPrice = priceSettingMapper.getAvgPriceByGeohashAndTag(geohash, tagId, PricingConstants.AVG_DAYS);
                long value = avgPrice != null ? avgPrice.setScale(0, RoundingMode.HALF_UP).longValue() : 0L;
                result.put(tagId, value);
                toRedisMap.put(tagId.toString(), value);
            }
            // 批量写入 Redis 并设置过期时间
            redisTemplate.opsForHash().putAll(redisKey, toRedisMap);
            redisTemplate.expire(redisKey, Duration.ofMinutes(15));
        }

        // 计算平均值
        long total = result.values().stream().mapToLong(Long::longValue).sum();
        long count = result.size();
        Long average = count > 0 ? total / count : 0L;

        return average;
    }

    @Override
    public List<PriceSetting> getAllPriceSettings() {
        return priceSettingMapper.selectList(null); // 查询所有
    }

    @Override
    public void addPriceSetting(PriceSetting priceSetting) {
        Snowflake snowflake = IdUtil.getSnowflake();
        priceSetting.setId(snowflake.nextId());
        int result = priceSettingMapper.insert(priceSetting);
        if (result > 0) {
            // 写入 Redis
            String redisKey = REDIS_PREFIX + priceSetting.getCityCode();
            redisTemplate.opsForValue().set(redisKey, priceSetting.getMinFee(), Duration.ofHours(6));
        } else {
            throw new RuntimeException("插入价格设置失败");
        }
    }
    @Override
    public void updatePriceSettingByCityCode(int cityCode, Integer minFee) {
        // 查询现有记录
        PriceSetting existing = priceSettingMapper.selectOne(
                new LambdaQueryWrapper<PriceSetting>().eq(PriceSetting::getCityCode, cityCode)
        );
        if (existing != null) {
            existing.setMinFee(minFee);
            priceSettingMapper.updateById(existing);

            // 更新 Redis
            String redisKey = REDIS_PREFIX + cityCode;
            redisTemplate.opsForValue().set(redisKey, minFee, Duration.ofHours(6));
        }
    }

    @Override
    public void deletePriceSettingByCityCode(int cityCode) {
        priceSettingMapper.delete(new LambdaQueryWrapper<PriceSetting>()
                .eq(PriceSetting::getCityCode, cityCode));

        // 删除 Redis 缓存
        String redisKey = REDIS_PREFIX + cityCode;
        redisTemplate.delete(redisKey);
    }


}
