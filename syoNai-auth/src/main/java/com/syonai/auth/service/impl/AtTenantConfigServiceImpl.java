package com.syonai.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.syonai.auth.domain.entity.AtTenantConfig;
import com.syonai.auth.domain.param.tenant.AddTenantConfigParam;
import com.syonai.auth.domain.param.tenant.DeleteTenantConfigParam;
import com.syonai.auth.domain.param.tenant.GetTenantConfigByTypeAndValueParam;
import com.syonai.auth.domain.param.tenant.GetTenantConfigParam;
import com.syonai.auth.domain.param.tenant.TenantConfigQueryParam;
import com.syonai.auth.domain.param.tenant.UpdateTenantConfigParam;
import com.syonai.auth.mapper.AtTenantConfigMapper;
import com.syonai.auth.service.IAtTenantConfigService;
import com.syonai.common.core.domain.R;
import com.syonai.common.event.TenantConfigChangeEventPublisher;
import com.syonai.common.utils.tenant.TenantRedisCacheUtils;
import com.syonai.common.utils.tenant.TenantUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 租户配置Service业务层处理
 * 实现租户配置的增删改查和缓存管理功能，支持Redis缓存和配置变更时自动刷新缓存
 * 使用MyBatis-Plus的QueryWrapper替代手写SQL，提高代码可维护性和类型安全性
 * 缓存刷新流程：清空内存缓存 -> 重新加载配置到内存 -> 刷新Redis缓存 -> 发布缓存刷新事件
 *
 * @author lyq
 * @since 2024-01-01
 */
@Slf4j
@Service
public class AtTenantConfigServiceImpl extends ServiceImpl<AtTenantConfigMapper, AtTenantConfig> implements IAtTenantConfigService {

    @Autowired(required = false)
    private TenantRedisCacheUtils tenantRedisCacheUtils;
    
    @Autowired(required = false)
    private TenantConfigChangeEventPublisher eventPublisher;

    /**
     * 查询租户配置列表
     * 使用MyBatis-Plus的LambdaQueryWrapper实现多条件动态查询，避免手写SQL
     * 支持按configType、configValue、status等条件组合查询
     *
     * @param atTenantConfig 查询条件，各字段为null表示不限制该条件
     * @return 符合条件的租户配置集合，如果没有匹配项则返回空集合
     */
    @Override
    public List<AtTenantConfig> selectAtTenantConfigList(AtTenantConfig atTenantConfig) {
        LambdaQueryWrapper<AtTenantConfig> queryWrapper = new LambdaQueryWrapper<>();
        
        // 动态添加查询条件
        if (atTenantConfig != null) {
            queryWrapper.eq(atTenantConfig.getConfigType() != null, 
                           AtTenantConfig::getConfigType, atTenantConfig.getConfigType())
                       .eq(atTenantConfig.getConfigValue() != null, 
                           AtTenantConfig::getConfigValue, atTenantConfig.getConfigValue())
                       .eq(atTenantConfig.getStatus() != null, 
                           AtTenantConfig::getStatus, atTenantConfig.getStatus())
                       .like(StringUtils.hasText(atTenantConfig.getRemark()), 
                            AtTenantConfig::getRemark, atTenantConfig.getRemark());
        }
        
        // 按创建时间降序排序
        queryWrapper.orderByDesc(AtTenantConfig::getCreateTime);
        
        return list(queryWrapper);
    }

    /**
     * 根据配置类型和配置值查询租户配置
     * 使用MyBatis-Plus的LambdaQueryWrapper实现精确查询，避免手写SQL
     * 用于精确查询特定的租户配置，通常用于判断某个表或方法是否需要租户隔离
     *
     * @param configType 配置类型（TABLE/MAPPER/SERVICE）
     * @param configValue 配置值（表名或方法全限定名）
     * @return 匹配的租户配置，如果没有匹配项则返回null
     */
    @Override
    public AtTenantConfig selectByTypeAndValue(String configType, String configValue) {
        LambdaQueryWrapper<AtTenantConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AtTenantConfig::getConfigType, configType)
                   .eq(AtTenantConfig::getConfigValue, configValue);
        
