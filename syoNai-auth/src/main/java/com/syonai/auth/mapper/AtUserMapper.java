package com.syonai.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.syonai.auth.domain.entity.AtUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 *
 * @author syoNai
 * @date 2025-10-16
 */
@Mapper
public interface AtUserMapper extends BaseMapper<AtUser> {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    AtUser selectByUsername(@Param("username") String username);

    /**
     * 根据手机号查询用户
     *
     * @param phone 手机号
     * @return 用户信息
     */
    AtUser selectByPhone(@Param("phone") String phone);

    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户信息
     */
    AtUser selectByEmail(@Param("email") String email);

    /**
     * 根据组织ID查询用户列表
     *
     * @param orgId 组织ID
     * @return 用户列表
     */
    List<AtUser> selectByOrgId(@Param("orgId") Long orgId);

    /**
     * 根据职位ID查询用户列表
     *
     * @param positionId 职位ID
     * @return 用户列表
     */
    List<AtUser> selectByPositionId(@Param("positionId") Long positionId);

    /**
     * 更新用户最后登录信息
     *
     * @param id 用户ID
     * @param lastLoginIp 最后登录IP
     * @param lastLoginTime 最后登录时间
     * @return 影响行数
     */
    int updateLastLoginInfo(@Param("id") Long id, @Param("lastLoginIp") String lastLoginIp, 
                           @Param("lastLoginTime") String lastLoginTime);

    /**
     * 更新用户密码信息
     *
     * @param id 用户ID
     * @param password 加密后的密码
     * @param salt 盐值
     * @param pwdUpdateTime 密码更新时间
     * @param pwdExpireTime 密码过期时间
     * @return 影响行数
     */
    int updatePasswordInfo(@Param("id") Long id, @Param("password") String password, 
                          @Param("salt") String salt, @Param("pwdUpdateTime") String pwdUpdateTime, 
                          @Param("pwdExpireTime") String pwdExpireTime);

    /**
     * 更新登录失败次数
     *
     * @param id 用户ID
     * @param loginFailCount 登录失败次数
     * @param accountLockTime 账户锁定时间
     * @return 影响行数
     */
    int updateLoginFailCount(@Param("id") Long id, @Param("loginFailCount") Integer loginFailCount, 
                            @Param("accountLockTime") String accountLockTime);

    /**
     * 重置登录失败次数
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int resetLoginFailCount(@Param("id") Long id);

    /**
     * 根据ID列表查询用户列表
     *
     * @param ids 用户ID列表
     * @return 用户列表
     */
    List<AtUser> selectByIds(@Param("ids") List<Long> ids);
}