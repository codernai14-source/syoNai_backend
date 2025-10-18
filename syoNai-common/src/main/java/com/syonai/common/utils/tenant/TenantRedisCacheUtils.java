package com.syonai.common.utils.tenant;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis租户缓存工具类，用于管理租户配置和租户表缓存
 *
 * @author lyq
 * @since 2025-10-17
 */
@Slf4j
@Component
public class TenantRedisCacheUtils {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 租户配置缓存键前缀
     */
    private static final String TENANT_CONFIG_PREFIX = "tenant:config:";
    
    /**
     * 租户表缓存键前缀
     */
    private static final String TENANT_TABLE_PREFIX = "tenant:table:";
    
    /**
     * 租户配置集合键
     */
    private static final String TENANT_CONFIG_SET_KEY = "tenant:config:set";
    
    /**
     * 租户表集合键
     */
    private static final String TENANT_TABLE_SET_KEY = "tenant:table:set";
    
    /**
     * 缓存过期时间（单位：秒）
     */
    private static final long CACHE_EXPIRE_TIME = 24 * 60 * 60; // 24小时

    /**
     * 添加跳过租户隔离配置
     *
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public void addSkipTenantConfig(String configType, String configValue) {
        if (configType != null && configValue != null) {
            String key = TENANT_CONFIG_PREFIX + configType + ":" + configValue;
            redisTemplate.opsForValue().set(key, "1", CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            redisTemplate.opsForSet().add(TENANT_CONFIG_SET_KEY, key);
            redisTemplate.expire(TENANT_CONFIG_SET_KEY, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            log.debug("添加跳过租户隔离配置: {}:{}", configType, configValue);
        }
    }

    /**
     * 移除跳过租户隔离配置
     *
     * @param configType 配置类型
     * @param configValue 配置值
     */
    public void removeSkipTenantConfig(String configType, String configValue) {
        if (configType != null && configValue != null) {
            String key = TENANT_CONFIG_PREFIX + configType + ":" + configValue;
            redisTemplate.delete(key);
            redisTemplate.opsForSet().remove(TENANT_CONFIG_SET_KEY, key);
            log.debug("移除跳过租户隔离配置: {}:{}", configType, configValue);
        }
    }

    /**
     * 判断是否跳过租户隔离
     *
     * @param configType 配置类型
     * @param configValue 配置值
     * @return 是否跳过租户隔离
     */
    public boolean isSkipTenantConfig(String configType, String configValue) {
        if (configType == null || configValue == null) {
            return false;
        }
        String key = TENANT_CONFIG_PREFIX + configType + ":" + configValue;
        return redisTemplate.hasKey(key);
    }

    /**
     * 获取所有跳过租户隔离的配置
     *
     * @return 配置键集合
     */
    public Set<String> getAllSkipTenantConfigs() {
        Set<Object> members = redisTemplate.opsForSet().members(TENANT_CONFIG_SET_KEY);
        Set<String> result = new HashSet<>();
        if (members != null) {
            for (Object member : members) {
                if (member instanceof String) {
                    result.add((String) member);
                }
            }
        }
        return result;
    }

