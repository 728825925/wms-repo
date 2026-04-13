package com.yueshu.core.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yueshu.core.common.LogFormat;
import com.yueshu.core.common.PageQuery;
import com.yueshu.core.common.PageResult;
import com.yueshu.core.system.annotation.Meta;
import com.yueshu.core.system.domain.base.BaseDO;
import com.yueshu.core.system.domain.dto.DictItemDTO;
import com.yueshu.core.system.domain.entity.DictItemDO;
import com.yueshu.core.system.domain.entity.DictTypeDO;
import com.yueshu.core.system.mapper.DictItemMapper;
import com.yueshu.core.system.mapper.DictTypeMapper;
import com.yueshu.core.system.service.DictItemService;
import com.yueshu.core.util.PageUtils;
import com.yueshu.core.util.RedisCacheUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@EnableScheduling
public class DictItemServiceImpl implements DictItemService {
    @Autowired
    private DictItemMapper dictItemMapper;
    @Autowired
    private DictTypeMapper dictTypeMapper;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    @Qualifier("initTaskExecutor")
    private Executor taskExecutor;

    private static final Logger log = LoggerFactory.getLogger(DictItemServiceImpl.class);

    public static final String CACHE_KAY = "dict:item:";

    @Override
    public PageResult<DictItemDO> listDictItem(PageQuery<DictItemDO> query) {
        return PageUtils.buildPage(query, dictItemMapper::selectPage);
    }


    @Override
    public Map<String, List<DictItemDO>> listByTypeCodes(List<String> typeCodes) {
        Function<List<String>, Map<String, List<DictItemDO>>> dbDataFunction = (missedKeys) -> {
            List<DictTypeDO> dictTypes = dictTypeMapper.selectList(new LambdaQueryWrapper<DictTypeDO>().in(DictTypeDO::getTypeCode, missedKeys));
            if (dictTypes.isEmpty()) {
                // 直接返回空值 增加容错 减少报错
                return new HashMap<>();
                //            Assert.isTrue(dictTypes.size() == missedKeys.size(), ResultCode.PARAMETER_NO_DATA);
            }
            Map<Long, String> idToTypeCodeMap = dictTypes.stream().collect(Collectors.toMap(BaseDO::getId, DictTypeDO::getTypeCode));
            List<DictItemDO> dictItems = dictItemMapper.selectList(new LambdaQueryWrapper<DictItemDO>().in(DictItemDO::getTypeId, idToTypeCodeMap.keySet()));
            return dictItems.stream().collect(Collectors.groupingBy(item -> idToTypeCodeMap.get(item.getTypeId())));
        };
        return RedisCacheUtils.getListByKeys(CACHE_KAY, typeCodes, dbDataFunction, DictItemDO.class);
    }

    @Override
    public void add(DictItemDTO dto) {
        DictItemDO dictItemDO = new DictItemDO();
        BeanUtils.copyProperties(dto, dictItemDO);
        dictItemMapper.insert(dictItemDO);
        DictTypeDO dictTypeDO = dictTypeMapper.selectById(dto.getTypeId());
        String typeCode = dictTypeDO.getTypeCode();
        this.listByTypeCodes(Collections.singletonList(typeCode));
    }

    @Override
    @Transactional
    public void update(DictItemDTO dto) {
        DictItemDO dictItemDO = dictItemMapper.selectById(dto.getId());
        BeanUtils.copyProperties(dto, dictItemDO);
        dictItemMapper.updateById(dictItemDO);
        Long typeId = dictItemMapper.selectById(dto.getId()).getTypeId();
        clearDictCacheByTypeId(typeId);
        DictTypeDO dictTypeDO = dictTypeMapper.selectById(typeId);
        String typeCode = dictTypeDO.getTypeCode();
        this.listByTypeCodes(Collections.singletonList(typeCode));
    }

    @Override
    @Transactional
    public void delete(List<Long> ids) {
        List<DictItemDO> dictItemDOS = dictItemMapper.selectBatchIds(ids);
        List<Long> typeIdList = dictItemDOS.stream().map(DictItemDO::getTypeId).toList();
        dictItemMapper.deleteByIds(ids);
        typeIdList.forEach(this::clearDictCacheByTypeId);
    }

    @Transactional
    public void preloadAllDictItemsToRedis() {
        CompletableFuture.runAsync(() -> {
            try {
                List<DictTypeDO> allTypes = dictTypeMapper.selectList(null);
                Map<Long, List<DictItemDO>> itemMapByTypeId = dictItemMapper.selectList(new LambdaQueryWrapper<DictItemDO>().orderByAsc(DictItemDO::getSort)).stream().collect(Collectors.groupingBy(DictItemDO::getTypeId));

                allTypes.forEach(item -> {
                    String typeCode = item.getTypeCode();
                    String cacheKey = "dict:item:" + typeCode;
                    List<DictItemDO> items = itemMapByTypeId.getOrDefault(item.getId(), new ArrayList<>()).stream().sorted(Comparator.comparing(DictItemDO::getSort)).toList();

                    redisTemplate.opsForValue().set(cacheKey, items, Duration.ofHours(1));
                });
                log.info(LogFormat.buildSysInfo("更新字典数据到Redis成功"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, taskExecutor);
    }

    /**
     * 每30分钟刷新一次所有字典项缓存
     */
    @Scheduled(cron = "0 0/30 * * * ?")
    public void scheduledRefreshDictCache() {
        preloadAllDictItemsToRedis();
    }

    /**
     * 每10分钟检查一次字典项缓存健康状况
     */
    @Scheduled(cron = "0 0/10 * * * ?") // 每10分钟检查一次
    public void checkDictCacheHealth() {
        List<DictTypeDO> allTypes = dictTypeMapper.selectList(null);
        for (DictTypeDO type : allTypes) {
            String cacheKey = "dict:item:" + type.getTypeCode();
            Boolean exists = redisTemplate.hasKey(cacheKey);
            if (Boolean.FALSE.equals(exists)) {
                log.warn("字典项缓存缺失，类型编码：{}", type.getTypeCode());
                // 可在此处触发告警（如邮件、钉钉等）
            } else {
                Long expire = redisTemplate.getExpire(cacheKey); // 单位：秒
                if (expire != null && expire < 600) { // 剩余10分钟以内
                    log.warn("字典项缓存即将过期，类型编码：{}，剩余{}秒", type.getTypeCode(), expire);
                }
            }
        }
    }

    private void collectDictTypes(Object data, Set<String> dictTypes) {
        if (data == null) return;
        if (data instanceof Collection<?> col) {
            for (Object item : col) collectDictTypes(item, dictTypes);
        } else if (data.getClass().isArray()) {
            int len = java.lang.reflect.Array.getLength(data);
            for (int i = 0; i < len; i++) {
                Object item = java.lang.reflect.Array.get(data, i);
                collectDictTypes(item, dictTypes);
            }
        } else {
            for (Field field : data.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(Meta.class)) {
                    Meta meta = field.getAnnotation(Meta.class);
                    dictTypes.add(meta.dictCode());
                }
            }
        }
    }

    private void clearDictCacheByTypeId(Long typeId) {
        DictTypeDO type = dictTypeMapper.selectById(typeId);
        if (type != null) {
            String cacheKey = "dict:item:" + type.getTypeCode();
            redisTemplate.delete(cacheKey);
        }
    }
} 