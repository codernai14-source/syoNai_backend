package com.syonai.auth.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.syonai.auth.domain.entity.AtUser;
import com.syonai.auth.domain.param.user.*;
import com.syonai.auth.service.IAtUserService;
import com.syonai.common.annotation.OperateLog;
import com.syonai.common.core.domain.R;
import com.syonai.common.enums.BusinessType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 用户控制器
 *
 * @author lyq
 * @date 2025-10-16
 */
@Slf4j
@RestController
@RequestMapping("/auth/user")
@Tag(name = "用户管理", description = "用户相关接口")
public class AtUserController {

    @Autowired
    private IAtUserService userService;

    /**
     * 用户注册
     *
     * <p>该方法用于处理用户注册请求，创建新用户账户并保存到系统。根据新的业务需求，
     * 用户注册时必填项仅为租户ID、用户账号（用于登录）和用户名（允许重复），其余字段均为非必填。
     * 初始密码固定为"Aa123456"，并使用SM2国密算法进行加密存储，确保密码安全。</p>
     *
     * <p><b>业务流程：</b></p>
     * <ol>
     *   <li>参数校验：验证租户ID、用户账号、用户名等必填信息是否符合规范</li>
     *   <li>唯一性检查：验证用户账号是否已被注册（用户名允许重复）</li>
     *   <li>密码设置：使用固定初始密码"Aa123456"，采用SM2国密算法加密</li>
     *   <li>敏感信息加密：对手机号、邮箱等敏感信息进行SM4加密存储</li>
     *   <li>用户创建：构建用户实体并设置默认状态为启用</li>
     *   <li>数据持久化：将用户信息保存到数据库并返回注册结果</li>
     * </ol>
     *
     * <p><b>核心逻辑：</b></p>
     * <ul>
     *   <li>密码安全：采用SM2国密算法加密密码，符合国家密码安全标准</li>
     *   <li>数据加密：敏感信息使用国密SM4算法加密存储，保护用户隐私</li>
     *   <li>事务管理：使用事务确保注册操作的原子性，避免数据不一致</li>
     *   <li>异常处理：完善的异常捕获和处理机制，提供友好的错误提示</li>
     *   <li>操作日志：记录用户注册操作，便于审计和追踪</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>新用户首次注册系统账号</li>
     *   <li>管理员为员工创建系统账号</li>
     *   <li>批量用户导入过程中的单个用户创建</li>
     * </ul>
     *
     * @param param 用户注册参数，包含以下字段：
     *              <ul>
     *                <li>tenantId: Long - 租户ID，必填，用于关联租户管理信息</li>
     *                <li>username: String - 用户账号，必填，4-20个字符，用于登录</li>
     *                <li>realName: String - 用户名，必填，允许重复，不超过50个字符</li>
     *                <li>nickname: String - 昵称，非必填，不超过50个字符</li>
     *                <li>gender: Integer - 性别，非必填，0-未知，1-男，2-女</li>
     *                <li>phone: String - 手机号，非必填，符合中国大陆手机号格式</li>
     *                <li>email: String - 邮箱地址，非必填，符合标准邮箱格式</li>
     *                <li>orgId: Long - 所属组织ID，非必填</li>
     *                <li>positionId: Long - 职位ID，非必填</li>
     *                <li>superiorId: Long - 直属上级ID，非必填</li>
     *                <li>entryDate: String - 入职日期，非必填</li>
     *                <li>idCard: String - 身份证号，非必填，符合身份证格式</li>
     *                <li>workStatus: Integer - 工作状态，非必填</li>
     *              </ul>
     * @return R&lt;Boolean&gt; 统一响应结果，包含：
     *         <ul>
     *           <li>code: 响应状态码，200表示成功，其他表示失败</li>
     *           <li>msg: 响应消息，成功时为"操作成功"，失败时为具体错误信息</li>
     *           <li>data: Boolean - 注册结果，true表示注册成功，false表示注册失败</li>
     *         </ul>
     * @see UserRegisterParam
     * @see IAtUserService#register(UserRegisterParam)
     * @author lyq
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "用户注册接口")
    @OperateLog(title = "用户注册", businessType = BusinessType.INSERT)
    public R<Boolean> register(@RequestBody UserRegisterParam param) {
        return userService.register(param);
    }

    /**
     * 用户登录
     *
     * <p>该方法用于处理用户登录请求，验证用户身份并生成访问令牌。支持用户名密码认证、
     * 账号状态检查、令牌生成等核心功能，确保系统安全访问控制。</p>
     *
     * <p><b>业务流程：</b></p>
     * <ol>
     *   <li>参数校验：验证用户名和密码是否为空</li>
     *   <li>用户查询：根据用户名查询用户信息</li>
     *   <li>密码验证：使用BCrypt算法验证用户密码是否正确</li>
     *   <li>状态检查：验证用户账号是否被禁用或锁定</li>
     *   <li>令牌生成：使用Sa-Token框架生成JWT访问令牌</li>
     *   <li>登录记录：记录用户登录日志，包括IP地址和时间</li>
     *   <li>令牌返回：返回生成的令牌供客户端后续请求使用</li>
     * </ol>
     *
     * <p><b>核心逻辑：</b></p>
     * <ul>
     *   <li>安全认证：采用BCrypt算法验证密码，防止彩虹表攻击</li>
     *   <li>令牌管理：基于Sa-Token实现无状态认证，支持分布式部署</li>
     *   <li>会话控制：支持单点登录、多点登录等多种会话控制策略</li>
     *   <li>安全防护：集成登录失败次数限制、IP白名单等安全机制</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>用户通过用户名密码登录系统</li>
     *   <li>第三方系统集成时的身份验证</li>
     *   <li>移动端APP用户登录认证</li>
     * </ul>
     *
     * @param param 用户登录参数，包含以下字段：
     *              <ul>
     *                <li>username: String - 用户名，系统唯一标识</li>
     *                <li>password: String - 用户密码，明文传输</li>
     *                <li>captcha: String - 验证码，可选，根据系统安全策略</li>
     *                <li>rememberMe: Boolean - 记住我选项，影响令牌有效期</li>
     *              </ul>
     * @return R&lt;String&gt; 统一响应结果，包含：
     *         <ul>
     *           <li>code: 响应状态码，200表示成功，其他表示失败</li>
     *           <li>msg: 响应消息，成功时为"操作成功"，失败时为具体错误信息</li>
     *           <li>data: String - JWT访问令牌，用于后续API请求的身份验证</li>
     *         </ul>
     * @see UserLoginParam
     * @see IAtUserService#login(UserLoginParam)
     * @author lyq
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录接口")
    public R<String> login(@RequestBody UserLoginParam param) {
        return userService.login(param);
    }



    /**
     * 用户注销
     * <p>
     * 处理用户注销请求，永久删除用户账户及相关数据。
     * 业务流程：
     * 1. 验证用户身份和权限
     * 2. 检查用户是否有关联的业务数据
     * 3. 删除用户相关数据（可根据业务需求选择软删除或硬删除）
     * 4. 记录注销日志
     * 5. 返回注销结果
     * </p>
     *
     * @param param 用户注销参数，包含用户ID和注销原因
     * @return 注销结果，成功返回true，失败返回false及错误信息
     */
    @PostMapping("/cancel")
    @Operation(summary = "用户注销", description = "用户注销接口")
    public R<Boolean> cancel(@RequestBody UserCancelParam param) {
        return userService.cancel(param);
    }