    /**
     * 清空所有跳过租户隔离的配置
     */
    public void clearSkipTenantConfigs() {
        Set<String> keys = getAllSkipTenantConfigs();
        if (!keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        redisTemplate.delete(TENANT_CONFIG_SET_KEY);
        log.debug("清空所有跳过租户隔离的配置");
    }

    /**
     * 添加需要租户隔离的表
     *
     * @param tableName 表名
     */
    public void addTenantTable(String tableName) {
        if (tableName != null && !tableName.trim().isEmpty()) {
            String key = TENANT_TABLE_PREFIX + tableName;
            redisTemplate.opsForValue().set(key, "1", CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            redisTemplate.opsForSet().add(TENANT_TABLE_SET_KEY, key);
            redisTemplate.expire(TENANT_TABLE_SET_KEY, CACHE_EXPIRE_TIME, TimeUnit.SECONDS);
            log.debug("添加租户表: {}", tableName);
        }
    }

    /**
     * 移除需要租户隔离的表
     *
     * @param tableName 表名
     */
    public void removeTenantTable(String tableName) {
        if (tableName != null) {
            String key = TENANT_TABLE_PREFIX + tableName;
            redisTemplate.delete(key);
            redisTemplate.opsForSet().remove(TENANT_TABLE_SET_KEY, key);
            log.debug("移除租户表: {}", tableName);
        }
    }

    /**
     * 判断表是否需要租户隔离
     *
     * @param tableName 表名
     * @return 是否需要租户隔离
     */
    public boolean isTenantTable(String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            return false;
        }
        String key = TENANT_TABLE_PREFIX + tableName;
        return redisTemplate.hasKey(key);
    }

    /**
     * 获取所有需要租户隔离的表
     *
     * @return 表名集合
     */
    public Set<String> getAllTenantTables() {
        Set<Object> members = redisTemplate.opsForSet().members(TENANT_TABLE_SET_KEY);
        Set<String> result = new HashSet<>();
        if (members != null) {
            for (Object member : members) {
                if (member instanceof String) {
                    String key = (String) member;
                    // 移除前缀，获取表名
                    if (key.startsWith(TENANT_TABLE_PREFIX)) {
                        result.add(key.substring(TENANT_TABLE_PREFIX.length()));
                    }
                }
            }
        }
        return result;
    }

    /**
     * 清空所有需要租户隔离的表
     */
    public void clearTenantTables() {
        Set<String> keys = getAllTenantTables();
        if (!keys.isEmpty()) {
            // 添加前缀，形成完整的键
            Set<String> fullKeys = new HashSet<>();
            for (String tableName : keys) {
                fullKeys.add(TENANT_TABLE_PREFIX + tableName);
            }
            redisTemplate.delete(fullKeys);
        }
        redisTemplate.delete(TENANT_TABLE_SET_KEY);
        log.debug("清空所有需要租户隔离的表");
    }

    /**
     * 从租户配置对象列表加载配置到缓存
     *
     * @param configList 租户配置对象列表
     */
    public void loadTenantConfigs(List<?> configList) {
        if (configList == null || configList.isEmpty()) {
            return;
        }
        
        try {
            // 将对象转换为JSON字符串，再解析为Map列表
            String json = objectMapper.writeValueAsString(configList);
            List<java.util.Map<String, Object>> configMaps = objectMapper.readValue(json, 
                new TypeReference<List<java.util.Map<String, Object>>>() {});
            
            // 清空现有配置
            clearSkipTenantConfigs();
            
            // 加载新配置
            for (java.util.Map<String, Object> configMap : configMaps) {
                Object configType = configMap.get("configType");
                Object configValue = configMap.get("configValue");
                Object status = configMap.get("status");
                
                if (configType != null && configValue != null && 
                    Integer.valueOf(1).equals(status)) {
                    addSkipTenantConfig(configType.toString(), configValue.toString());
                }
            }
            
            log.info("租户配置缓存加载成功，共加载{}条配置", configList.size());
        } catch (JsonProcessingException e) {
            log.error("租户配置缓存加载失败", e);
        }
    }

    /**
     * 从表名列表加载表到缓存
     *
     * @param tableList 表名列表
     */
    public void loadTenantTables(List<String> tableList) {
        if (tableList == null || tableList.isEmpty()) {
            return;
        }
        
        // 清空现有表
        clearTenantTables();
        
        // 加载新表
        for (String tableName : tableList) {
            if (tableName != null && !tableName.trim().isEmpty()) {
                addTenantTable(tableName);
            }
        }
        
        log.info("租户表缓存加载成功，共加载{}张表", tableList.size());
    }

    /**
     * 清空所有租户相关缓存
     */
    public void clearAll() {
        clearSkipTenantConfigs();
        clearTenantTables();
        log.info("清空所有租户相关缓存");
    }
}