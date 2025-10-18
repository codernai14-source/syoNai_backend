package com.syonai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.syonai.auth.domain.entity.AtTenantConfig;
import com.syonai.auth.domain.param.tenant.AddTenantConfigParam;
import com.syonai.auth.domain.param.tenant.DeleteTenantConfigParam;
import com.syonai.auth.domain.param.tenant.GetTenantConfigByTypeAndValueParam;
import com.syonai.auth.domain.param.tenant.GetTenantConfigParam;
import com.syonai.auth.domain.param.tenant.TenantConfigQueryParam;
import com.syonai.auth.domain.param.tenant.UpdateTenantConfigParam;
import com.syonai.common.core.domain.R;

import java.util.List;

/**
 * 租户配置Service接口
 * 提供租户配置的业务操作接口，继承MyBatis-Plus的IService提供基础CRUD操作
 * 自定义查询方法已移至实现类，使用LambdaQueryWrapper实现，避免手写SQL
 *
 * @author lyq
 * @since 2024-01-01
 */
public interface IAtTenantConfigService extends IService<AtTenantConfig> {

    /**
     * 查询租户配置列表
     * 使用MyBatis-Plus的LambdaQueryWrapper实现多条件动态查询，避免手写SQL
     * 支持按configType、configValue、status等条件组合查询
     *
     * @param atTenantConfig 查询条件，各字段为null表示不限制该条件
     * @return 符合条件的租户配置集合，如果没有匹配项则返回空集合
     */
    List<AtTenantConfig> selectAtTenantConfigList(AtTenantConfig atTenantConfig);

    /**
     * 根据配置类型和配置值查询租户配置
     * 使用MyBatis-Plus的LambdaQueryWrapper实现精确查询，避免手写SQL
     * 用于精确查询特定的租户配置，通常用于判断某个表或方法是否需要租户隔离
     *
     * @param configType 配置类型（TABLE/MAPPER/SERVICE）
     * @param configValue 配置值（表名或方法全限定名）
     * @return 匹配的租户配置，如果没有匹配项则返回null
     */
    AtTenantConfig selectByTypeAndValue(String configType, String configValue);

    /**
     * 查询启用的租户配置列表
     * 使用MyBatis-Plus的LambdaQueryWrapper实现状态查询，避免手写SQL
     * 获取所有状态为启用(status=1)的租户配置，用于构建租户隔离规则
     *
     * @return 所有启用的租户配置集合，如果没有启用的配置则返回空集合
     */
    List<AtTenantConfig> selectEnabledConfigs();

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
    boolean refreshCache();

    // 以下是新增的Controller调用方法，使用Param和DTO对象

    /**
     * 查询租户配置列表
     * 对外接口，使用Param对象接收参数
     *
     * @param param 查询参数
     * @return 租户配置列表
     */
    R<List<AtTenantConfig>> queryList(TenantConfigQueryParam param);

    /**
     * 获取租户配置详细信息
     * 对外接口，使用Param对象接收参数
     *
     * @param param 查询参数
     * @return 租户配置详细信息
     */
    R<AtTenantConfig> getInfo(GetTenantConfigParam param);

    /**
     * 新增租户配置
     * 对外接口，使用Param对象接收参数
     *
     * @param param 新增租户配置参数
     * @return 新增结果
     */
    R<Boolean> add(AddTenantConfigParam param);

    /**
     * 修改租户配置
     * 对外接口，使用Param对象接收参数
     *
     * @param param 修改租户配置参数
     * @return 修改结果
     */
    R<Boolean> edit(UpdateTenantConfigParam param);

    /**
     * 删除租户配置
     * 对外接口，使用Param对象接收参数
     *
     * @param param 删除参数
     * @return 删除结果
     */
    R<Boolean> remove(DeleteTenantConfigParam param);

    /**
     * 根据配置类型和配置值查询租户配置
     * 对外接口，使用Param对象接收参数
     *
     * @param param 查询参数
     * @return 租户配置信息
     */
    R<AtTenantConfig> getByTypeAndValue(GetTenantConfigByTypeAndValueParam param);

    /**
     * 刷新租户配置缓存
     * 对外接口，无参数
     *
     * @return 刷新结果
     */
    R<Boolean> refresh();
}