    /**
     * 修改用户信息
     * <p>
     * 处理用户信息修改请求，更新用户基本信息。
     * 业务流程：
     * 1. 验证用户身份和权限
     * 2. 检查修改后的信息是否合规（如邮箱格式、手机号格式等）
     * 3. 检查新邮箱/手机号是否已被其他用户使用
     * 4. 更新用户信息
     * 5. 记录修改日志
     * 6. 返回修改结果
     * </p>
     *
     * @param param 用户信息修改参数，包含用户ID和需要修改的信息
     * @return 修改结果，成功返回true，失败返回false及错误信息
     */
    @PostMapping("/update")
    @Operation(summary = "修改用户信息", description = "修改用户信息接口")
    public R<Boolean> updateUser(@RequestBody UserUpdateParam param) {
        return userService.updateUser(param);
    }

    /**
     * 修改密码
     *
     * <p>该方法用于处理用户密码修改请求，验证用户身份后更新登录密码。包含原密码验证、
     * 新密码强度检查、密码加密存储等核心逻辑，确保用户密码安全更新。</p>
     *
     * <p><b>业务流程：</b></p>
     * <ol>
     *   <li>身份验证：验证用户ID和原密码是否正确</li>
     *   <li>密码校验：检查新密码是否符合密码策略要求</li>
     *   <li>历史检查：验证新密码是否与历史密码重复（可选）</li>
     *   <li>密码加密：使用BCrypt算法对新密码进行安全加密</li>
     *   <li>密码更新：将加密后的密码更新到数据库</li>
     *   <li>会话清理：强制用户下线所有设备，要求重新登录</li>
     *   <li>日志记录：记录密码修改操作日志，包括时间和IP</li>
     * </ol>
     *
     * <p><b>核心逻辑：</b></p>
     * <ul>
     *   <li>密码安全：采用BCrypt哈希算法加密密码，支持自动加盐提高安全性</li>
     *   <li>会话管理：密码修改成功后强制所有设备下线，确保安全</li>
     *   <li>密码策略：支持密码复杂度、历史密码检查等多种安全策略</li>
     *   <li>事务保证：使用事务确保密码修改操作的原子性</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>用户定期更换密码，提高账号安全性</li>
     *   <li>用户怀疑密码泄露后紧急修改密码</li>
     *   <li>系统管理员强制用户修改初始密码</li>
     * </ul>
     *
     * @param param 修改密码参数，包含以下字段：
     *              <ul>
     *                <li>userId: Long - 用户ID，系统唯一标识</li>
     *                <li>oldPassword: String - 原密码，用于验证用户身份</li>
     *                <li>newPassword: String - 新密码，需符合密码策略要求</li>
     *                <li>confirmPassword: String - 确认新密码，必须与新密码一致</li>
     *              </ul>
     * @return R&lt;Boolean&gt; 统一响应结果，包含：
     *         <ul>
     *           <li>code: 响应状态码，200表示成功，其他表示失败</li>
     *           <li>msg: 响应消息，成功时为"操作成功"，失败时为具体错误信息</li>
     *           <li>data: Boolean - 修改结果，true表示修改成功，false表示修改失败</li>
     *         </ul>
     * @see ChangePasswordParam
     * @see IAtUserService#changePassword(ChangePasswordParam)
     * @author lyq
     */
    @PostMapping("/change-password")
    @Operation(summary = "修改密码", description = "修改密码接口")
    public R<Boolean> changePassword(@RequestBody ChangePasswordParam param) {
        return userService.changePassword(param);
    }

