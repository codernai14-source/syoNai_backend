package com.syonai.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.syonai.auth.domain.entity.AtTenant;
import com.syonai.auth.domain.param.tenant.AddTenantParam;
import com.syonai.auth.domain.param.tenant.DeleteTenantParam;
import com.syonai.auth.domain.param.tenant.GetTenantParam;
import com.syonai.auth.domain.param.tenant.TenantQueryParam;
import com.syonai.auth.domain.param.tenant.UpdateTenantParam;
import com.syonai.auth.mapper.AtTenantMapper;
import com.syonai.auth.service.IAtTenantService;
import com.syonai.common.core.domain.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 租户信息Service业务层处理
 *
 * @author syoNai
 * @since 2025-10-17
 */
@Service
@RequiredArgsConstructor
public class AtTenantServiceImpl extends ServiceImpl<AtTenantMapper, AtTenant> implements IAtTenantService {

    private final AtTenantMapper atTenantMapper;

    /**
     * 查询租户信息列表
     *
     * @param atTenant 查询条件
     * @return 租户信息集合
     */
    @Override
    public List<AtTenant> selectAtTenantList(AtTenant atTenant) {
        LambdaQueryWrapper<AtTenant> queryWrapper = new LambdaQueryWrapper<>();
        
        // 构建查询条件
        queryWrapper.eq(atTenant.getTenantCode() != null, AtTenant::getTenantCode, atTenant.getTenantCode())
                   .like(atTenant.getTenantName() != null, AtTenant::getTenantName, atTenant.getTenantName())
                   .eq(atTenant.getStatus() != null, AtTenant::getStatus, atTenant.getStatus())
                   .eq(AtTenant::getDelFlag, 0) // 只查询未删除的记录
                   .orderByDesc(AtTenant::getCreateTime);
        
        return atTenantMapper.selectList(queryWrapper);
    }

    /**
     * 根据租户编码查询租户信息
     *
     * @param tenantCode 租户编码
     * @return 租户信息
     */
    @Override
    public AtTenant selectByTenantCode(String tenantCode) {
        LambdaQueryWrapper<AtTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AtTenant::getTenantCode, tenantCode)
                   .eq(AtTenant::getDelFlag, 0); // 只查询未删除的记录
        
        return atTenantMapper.selectOne(queryWrapper);
    }

    /**
     * 查询启用的租户信息列表
     *
     * @return 启用的租户信息集合
     */
    @Override
    public List<AtTenant> selectEnabledTenants() {
        LambdaQueryWrapper<AtTenant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AtTenant::getStatus, 1)
                   .eq(AtTenant::getDelFlag, 0) // 只查询未删除的记录
                   .orderByAsc(AtTenant::getTenantCode);
        
        return atTenantMapper.selectList(queryWrapper);
    }

    /**
     * 查询租户信息列表
     *
     * @param param 查询参数
     * @return 租户信息列表
     */
    @Override
    public R<List<AtTenant>> queryList(TenantQueryParam param) {
        AtTenant queryCondition = new AtTenant();
        BeanUtils.copyProperties(param, queryCondition);
        
        List<AtTenant> list = selectAtTenantList(queryCondition);
        return R.ok(list);
    }

    /**
     * 获取租户信息详细信息
     *
     * @param param 查询参数
     * @return 租户信息详细信息
     */
    @Override
    public R<AtTenant> getInfo(GetTenantParam param) {
        AtTenant tenant = atTenantMapper.selectById(param.getId());
        if (tenant == null || tenant.getDelFlag() == 1) {
            return R.fail("租户信息不存在");
        }
        return R.ok(tenant);
    }

    /**
     * 新增租户信息
     *
     * @param param 新增租户信息参数
     * @return 新增结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> add(AddTenantParam param) {
        // 检查租户编码是否已存在
        AtTenant existTenant = selectByTenantCode(param.getTenantCode());
        if (existTenant != null) {
            return R.fail("租户编码已存在");
        }
        
        AtTenant tenant = new AtTenant();
        BeanUtils.copyProperties(param, tenant);
        
        // 设置默认值
        tenant.setDelFlag(0);
        if (tenant.getStatus() == null) {
            tenant.setStatus(1); // 默认启用
        }
        
        boolean result = save(tenant);
        return result ? R.ok(true) : R.fail("新增租户信息失败");
    }

    /**
     * 修改租户信息
     *
     * @param param 修改租户信息参数
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> edit(UpdateTenantParam param) {
        // 检查租户信息是否存在
        AtTenant existTenant = atTenantMapper.selectById(param.getId());
        if (existTenant == null || existTenant.getDelFlag() == 1) {
            return R.fail("租户信息不存在");
        }
        
        // 如果修改了租户编码，需要检查新编码是否已存在
        if (!existTenant.getTenantCode().equals(param.getTenantCode())) {
            AtTenant codeExistTenant = selectByTenantCode(param.getTenantCode());
            if (codeExistTenant != null) {
                return R.fail("租户编码已存在");
            }
        }
        
        AtTenant tenant = new AtTenant();
        BeanUtils.copyProperties(param, tenant);
        
        boolean result = updateById(tenant);
        return result ? R.ok(true) : R.fail("修改租户信息失败");
    }

    /**
     * 删除租户信息
     *
     * @param param 删除参数
     * @return 删除结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> remove(DeleteTenantParam param) {
        // 检查租户信息是否存在
        AtTenant existTenant = atTenantMapper.selectById(param.getId());
        if (existTenant == null || existTenant.getDelFlag() == 1) {
            return R.fail("租户信息不存在");
        }
        
        // 假删除，设置删除标志
        AtTenant tenant = new AtTenant();
        tenant.setId(param.getId());
        tenant.setDelFlag(1);
        tenant.setUpdateTime(LocalDateTime.now());
        
        boolean result = updateById(tenant);
        return result ? R.ok(true) : R.fail("删除租户信息失败");
    }
}