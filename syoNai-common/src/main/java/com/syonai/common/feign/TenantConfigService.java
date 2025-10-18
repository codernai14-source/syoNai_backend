package com.syonai.common.feign;

import com.syonai.common.core.domain.R;
import com.syonai.common.core.domain.TenantConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户配置服务Feign客户端
 * 提供跨服务调用租户配置管理接口的能力，支持微服务架构下的租户配置管理
 * 通过Feign实现声明式REST客户端，简化HTTP调用过程
 *
 * @author lyq
 * @since 2024-01-01
 */
@FeignClient(contextId = "tenantConfigService", value = "syoNai-auth")
public interface TenantConfigService {

    /**
     * 查询租户配置列表
     * 支持按条件查询，返回符合条件的租户配置列表
     *
     * @param tenantConfig 查询条件，包含configType、configValue、status等字段
     * @return 租户配置列表
     */
    @GetMapping("/tenant/config/list")
    R<List<TenantConfig>> list(TenantConfig tenantConfig);

    /**
     * 获取租户配置详细信息
     * 根据配置ID获取单个租户配置的详细信息
     *
     * @param id 租户配置主键
     * @return 租户配置详细信息
     */
    @GetMapping("/tenant/config/{id}")
    R<TenantConfig> getInfo(@PathVariable("id") Long id);

    /**
     * 新增租户配置
     * 创建新的租户配置，创建成功后自动刷新缓存
     *
     * @param tenantConfig 租户配置信息
     * @return 新增结果，true表示成功，false表示失败
     */
    @PostMapping("/tenant/config")
    R<Boolean> add(@RequestBody TenantConfig tenantConfig);

    /**
     * 修改租户配置
     * 更新已有的租户配置，更新成功后自动刷新缓存
     *
     * @param tenantConfig 租户配置信息，必须包含ID
     * @return 修改结果，true表示成功，false表示失败
     */
    @PutMapping("/tenant/config")
    R<Boolean> edit(@RequestBody TenantConfig tenantConfig);

    /**
     * 删除租户配置
     * 支持批量删除，删除成功后自动刷新缓存
     *
     * @param ids 租户配置主键数组
     * @return 删除结果，true表示成功，false表示失败
     */
    @DeleteMapping("/tenant/config/{ids}")
    R<Boolean> remove(@PathVariable Long[] ids);

    /**
     * 根据配置类型和配置值查询租户配置
     * 用于精确查询特定的租户配置，通常用于判断某个表或方法是否需要租户隔离
     *
     * @param configType 配置类型（TABLE/MAPPER/SERVICE）
     * @param configValue 配置值（表名或方法全限定名）
     * @return 租户配置信息
     */
    @GetMapping("/tenant/config/byTypeAndValue")
    R<TenantConfig> getByTypeAndValue(@RequestParam("configType") String configType, 
                                     @RequestParam("configValue") String configValue);

    /**
     * 刷新租户配置缓存
     * 手动触发缓存刷新，使最新的配置生效
     *
     * @return 刷新结果，true表示成功，false表示失败
     */
    @PostMapping("/tenant/config/refresh")
    R<Boolean> refreshCache();
}