    /**
     * 重置密码
     *
     * <p>该方法用于处理管理员重置用户密码请求，在用户忘记密码或管理员需要重置密码时使用。
     * 包含权限验证、密码生成、加密存储、通知发送等核心逻辑，确保密码重置的安全性和可控性。</p>
     *
     * <p><b>业务流程：</b></p>
     * <ol>
     *   <li>权限验证：验证操作者是否有重置用户密码的权限</li>
     *   <li>用户检查：验证目标用户是否存在且状态正常</li>
     *   <li>密码生成：根据系统策略生成临时密码或使用指定新密码</li>
     *   <li>密码加密：使用BCrypt算法对新密码进行安全加密</li>
     *   <li>密码更新：将加密后的密码更新到数据库</li>
     *   <li>会话清理：强制用户下线所有设备，要求使用新密码重新登录</li>
     *   <li>通知发送：通过邮件或短信发送新密码给用户（可选）</li>
     *   <li>日志记录：记录密码重置操作日志，包括操作者、时间和原因</li>
     * </ol>
     *
     * <p><b>核心逻辑：</b></p>
     * <ul>
     *   <li>权限控制：只有具有管理员权限的用户才能重置其他用户密码</li>
     *   <li>密码安全：采用BCrypt哈希算法加密密码，支持自动加盐提高安全性</li>
     *   <li>会话管理：密码重置成功后强制所有设备下线，确保安全</li>
     *   <li>审计追踪：完整记录密码重置操作，满足安全审计要求</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>用户忘记密码，管理员重置为临时密码</li>
     *   <li>安全事件响应，强制重置可疑账号密码</li>
     *   <li>员工离职，管理员重置账号密码防止未授权访问</li>
     * </ul>
     *
     * @param param 重置密码参数，包含以下字段：
     *              <ul>
     *                <li>userId: Long - 目标用户ID，系统唯一标识</li>
     *                <li>newPassword: String - 新密码，可选，不提供则自动生成</li>
     *                <li>reason: String - 重置原因，用于审计记录</li>
     *                <li>notifyUser: Boolean - 是否通知用户，默认为true</li>
     *              </ul>
     * @return R&lt;Boolean&gt; 统一响应结果，包含：
     *         <ul>
     *           <li>code: 响应状态码，200表示成功，其他表示失败</li>
     *           <li>msg: 响应消息，成功时为"操作成功"，失败时为具体错误信息</li>
     *           <li>data: Boolean - 重置结果，true表示重置成功，false表示重置失败</li>
     *         </ul>
     * @see ResetPasswordParam
     * @see IAtUserService#resetPassword(ResetPasswordParam)
     * @author lyq
     */
    @PostMapping("/reset-password")
    @Operation(summary = "重置密码", description = "重置密码接口")
    public R<Boolean> resetPassword(@RequestBody ResetPasswordParam param) {
        return userService.resetPassword(param);
    }



