package com.syonai.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.syonai.auth.domain.entity.AtTenant;
import com.syonai.auth.domain.param.tenant.AddTenantParam;
import com.syonai.auth.domain.param.tenant.DeleteTenantParam;
import com.syonai.auth.domain.param.tenant.GetTenantParam;
import com.syonai.auth.domain.param.tenant.TenantQueryParam;
import com.syonai.auth.domain.param.tenant.UpdateTenantParam;
import com.syonai.common.core.domain.R;

import java.util.List;

/**
 * 租户信息Service接口
 * 提供租户信息的业务操作接口，继承MyBatis-Plus的IService提供基础CRUD操作
 * 自定义查询方法已移至实现类，使用LambdaQueryWrapper实现，避免手写SQL
 *
 * @author syoNai
 * @since 2025-10-17
 */
public interface IAtTenantService extends IService<AtTenant> {

    /**
     * 查询租户信息列表
     * 使用MyBatis-Plus的LambdaQueryWrapper实现多条件动态查询，避免手写SQL
     * 支持按tenantCode、tenantName、status等条件组合查询
     *
     * @param atTenant 查询条件，各字段为null表示不限制该条件
     * @return 符合条件的租户信息集合，如果没有匹配项则返回空集合
     */
    List<AtTenant> selectAtTenantList(AtTenant atTenant);

    /**
     * 根据租户编码查询租户信息
     * 使用MyBatis-Plus的LambdaQueryWrapper实现精确查询，避免手写SQL
     * 用于精确查询特定的租户信息，通常用于判断租户编码是否已存在
     *
     * @param tenantCode 租户编码
     * @return 匹配的租户信息，如果没有匹配项则返回null
     */
    AtTenant selectByTenantCode(String tenantCode);

    /**
     * 查询启用的租户信息列表
     * 使用MyBatis-Plus的LambdaQueryWrapper实现状态查询，避免手写SQL
     * 获取所有状态为启用(status=1)的租户信息，用于构建租户选择列表
     *
     * @return 所有启用的租户信息集合，如果没有启用的租户则返回空集合
     */
    List<AtTenant> selectEnabledTenants();

    // 以下是Controller调用方法，使用Param和DTO对象

    /**
     * 查询租户信息列表
     * 对外接口，使用Param对象接收参数
     *
     * @param param 查询参数
     * @return 租户信息列表
     */
    R<List<AtTenant>> queryList(TenantQueryParam param);

    /**
     * 获取租户信息详细信息
     * 对外接口，使用Param对象接收参数
     *
     * @param param 查询参数
     * @return 租户信息详细信息
     */
    R<AtTenant> getInfo(GetTenantParam param);

    /**
     * 新增租户信息
     * 对外接口，使用Param对象接收参数
     *
     * @param param 新增租户信息参数
     * @return 新增结果
     */
    R<Boolean> add(AddTenantParam param);

    /**
     * 修改租户信息
     * 对外接口，使用Param对象接收参数
     *
     * @param param 修改租户信息参数
     * @return 修改结果
     */
    R<Boolean> edit(UpdateTenantParam param);

    /**
     * 删除租户信息
     * 对外接口，使用Param对象接收参数，支持假删除
     *
     * @param param 删除参数
     * @return 删除结果
     */
    R<Boolean> remove(DeleteTenantParam param);
}