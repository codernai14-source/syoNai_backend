package com.syonai.auth.controller;

import com.syonai.auth.domain.entity.AtTenantConfig;
import com.syonai.auth.domain.param.tenant.AddTenantConfigParam;
import com.syonai.auth.domain.param.tenant.DeleteTenantConfigParam;
import com.syonai.auth.domain.param.tenant.GetTenantConfigByTypeAndValueParam;
import com.syonai.auth.domain.param.tenant.GetTenantConfigParam;
import com.syonai.auth.domain.param.tenant.TenantConfigQueryParam;
import com.syonai.auth.domain.param.tenant.UpdateTenantConfigParam;
import com.syonai.auth.service.IAtTenantConfigService;
import com.syonai.common.annotation.OperateLog;
import com.syonai.common.core.domain.R;
import com.syonai.common.enums.BusinessType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户配置管理
 * 提供租户配置的增删改查接口，支持表级别、Mapper级别和Service级别的租户隔离配置
 *
 * @author lyq
 * @since 2025-10-17
 */
@Tag(name = "租户配置管理", description = "租户配置管理接口")
@RestController
@RequestMapping("/tenant/config")
@RequiredArgsConstructor
public class AtTenantConfigController {

    private final IAtTenantConfigService atTenantConfigService;

    /**
     * 查询租户配置列表
     * 支持按条件查询，返回符合条件的租户配置列表
     *
     * @param param 查询参数对象
     * @return 租户配置列表
     */
    @Operation(summary = "查询租户配置列表")
    @PostMapping("/list")
    public R<List<AtTenantConfig>> list(@RequestBody TenantConfigQueryParam param) {
        return atTenantConfigService.queryList(param);
    }

    /**
     * 获取租户配置详细信息
     * 根据配置ID获取单个租户配置的详细信息
     *
     * @param param 查询参数对象
     * @return 租户配置详细信息
     */
    @Operation(summary = "获取租户配置详细信息")
    @PostMapping("/info")
    public R<AtTenantConfig> getInfo(@RequestBody GetTenantConfigParam param) {
        return atTenantConfigService.getInfo(param);
    }

    /**
     * 新增租户配置
     * 创建新的租户配置，创建成功后自动刷新缓存
     *
     * @param param 新增租户配置参数
     * @return 新增结果，true表示成功，false表示失败
     */
    @Operation(summary = "新增租户配置")
    @OperateLog(title = "租户配置", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public R<Boolean> add(@RequestBody AddTenantConfigParam param) {
        return atTenantConfigService.add(param);
    }

    /**
     * 修改租户配置
     * 更新已有的租户配置，更新成功后自动刷新缓存
     *
     * @param param 修改租户配置参数
     * @return 修改结果，true表示成功，false表示失败
     */
    @Operation(summary = "修改租户配置")
    @OperateLog(title = "租户配置", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    public R<Boolean> edit(@RequestBody UpdateTenantConfigParam param) {
        return atTenantConfigService.edit(param);
    }

    /**
     * 删除租户配置
     * 支持批量删除，删除成功后自动刷新缓存
     *
     * @param param 删除参数对象
     * @return 删除结果，true表示成功，false表示失败
     */
    @Operation(summary = "删除租户配置")
    @OperateLog(title = "租户配置", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    public R<Boolean> remove(@RequestBody DeleteTenantConfigParam param) {
        return atTenantConfigService.remove(param);
    }

    /**
     * 根据配置类型和配置值查询租户配置
     * 用于精确查询特定的租户配置
     *
     * @param param 查询参数对象
     * @return 租户配置信息
     */
    @Operation(summary = "根据配置类型和配置值查询租户配置")
    @PostMapping("/byTypeAndValue")
    public R<AtTenantConfig> getByTypeAndValue(@RequestBody GetTenantConfigByTypeAndValueParam param) {
        return atTenantConfigService.getByTypeAndValue(param);
    }

    /**
     * 刷新租户配置缓存
     * 手动触发缓存刷新，使最新的配置生效
     *
     * @return 刷新结果，true表示成功，false表示失败
     */
    @Operation(summary = "刷新租户配置缓存")
    @PostMapping("/refresh")
    public R<Boolean> refreshCache() {
        return atTenantConfigService.refresh();
    }
}