    /**
     * 分页查询用户
     * <p>
     * 处理用户分页查询请求，根据条件获取用户列表。
     * 业务流程：
     * 1. 验证查询权限
     * 2. 构建查询条件
     * 3. 执行分页查询
     * 4. 过滤敏感信息
     * 5. 返回分页结果
     * </p>
     *
     * @param param 查询参数，包含分页信息和过滤条件
     * @return 分页查询结果，包含用户列表和分页信息
     */
    @PostMapping("/query")
    @Operation(summary = "分页查询用户", description = "分页查询用户接口")
    public R<IPage<AtUser>> queryUsers(@RequestBody UserQueryParam param) {
        return userService.queryUsers(param);
    }

    /**
     * 根据ID获取用户信息
     * <p>
     * 处理根据用户ID获取用户详情的请求。
     * 业务流程：
     * 1. 验证查询权限
     * 2. 根据ID查询用户信息
     * 3. 过滤敏感信息
     * 4. 返回用户信息
     * </p>
     *
     * @param param 查询参数，包含用户ID
     * @return 用户信息，成功返回用户详情，失败返回错误信息
     */
    @PostMapping("/get")
    @Operation(summary = "根据ID获取用户信息", description = "根据ID获取用户信息接口")
    public R<AtUser> getUserById(@RequestBody GetUserByIdParam param) {
        return userService.getUserById(param);
    }

    /**
     * 根据用户名获取用户信息
     * <p>
     * 处理根据用户名获取用户详情的请求。
     * 业务流程：
     * 1. 验证查询权限
     * 2. 根据用户名查询用户信息
     * 3. 过滤敏感信息
     * 4. 返回用户信息
     * </p>
     *
     * @param param 查询参数，包含用户名
     * @return 用户信息，成功返回用户详情，失败返回错误信息
     */
    @PostMapping("/get-by-username")
    @Operation(summary = "根据用户名获取用户信息", description = "根据用户名获取用户信息接口")
    public R<AtUser> getUserByUsername(@RequestBody GetUserByUsernameParam param) {
        return userService.getUserByUsername(param);
    }

    /**
     * 导出用户数据
     *
     * <p>该方法用于处理用户数据导出请求，将符合条件的用户信息导出为Excel文件。
     * 支持按条件筛选、敏感信息脱敏、自定义字段导出等核心功能，满足用户数据分析需求。</p>
     *
     * <p><b>业务流程：</b></p>
     * <ol>
     *   <li>权限验证：验证操作者是否有导出用户数据的权限</li>
     *   <li>参数解析：解析导出条件、字段选择等参数</li>
     *   <li>数据查询：根据条件查询用户数据，支持分页和过滤</li>
     *   <li>信息脱敏：对手机号、邮箱等敏感信息进行脱敏处理</li>
     *   <li>字段过滤：根据参数选择需要导出的字段</li>
     *   <li>文件生成：使用EasyExcel生成Excel文件流</li>
     *   <li>响应设置：设置HTTP响应头，指定文件名和内容类型</li>
     *   <li>文件传输：将Excel文件流写入HTTP响应</li>
     *   <li>日志记录：记录导出操作日志，包括操作者、时间和条件</li>
     * </ol>
     *
     * <p><b>核心逻辑：</b></p>
     * <ul>
     *   <li>数据安全：敏感信息自动脱敏，保护用户隐私</li>
     *   <li>性能优化：大数据量导出时采用分页查询，避免内存溢出</li>
     *   <li>灵活配置：支持自定义导出字段和导出条件</li>
     *   <li>流式处理：使用文件流传输，减少服务器内存占用</li>
     * </ul>
     *
     * <p><b>使用场景：</b></p>
     * <ul>
     *   <li>人力资源部门导出员工信息用于报表分析</li>
     *   <li>系统管理员定期备份用户数据</li>
     *   <li>审计部门导出特定用户信息进行合规检查</li>
     * </ul>
     *
     * @param param 导出参数，包含以下字段：
     *              <ul>
     *                <li>userIds: Long[] - 用户ID数组，为空则按条件查询</li>
     *                <li>orgId: Long - 组织ID，用于按组织筛选用户</li>
     *                <li>positionId: Long - 职位ID，用于按职位筛选用户</li>
     *                <li>workStatus: Integer - 工作状态，用于按工作状态筛选用户</li>
     *                <li>status: Integer - 账号状态，用于按账号状态筛选用户</li>
     *                <li>fields: String[] - 导出字段数组，为空则导出所有字段</li>
     *                <li>fileName: String - 自定义文件名，不包含扩展名</li>
     *              </ul>
     * @param response HTTP响应对象，用于输出Excel文件流
     * @see UserExportParam
     * @see IAtUserService#exportUsers(UserExportParam, HttpServletResponse)
     * @author lyq
     */
    @PostMapping("/export")
    @Operation(summary = "导出用户数据", description = "导出用户数据接口")
    public void exportUsers(@RequestBody UserExportParam param, HttpServletResponse response) {
        userService.exportUsers(param, response);
    }

