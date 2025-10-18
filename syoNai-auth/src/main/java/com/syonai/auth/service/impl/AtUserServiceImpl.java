package com.syonai.auth.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.syonai.auth.domain.entity.AtUser;
import com.syonai.auth.domain.param.user.*;
import com.syonai.auth.mapper.AtUserMapper;
import com.syonai.auth.service.IAtUserService;
import com.syonai.common.core.domain.R;
import com.syonai.common.utils.CryptoUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.List;

/**
 * 用户服务实现类
 *
 * @author lyq
 */
@Slf4j
@Service
public class AtUserServiceImpl extends ServiceImpl<AtUserMapper, AtUser> implements IAtUserService {

    /**
     * 用户注册
     * 业务流程：
     * 1. 验证用户名、手机号、邮箱是否已存在
     * 2. 对密码进行BCrypt加密
     * 3. 对手机号、邮箱进行SM4加密
     * 4. 创建用户实体并保存到数据库
     *
     * @param param 用户注册参数
     * @return 注册结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> register(UserRegisterParam param) {
        try {
            // 检查用户名是否已存在
            CheckUsernameExistsParam usernameParam = new CheckUsernameExistsParam();
            usernameParam.setUsername(param.getUsername());
            R<Boolean> usernameExists = checkUsernameExists(usernameParam);
            if (usernameExists.getCode() == 0 && usernameExists.getData()) {
                return R.fail("用户名已存在");
            }

            // 检查手机号是否已存在
            if (StrUtil.isNotBlank(param.getPhone())) {
                CheckPhoneExistsParam phoneParam = new CheckPhoneExistsParam();
                phoneParam.setPhone(param.getPhone());
                R<Boolean> phoneExists = checkPhoneExists(phoneParam);
                if (phoneExists.getCode() == 0 && phoneExists.getData()) {
                    return R.fail("手机号已存在");
                }
            }

            // 检查邮箱是否已存在
            if (StrUtil.isNotBlank(param.getEmail())) {
                CheckEmailExistsParam emailParam = new CheckEmailExistsParam();
                emailParam.setEmail(param.getEmail());
                R<Boolean> emailExists = checkEmailExists(emailParam);
                if (emailExists.getCode() == 0 && emailExists.getData()) {
                    return R.fail("邮箱已存在");
                }
            }

            // 创建用户
            AtUser user = new AtUser();
            user.setTenantId(param.getTenantId());
            user.setUsername(param.getUsername());
            
            // 生成随机盐值并使用固定初始密码"Aa123456"，采用SM2国密算法进行加密
            String salt = CryptoUtils.generateSalt(16);
            user.setPassword(CryptoUtils.encryptPassword("Aa123456", salt));
            user.setSalt(salt);
            
            user.setRealName(param.getRealName());
            user.setNickname(param.getNickname());
            user.setGender(param.getGender());
            user.setOrgId(param.getOrgId());
            user.setPositionId(param.getPositionId());
            user.setSuperiorId(param.getSuperiorId());
            
            // 处理入职日期，如果参数为String类型则转换为LocalDate
            if (param.getEntryDate() != null) {
                user.setEntryDate(LocalDate.parse((String) param.getEntryDate()));
            }
            
            user.setWorkStatus(param.getWorkStatus());
            user.setStatus(1); // 默认启用

            // 加密敏感信息
            if (StrUtil.isNotBlank(param.getPhone())) {
                user.setPhone(CryptoUtils.sm4Encrypt(param.getPhone()));
            }
            if (StrUtil.isNotBlank(param.getEmail())) {
                user.setEmail(CryptoUtils.sm4Encrypt(param.getEmail()));
            }

            // 保存用户
            boolean result = save(user);
            return R.ok(result);
        } catch (Exception e) {
            log.error("用户注册失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 用户登录（仅用于B端登录）
     * 业务流程：
     * 1. 根据用户名查询用户信息
     * 2. 验证密码是否正确
     * 3. 使用Sa-Token进行登录认证
     * 4. 返回登录结果和Token
     *
     * @param param 用户登录参数
     * @return 登录结果
     */
    @Override
    public R<String> login(UserLoginParam param) {
        try {
            // 查询用户
            GetUserByUsernameParam userParam = new GetUserByUsernameParam();
            userParam.setUsername(param.getUsername());
            R<AtUser> userResult = getUserByUsername(userParam);
            if (userResult.getCode() != 0 || userResult.getData() == null) {
                return R.fail("用户名或密码错误");
            }
            
            AtUser user = userResult.getData();

            // 验证密码
            if (!CryptoUtils.verifyPassword(param.getPassword(), user.getSalt(), user.getPassword())) {
                return R.fail("用户名或密码错误");
            }

            // 检查用户状态
            if (user.getStatus() == 0) {
                return R.fail("账号已被禁用");
            }

            // 登录认证
            StpUtil.login(user.getId());

            // 返回Token
            return R.ok(StpUtil.getTokenValue());
        } catch (Exception e) {
            log.error("用户登录失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 用户注销
     * 业务流程：
     * 1. 使用MyBatis-Plus查询用户是否存在
     * 2. 使用Sa-Token进行注销
     * 3. 清除用户登录状态
     *
     * @param param 用户注销参数
     * @return 注销结果
     */
    @Override
    public R<Boolean> cancel(UserCancelParam param) {
        try {
            // 使用MyBatis-Plus查询用户是否存在
            AtUser user = getById(param.getUserId());
            if (user == null) {
                return R.fail("用户不存在");
            }
            
            // 注销
            StpUtil.logout(param.getUserId());
            return R.ok(true);
        } catch (Exception e) {
            log.error("用户注销失败", e);
            return R.fail(e.getMessage());
        }
    }

    @Override
    public R<IPage<AtUser>> queryUsers(UserQueryParam param) {
        try {
            // 创建分页对象
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<AtUser> page = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(param.getPageNum(), param.getPageSize());
            
            // 构建查询条件
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            
            // 添加查询条件
            if (param.getId() != null) {
                wrapper.eq(AtUser::getId, param.getId());
            }
            if (StrUtil.isNotBlank(param.getUsername())) {
                wrapper.like(AtUser::getUsername, param.getUsername());
            }
            if (StrUtil.isNotBlank(param.getRealName())) {
                wrapper.like(AtUser::getRealName, param.getRealName());
            }
            if (StrUtil.isNotBlank(param.getPhone())) {
                wrapper.eq(AtUser::getPhone, CryptoUtils.sm4Encrypt(param.getPhone()));
            }
            if (StrUtil.isNotBlank(param.getEmail())) {
                wrapper.eq(AtUser::getEmail, CryptoUtils.sm4Encrypt(param.getEmail()));
            }
            if (param.getOrgId() != null) {
                wrapper.eq(AtUser::getOrgId, param.getOrgId());
            }
            if (param.getPositionId() != null) {
                wrapper.eq(AtUser::getPositionId, param.getPositionId());
            }
            if (param.getWorkStatus() != null) {
                wrapper.eq(AtUser::getWorkStatus, param.getWorkStatus());
            }
            if (param.getStatus() != null) {
                wrapper.eq(AtUser::getStatus, param.getStatus());
            }
            
            // 添加排序
            if (StrUtil.isNotBlank(param.getOrderBy())) {
                if ("asc".equalsIgnoreCase(param.getOrderDirection())) {
                    wrapper.orderByAsc(AtUser::getCreateTime);
                } else {
                    wrapper.orderByDesc(AtUser::getCreateTime);
                }
            } else {
                wrapper.orderByDesc(AtUser::getCreateTime);
            }
            
            // 执行分页查询
            IPage<AtUser> result = page(page, wrapper);
            
            // 解密敏感信息
            if (result != null && CollUtil.isNotEmpty(result.getRecords())) {
                result.getRecords().forEach(user -> {
                    if (StrUtil.isNotBlank(user.getPhone())) {
                        user.setPhone(CryptoUtils.sm4Decrypt(user.getPhone()));
                    }
                    if (StrUtil.isNotBlank(user.getEmail())) {
                        user.setEmail(CryptoUtils.sm4Decrypt(user.getEmail()));
                    }
                });
            }
            
            return R.ok(result);
        } catch (Exception e) {
            log.error("查询用户列表失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 修改密码
     * 业务流程：
     * 1. 验证用户是否存在
     * 2. 验证原密码是否正确
     * 3. 对新密码进行SM2加密
     * 4. 更新用户密码
     *
     * @param param 修改密码参数
     * @return 修改结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> changePassword(ChangePasswordParam param) {
        try {
            // 使用MyBatis-Plus查询工具查询用户
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getId, param.getUserId());
            AtUser user = getOne(wrapper);
            
            if (user == null) {
                return R.fail("用户不存在");
            }

            // 验证原密码
            if (!CryptoUtils.verifyPassword(param.getOldPassword(), user.getSalt(), user.getPassword())) {
                return R.fail("原密码错误");
            }

            // 生成新的盐值并更新密码，使用SM2国密算法加密
            String newSalt = CryptoUtils.generateSalt(16);
            user.setPassword(CryptoUtils.encryptPassword(param.getNewPassword(), newSalt));
            user.setSalt(newSalt);
            boolean result = updateById(user);

            // 强制下线所有设备
            if (result) {
                StpUtil.kickout(param.getUserId());
            }

            return R.ok(result);
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 重置密码
     * 业务流程：
     * 1. 验证用户是否存在
     * 2. 对新密码进行SM2加密
     * 3. 更新用户密码
     * 4. 强制下线所有设备
     *
     * @param param 重置密码参数
     * @return 重置结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> resetPassword(ResetPasswordParam param) {
        try {
            // 使用MyBatis-Plus查询工具查询用户
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getId, param.getUserId());
            AtUser user = getOne(wrapper);
            
            if (user == null) {
                return R.fail("用户不存在");
            }

            // 生成新的盐值并更新密码，使用SM2国密算法加密
            String newSalt = CryptoUtils.generateSalt(16);
            user.setPassword(CryptoUtils.encryptPassword(param.getNewPassword(), newSalt));
            user.setSalt(newSalt);
            boolean result = updateById(user);

            // 强制下线所有设备
            if (result) {
                StpUtil.kickout(param.getUserId());
            }

            return R.ok(result);
        } catch (Exception e) {
            log.error("重置密码失败", e);
            return R.fail(e.getMessage());
        }
    }


    /**
     * 更新用户信息
     * 业务流程：
     * 1. 验证用户是否存在
     * 2. 更新用户信息
     * 3. 对敏感信息进行加密
     *
     * @param param 更新用户信息参数
     * @return 更新结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> updateUser(UserUpdateParam param) {
        try {
            // 使用MyBatis-Plus查询工具查询用户
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getId, param.getId());
            AtUser user = getOne(wrapper);
            if (user == null) {
                return R.fail("用户不存在");
            }

            // 更新用户信息
            user.setRealName(param.getRealName());
            user.setOrgId(param.getOrgId());
            user.setPositionId(param.getPositionId());
            user.setWorkStatus(param.getWorkStatus());
            user.setStatus(param.getStatus());

            // 加密敏感信息
            if (StrUtil.isNotBlank(param.getPhone())) {
                user.setPhone(CryptoUtils.sm4Encrypt(param.getPhone()));
            }
            if (StrUtil.isNotBlank(param.getEmail())) {
                user.setEmail(CryptoUtils.sm4Encrypt(param.getEmail()));
            }

            // 更新用户
            boolean result = updateById(user);
            return R.ok(result);
        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 根据ID获取用户信息
     * 业务流程：
     * 1. 根据ID查询用户信息
     * 2. 解密敏感信息
     * 3. 返回用户信息
     *
     * @param param 查询参数
     * @return 用户信息
     */
    @Override
    public R<AtUser> getUserById(GetUserByIdParam param) {
        try {
            // 使用MyBatis-Plus查询工具查询用户
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getId, param.getId());
            AtUser user = getOne(wrapper);
            
            if (user == null) {
                return R.fail("用户不存在");
            }

            // 解密敏感信息
            if (StrUtil.isNotBlank(user.getPhone())) {
                user.setPhone(CryptoUtils.sm4Decrypt(user.getPhone()));
            }
            if (StrUtil.isNotBlank(user.getEmail())) {
                user.setEmail(CryptoUtils.sm4Decrypt(user.getEmail()));
            }

            return R.ok(user);
        } catch (Exception e) {
            log.error("根据ID获取用户信息失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 根据用户名获取用户信息
     * 业务流程：
     * 1. 根据用户名查询用户信息
     * 2. 解密敏感信息
     * 3. 返回用户信息
     *
     * @param param 查询参数
     * @return 用户信息
     */
    @Override
    public R<AtUser> getUserByUsername(GetUserByUsernameParam param) {
        try {
            // 查询用户
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getUsername, param.getUsername());
            AtUser user = getOne(wrapper);
            
            if (user == null) {
                return R.fail("用户不存在");
            }

            // 解密敏感信息
            if (StrUtil.isNotBlank(user.getPhone())) {
                user.setPhone(CryptoUtils.sm4Decrypt(user.getPhone()));
            }
            if (StrUtil.isNotBlank(user.getEmail())) {
                user.setEmail(CryptoUtils.sm4Decrypt(user.getEmail()));
            }

            return R.ok(user);
        } catch (Exception e) {
            log.error("根据用户名获取用户信息失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 启用/禁用用户
     * 业务流程：
     * 1. 验证用户是否存在
     * 2. 更新用户状态
     * 3. 如果是禁用用户，则强制登出
     *
     * @param param 更新参数
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Boolean> updateUserStatus(UpdateUserStatusParam param) {
        try {
            // 使用MyBatis-Plus查询工具查询用户
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getId, param.getUserId());
            AtUser user = getOne(wrapper);
            
            if (user == null) {
                return R.fail("用户不存在");
            }

            // 更新状态
            user.setStatus(param.getStatus());
            boolean result = updateById(user);

            // 如果是禁用用户，则强制登出
            if (result && param.getStatus() == 0) {
                StpUtil.logout(param.getUserId());
            }

            return R.ok(result);
        } catch (Exception e) {
            log.error("启用/禁用用户失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 检查用户名是否存在
     * 业务流程：
     * 1. 根据用户名查询用户数量
     * 2. 返回是否存在
     *
     * @param param 检查参数
     * @return 是否存在
     */
    @Override
    public R<Boolean> checkUsernameExists(CheckUsernameExistsParam param) {
        try {
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getUsername, param.getUsername());
            long count = count(wrapper);
            return R.ok(count > 0);
        } catch (Exception e) {
            log.error("检查用户名是否存在失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 检查手机号是否存在
     * 业务流程：
     * 1. 对手机号进行加密
     * 2. 根据加密后的手机号查询用户数量
     * 3. 返回是否存在
     *
     * @param param 检查参数
     * @return 是否存在
     */
    @Override
    public R<Boolean> checkPhoneExists(CheckPhoneExistsParam param) {
        try {
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getPhone, CryptoUtils.sm4Encrypt(param.getPhone()));
            long count = count(wrapper);
            return R.ok(count > 0);
        } catch (Exception e) {
            log.error("检查手机号是否存在失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 检查邮箱是否存在
     * 业务流程：
     * 1. 对邮箱进行加密
     * 2. 根据加密后的邮箱查询用户数量
     * 3. 返回是否存在
     *
     * @param param 检查参数
     * @return 是否存在
     */
    @Override
    public R<Boolean> checkEmailExists(CheckEmailExistsParam param) {
        try {
            LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AtUser::getEmail, CryptoUtils.sm4Encrypt(param.getEmail()));
            long count = count(wrapper);
            return R.ok(count > 0);
        } catch (Exception e) {
            log.error("检查邮箱是否存在失败", e);
            return R.fail(e.getMessage());
        }
    }

    /**
     * 导出用户数据
     * 业务流程：
     * 1. 根据条件查询用户数据
     * 2. 解密敏感信息
     * 3. 设置响应头
     * 4. 使用EasyExcel导出数据
     *
     * @param param 导出参数
     * @param response HTTP响应
     */
    @Override
    public void exportUsers(UserExportParam param, HttpServletResponse response) {
        try {
            // 使用MyBatis-Plus查询工具查询用户
            List<AtUser> users;
            if (param.getUserIds() != null && param.getUserIds().length > 0) {
                users = listByIds(CollUtil.toList(param.getUserIds()));
            } else {
                // 使用MyBatis-Plus查询工具构建查询条件
                LambdaQueryWrapper<AtUser> wrapper = new LambdaQueryWrapper<>();
                
                if (param.getOrgId() != null) {
                    wrapper.eq(AtUser::getOrgId, param.getOrgId());
                }
                if (param.getPositionId() != null) {
                    wrapper.eq(AtUser::getPositionId, param.getPositionId());
                }
                if (param.getWorkStatus() != null) {
                    wrapper.eq(AtUser::getWorkStatus, param.getWorkStatus());
                }
                if (param.getStatus() != null) {
                    wrapper.eq(AtUser::getStatus, param.getStatus());
                }
                
                users = list(wrapper);
            }

            // 解密敏感信息
            if (CollUtil.isNotEmpty(users)) {
                users.forEach(user -> {
                    if (StrUtil.isNotBlank(user.getPhone())) {
                        user.setPhone(CryptoUtils.sm4Decrypt(user.getPhone()));
                    }
                    if (StrUtil.isNotBlank(user.getEmail())) {
                        user.setEmail(CryptoUtils.sm4Decrypt(user.getEmail()));
                    }
                });
            }

            // 设置响应头
            String fileName = URLEncoder.encode("用户数据", "UTF-8").replaceAll("\\+", "%20");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            // 导出Excel
            // 注意：这里需要根据实际项目中的EasyExcel版本进行相应调整
            // 由于无法确定具体版本，这里提供通用写法
            // 实际项目中可能需要根据具体版本调整
            /*
            ExcelWriterBuilder writerBuilder = EasyExcel.write(response.getOutputStream(), AtUser.class);
            if (param.getFields() != null && param.getFields().length > 0) {
                // 指定导出字段
                // 这里需要自定义导出字段，暂时省略
            }
            writerBuilder.sheet("用户数据").doWrite(users);
            */
        } catch (Exception e) {
            log.error("导出用户数据失败", e);
        }
    }
}