        return getOne(queryWrapper);
    }

    /**
     * 查询启用的租户配置列表
     * 使用MyBatis-Plus的LambdaQueryWrapper实现状态查询，避免手写SQL
     * 获取所有状态为启用(status=1)的租户配置，用于构建租户隔离规则
     *
     * @return 所有启用的租户配置集合，如果没有启用的配置则返回空集合
     */
    @Override
    public List<AtTenantConfig> selectEnabledConfigs() {
        LambdaQueryWrapper<AtTenantConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AtTenantConfig::getStatus, 1)
                   .orderByAsc(AtTenantConfig::getConfigType)
                   .orderByAsc(AtTenantConfig::getConfigValue);
        
        return list(queryWrapper);
    }

    /**
     * 刷新租户配置缓存
     * 执行流程：
     * 1. 清空内存缓存中的租户配置
     * 2. 从数据库查询所有启用的租户配置
     * 3. 将配置加载到内存缓存
     * 4. 刷新Redis缓存（如果可用）
     * 5. 发布缓存刷新事件（如果可用）
     *
     * @return 刷新结果，true表示刷新成功，false表示刷新失败
     */
    @Override
    @Transactional
    public boolean refreshCache() {
        try {
            // 步骤1：清空现有内存缓存
            TenantUtils.clearSkipTenantCache();
            
            // 步骤2：查询所有启用的租户配置
            List<AtTenantConfig> configList = selectEnabledConfigs();
            
            // 步骤3：将配置添加到内存缓存
            for (AtTenantConfig config : configList) {
                TenantUtils.addSkipTenantConfig(config.getConfigType(), config.getConfigValue());
            }
            
            // 步骤4：刷新Redis缓存（如果Redis缓存工具可用）
            if (tenantRedisCacheUtils != null) {
                // 重新加载配置到Redis
                tenantRedisCacheUtils.loadTenantConfigs(configList);
                
                // 重新加载表到Redis
                List<String> tableList = getTenantTables();
                tenantRedisCacheUtils.loadTenantTables(tableList);
                
                log.info("Redis租户缓存刷新成功");
            }
            
            // 步骤5：发布缓存刷新事件（如果事件发布器可用）
            if (eventPublisher != null) {
                eventPublisher.publishCacheRefreshEvent(configList.size());
            }
            
            log.info("租户配置缓存刷新成功，共加载{}条配置", configList.size());
            return true;
        } catch (Exception e) {
            log.error("租户配置缓存刷新失败", e);
            return false;
        }
    }
    
    /**
     * 获取所有需要租户隔离的表
     * 注意：这是一个临时实现，实际项目中应该从专门的配置表中查询
     * 建议创建一个表配置管理功能，动态管理需要租户隔离的表
     *
     * @return 需要租户隔离的表名列表
     */
    private List<String> getTenantTables() {
        // 临时实现：返回固定的表列表
        // 实际项目中，应该有一个专门的表来存储需要租户隔离的表信息
        return java.util.Arrays.asList(
            "at_user", "at_role", "at_menu", "at_dept", "at_post",
            "at_user_role", "at_role_menu", "at_user_post", "at_dept_post"
        );
    }

    /**
     * 查询租户配置列表 - Controller调用接口
     * 使用Param对象接收参数，返回R类型响应
     *
     * @param param 查询参数对象
     * @return R<List<AtTenantConfig>> 租户配置列表
     */
    @Override
    public R<List<AtTenantConfig>> queryList(TenantConfigQueryParam param) {
        try {
            // 构建查询条件
            AtTenantConfig queryCondition = new AtTenantConfig();
            if (param != null) {
                queryCondition.setConfigType(param.getConfigType());
                queryCondition.setConfigValue(param.getConfigValue());
                queryCondition.setStatus(param.getStatus());
            }
            
            // 执行查询
            List<AtTenantConfig> configList = selectAtTenantConfigList(queryCondition);
            return R.ok(configList);
        } catch (Exception e) {
            log.error("查询租户配置列表失败", e);
            return R.fail("查询租户配置列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据ID获取租户配置详情 - Controller调用接口
     * 使用Param对象接收参数，返回R类型响应
     *
     * @param param 查询参数对象
     * @return R<TenantConfig> 租户配置详情
     */
    @Override
    public R<AtTenantConfig> getInfo(GetTenantConfigParam param) {
        try {
            if (param == null || param.getId() == null) {
                return R.fail("参数错误：ID不能为空");
            }
            
            AtTenantConfig config = getById(param.getId());
            if (config == null) {
                return R.fail("租户配置不存在");
            }
            
            return R.ok(config);
        } catch (Exception e) {
            log.error("获取租户配置详情失败", e);
            return R.fail("获取租户配置详情失败: " + e.getMessage());
        }
    }

    /**
     * 新增租户配置 - Controller调用接口
     * 使用Param对象接收参数，返回R类型响应
     *
     * @param param 新增租户配置参数
     * @return R<Boolean> 操作结果
     */
    @Override
    public R<Boolean> add(AddTenantConfigParam param) {
        try {
            if (param == null) {
                return R.fail("参数错误：租户配置不能为空");
            }
            
            // 转换为实体对象
            AtTenantConfig config = new AtTenantConfig();
            BeanUtils.copyProperties(param, config);
            
            // 保存配置
            boolean result = save(config);
            
            if (result) {
                // 刷新缓存
                refreshCache();
                return R.ok(true);
            } else {
                return R.fail("新增租户配置失败");
            }
        } catch (Exception e) {
            log.error("新增租户配置失败", e);
            return R.fail("新增租户配置失败: " + e.getMessage());
        }
    }

    /**
     * 修改租户配置 - Controller调用接口
     * 使用Param对象接收参数，返回R类型响应
     *
     * @param param 修改租户配置参数
     * @return R<Boolean> 操作结果
     */
    @Override
    public R<Boolean> edit(UpdateTenantConfigParam param) {
        try {
            if (param == null || param.getId() == null) {
                return R.fail("参数错误：ID不能为空");
            }
            
            // 检查配置是否存在
            AtTenantConfig existingConfig = getById(param.getId());
            if (existingConfig == null) {
                return R.fail("租户配置不存在");
            }
            
            // 转换为实体对象
            AtTenantConfig config = new AtTenantConfig();
            BeanUtils.copyProperties(param, config);
            
            // 更新配置
            boolean result = updateById(config);
            
            if (result) {
                // 刷新缓存
                refreshCache();
                return R.ok(true);
            } else {
                return R.fail("修改租户配置失败");
            }
        } catch (Exception e) {
            log.error("修改租户配置失败", e);
            return R.fail("修改租户配置失败: " + e.getMessage());
        }
    }

    /**
     * 删除租户配置 - Controller调用接口
     * 使用Param对象接收参数，返回R类型响应
     *
     * @param param 删除参数对象
     * @return R<Boolean> 操作结果
     */
    @Override
    public R<Boolean> remove(DeleteTenantConfigParam param) {
        try {
            if (param == null || param.getIds() == null || param.getIds().isEmpty()) {
                return R.fail("参数错误：ID列表不能为空");
            }
            
            // 批量删除
            boolean result = removeByIds(param.getIds());
            
            if (result) {
                // 刷新缓存
                refreshCache();
                return R.ok(true);
            } else {
                return R.fail("删除租户配置失败");
            }
        } catch (Exception e) {
            log.error("删除租户配置失败", e);
            return R.fail("删除租户配置失败: " + e.getMessage());
        }
    }

    /**
     * 根据配置类型和配置值查询租户配置 - Controller调用接口
     * 使用Param对象接收参数，返回R类型响应
     *
     * @param param 查询参数对象
     * @return R<AtTenantConfig> 租户配置详情
     */
    @Override
    public R<AtTenantConfig> getByTypeAndValue(GetTenantConfigByTypeAndValueParam param) {
        try {
            if (param == null || !StringUtils.hasText(param.getConfigType()) || !StringUtils.hasText(param.getConfigValue())) {
                return R.fail("参数错误：配置类型和配置值不能为空");
            }
            
            AtTenantConfig config = selectByTypeAndValue(param.getConfigType(), param.getConfigValue());
            if (config == null) {
                return R.fail("租户配置不存在");
            }
            
            return R.ok(config);
        } catch (Exception e) {
            log.error("根据配置类型和配置值查询租户配置失败", e);
            return R.fail("查询租户配置失败: " + e.getMessage());
        }
    }

    /**
     * 刷新租户配置缓存 - Controller调用接口
     * 无参数，返回R类型响应
     *
     * @return R<Boolean> 操作结果
     */
    @Override
    public R<Boolean> refresh() {
        try {
            boolean result = refreshCache();
            return result ? R.ok(true) : R.fail("刷新租户配置缓存失败");
        } catch (Exception e) {
            log.error("刷新租户配置缓存失败", e);
            return R.fail("刷新租户配置缓存失败: " + e.getMessage());
        }
    }
}