    /**
     * 启用/禁用用户
     * <p>
     * 处理用户状态更新请求，启用或禁用用户账户。
     * 业务流程：
     * 1. 验证管理员权限
     * 2. 检查用户是否存在
     * 3. 更新用户状态
     * 4. 如果禁用用户，使所有已登录令牌失效
     * 5. 记录状态变更日志
     * 6. 发送状态变更通知（可选）
     * 7. 返回操作结果
     * </p>
     *
     * @param param 更新参数，包含用户ID和目标状态
     * @return 操作结果，成功返回true，失败返回false及错误信息
     */
    @PostMapping("/update-status")
    @Operation(summary = "启用/禁用用户", description = "启用/禁用用户接口")
    public R<Boolean> updateUserStatus(@RequestBody UpdateUserStatusParam param) {
        return userService.updateUserStatus(param);
    }

    /**
     * 检查用户名是否存在
     * <p>
     * 处理用户名存在性检查请求，用于注册或修改用户信息时的唯一性验证。
     * 业务流程：
     * 1. 接收用户名参数
     * 2. 查询数据库检查用户名是否存在
     * 3. 返回检查结果
     * </p>
     *
     * @param param 检查参数，包含用户名
     * @return 检查结果，存在返回true，不存在返回false
     */
    @PostMapping("/check-username")
    @Operation(summary = "检查用户名是否存在", description = "检查用户名是否存在接口")
    public R<Boolean> checkUsernameExists(@RequestBody CheckUsernameExistsParam param) {
        return userService.checkUsernameExists(param);
    }

    /**
     * 检查手机号是否存在
     * <p>
     * 处理手机号存在性检查请求，用于注册或修改用户信息时的唯一性验证。
     * 业务流程：
     * 1. 接收手机号参数
     * 2. 验证手机号格式
     * 3. 查询数据库检查手机号是否存在
     * 4. 返回检查结果
     * </p>
     *
     * @param param 检查参数，包含手机号
     * @return 检查结果，存在返回true，不存在返回false
     */
    @PostMapping("/check-phone")
    @Operation(summary = "检查手机号是否存在", description = "检查手机号是否存在接口")
    public R<Boolean> checkPhoneExists(@RequestBody CheckPhoneExistsParam param) {
        return userService.checkPhoneExists(param);
    }

    /**
     * 检查邮箱是否存在
     * <p>
     * 处理邮箱存在性检查请求，用于注册或修改用户信息时的唯一性验证。
     * 业务流程：
     * 1. 接收邮箱参数
     * 2. 验证邮箱格式
     * 3. 查询数据库检查邮箱是否存在
     * 4. 返回检查结果
     * </p>
     *
     * @param param 检查参数，包含邮箱
     * @return 检查结果，存在返回true，不存在返回false
     */
    @PostMapping("/check-email")
    @Operation(summary = "检查邮箱是否存在", description = "检查邮箱是否存在接口")
    public R<Boolean> checkEmailExists(@RequestBody CheckEmailExistsParam param) {
        return userService.checkEmailExists(param);
    }
}