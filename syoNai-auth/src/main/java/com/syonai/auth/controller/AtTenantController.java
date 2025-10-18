package com.syonai.auth.controller;

import com.syonai.auth.domain.entity.AtTenant;
import com.syonai.auth.domain.param.tenant.AddTenantParam;
import com.syonai.auth.domain.param.tenant.DeleteTenantParam;
import com.syonai.auth.domain.param.tenant.GetTenantParam;
import com.syonai.auth.domain.param.tenant.TenantQueryParam;
import com.syonai.auth.domain.param.tenant.UpdateTenantParam;
import com.syonai.auth.service.IAtTenantService;
import com.syonai.common.annotation.OperateLog;
import com.syonai.common.core.domain.R;
import com.syonai.common.enums.BusinessType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户信息管理
 * 提供租户信息的增删改查接口，支持假删除和操作日志记录
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Tag(name = "租户信息管理", description = "租户信息管理接口")
@RestController
@RequestMapping("/tenant/info")
@RequiredArgsConstructor
public class AtTenantController {

    private final IAtTenantService atTenantService;

    /**
     * 查询租户信息列表
     * 支持按条件查询，返回符合条件的租户信息列表
     *
     * @param param 查询参数对象
     * @return 租户信息列表
     */
    @Operation(summary = "查询租户信息列表")
    @PostMapping("/list")
    public R<List<AtTenant>> list(@RequestBody TenantQueryParam param) {
        return atTenantService.queryList(param);
    }

    /**
     * 获取租户信息详细信息
     * 根据ID获取单个租户信息的详细信息
     *
     * @param param 查询参数对象
     * @return 租户信息详细信息
     */
    @Operation(summary = "获取租户信息详细信息")
    @PostMapping("/info")
    public R<AtTenant> getInfo(@RequestBody GetTenantParam param) {
        return atTenantService.getInfo(param);
    }

    /**
     * 新增租户信息
     * 创建新的租户信息，创建成功后记录操作日志
     *
     * @param param 新增租户信息参数
     * @return 新增结果，true表示成功，false表示失败
     */
    @Operation(summary = "新增租户信息")
    @OperateLog(title = "租户信息", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    public R<Boolean> add(@RequestBody AddTenantParam param) {
        return atTenantService.add(param);
    }

    /**
     * 修改租户信息
     * 更新已有的租户信息，更新成功后记录操作日志
     *
     * @param param 修改租户信息参数
     * @return 修改结果，true表示成功，false表示失败
     */
    @Operation(summary = "修改租户信息")
    @OperateLog(title = "租户信息", businessType = BusinessType.UPDATE)
    @PostMapping("/edit")
    public R<Boolean> edit(@RequestBody UpdateTenantParam param) {
        return atTenantService.edit(param);
    }

    /**
     * 删除租户信息
     * 支持假删除，删除成功后记录操作日志
     *
     * @param param 删除参数对象
     * @return 删除结果，true表示成功，false表示失败
     */
    @Operation(summary = "删除租户信息")
    @OperateLog(title = "租户信息", businessType = BusinessType.DELETE)
    @PostMapping("/remove")
    public R<Boolean> remove(@RequestBody DeleteTenantParam param) {
        return atTenantService.remove(param);
    }
}