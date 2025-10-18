package com.syonai.auth.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.syonai.auth.domain.entity.AtUser;
import com.syonai.auth.domain.param.user.*;
import com.syonai.common.core.domain.R;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 用户服务接口
 *
 * @author lyq
 * @date 2025-10-16
 */
public interface IAtUserService extends IService<AtUser> {

    /**
     * 用户注册
     *
     * @param param 注册参数
     * @return 注册结果
     */
    R<Boolean> register(UserRegisterParam param);

    /**
     * 用户登录
     *
     * @param param 登录参数
     * @return 登录结果，包含token
     */
    R<String> login(UserLoginParam param);



    /**
     * 用户注销
     *
     * @param param 注销参数
     * @return 注销结果
     */
    R<Boolean> cancel(UserCancelParam param);

    /**
     * 修改用户信息
     *
     * @param param 修改参数
     * @return 修改结果
     */
    R<Boolean> updateUser(UserUpdateParam param);

    /**
     * 修改密码
     *
     * @param param 修改密码参数
     * @return 修改结果
     */
    R<Boolean> changePassword(ChangePasswordParam param);

    /**
     * 重置密码
     *
     * @param param 重置密码参数
     * @return 重置结果
     */
    R<Boolean> resetPassword(ResetPasswordParam param);



    /**
     * 分页查询用户
     *
     * @param param 查询参数
     * @return 分页结果
     */
    R<IPage<AtUser>> queryUsers(UserQueryParam param);

    /**
     * 根据ID获取用户信息
     *
     * @param param 查询参数
     * @return 用户信息
     */
    R<AtUser> getUserById(GetUserByIdParam param);

    /**
     * 根据用户名获取用户信息
     *
     * @param param 查询参数
     * @return 用户信息
     */
    R<AtUser> getUserByUsername(GetUserByUsernameParam param);

    /**
     * 导出用户数据
     *
     * @param param 导出参数
     * @param response HTTP响应
     */
    void exportUsers(UserExportParam param, HttpServletResponse response);

    /**
     * 启用/禁用用户
     *
     * @param param 更新参数
     * @return 操作结果
     */
    R<Boolean> updateUserStatus(UpdateUserStatusParam param);

    /**
     * 检查用户名是否存在
     *
     * @param param 检查参数
     * @return 是否存在
     */
    R<Boolean> checkUsernameExists(CheckUsernameExistsParam param);

    /**
     * 检查手机号是否存在
     *
     * @param param 检查参数
     * @return 是否存在
     */
    R<Boolean> checkPhoneExists(CheckPhoneExistsParam param);

    /**
     * 检查邮箱是否存在
     *
     * @param param 检查参数
     * @return 是否存在
     */
    R<Boolean> checkEmailExists(CheckEmailExistsParam param);
}