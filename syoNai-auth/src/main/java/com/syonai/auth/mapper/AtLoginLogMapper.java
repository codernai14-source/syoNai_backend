package com.syonai.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syonai.auth.domain.entity.AtLoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志Mapper接口
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Mapper
public interface AtLoginLogMapper extends BaseMapper<AtLoginLog> {

}