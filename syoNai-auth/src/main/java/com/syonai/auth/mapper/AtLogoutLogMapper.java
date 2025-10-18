package com.syonai.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syonai.auth.domain.entity.AtLogoutLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登出日志Mapper接口
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Mapper
public interface AtLogoutLogMapper extends BaseMapper<AtLogoutLog> {

}