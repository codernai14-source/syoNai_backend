package com.syonai.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syonai.auth.domain.entity.AtTenantConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 租户配置Mapper接口
 * 使用MyBatis-Plus的BaseMapper提供基础CRUD操作
 * 所有自定义查询已移至Service层，使用LambdaQueryWrapper实现，避免手写SQL
 *
 * @author lyq
 * @since 2024-01-01
 */
@Mapper
public interface AtTenantConfigMapper extends BaseMapper<AtTenantConfig> {
    // 所有自定义查询方法已移至Service层，使用MyBatis-Plus的LambdaQueryWrapper实现
    // 这样可以避免手写SQL，提高代码可维护性和类型安全性
}