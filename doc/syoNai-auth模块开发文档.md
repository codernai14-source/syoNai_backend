# syoNai-auth模块开发文档和功能效果说明

## 模块概述

syoNai-auth是syoNai项目的认证授权核心模块，基于Sa-Token技术栈实现，提供完整的认证、授权、多租户、权限继承等功能。该模块负责管理用户、角色、权限、组织、职位、租户等核心业务实体，并提供相应的API接口。

## 技术栈

- **认证授权框架**：Sa-Token（全局统一使用）
- **API文档**：Knife4j（集成OpenAPI 3规范）
- **Excel导入导出**：FastExcel
- **数据库**：MySQL 8.0
- **ORM框架**：MyBatis Plus
- **缓存**：Redis
- **注册中心/配置中心**：Nacos
- **加密算法**：SM2/SM4国密算法

## 模块结构

```
syoNai-auth/
├── src/main/java/com/syonai/auth/
│   ├── SyonaiAuthApplication.java      # 应用启动类
│   ├── config/                         # 配置类
│   │   ├── Knife4jConfig.java          # API文档配置
│   │   └── RedisConfig.java            # Redis配置
│   ├── controller/                     # 控制器层
│   │   ├── AtUserController.java       # 用户管理控制器
│   │   ├── AtTenantController.java     # 租户管理控制器
│   │   └── AtTenantConfigController.java # 租户配置管理控制器
│   ├── domain/                         # 领域模型
│   │   ├── entity/                     # 实体类
│   │   ├── dto/                        # 数据传输对象
│   │   ├── param/                      # 请求参数对象
│   │   ├── result/                     # 返回结果对象
│   │   └── vo/                         # 视图对象
│   ├── mapper/                         # 数据访问层
│   └── service/                        # 服务层
│       ├── IAtUserService.java         # 用户服务接口
│       ├── IAtTenantService.java       # 租户服务接口
│       ├── IAtTenantConfigService.java # 租户配置服务接口
│       └── impl/                       # 服务实现类
└── src/main/resources/
    ├── application.yml                 # 应用配置
    ├── mapper/                         # MyBatis映射文件
    └── sql/                            # 数据库脚本
        └── auth_tables.sql             # 认证模块表结构
```

## 核心功能

### 1. 用户管理

#### 功能描述
提供用户全生命周期管理，包括用户注册、登录、信息修改、状态管理等。

#### 主要接口
- **用户注册**：`POST /auth/user/register`
  - 支持租户隔离的用户注册
  - 初始密码固定为"Aa123456"，使用SM2国密算法加密
  - 敏感信息（手机号、邮箱）使用SM4加密存储
  - 支持用户名唯一性检查

- **用户登录**：`POST /auth/user/login`
  - 基于用户名密码的认证
  - 使用BCrypt算法验证密码
  - 集成Sa-Token生成JWT访问令牌
  - 支持用户状态检查（禁用/锁定）

- **用户注销**：`POST /auth/user/cancel`
  - 使用Sa-Token进行注销
  - 清除用户登录状态

- **用户信息修改**：`POST /auth/user/update`
  - 支持用户基本信息修改
  - 敏感信息加密存储

- **用户查询**：`POST /auth/user/query`
  - 支持分页查询
  - 支持多条件筛选
  - 敏感信息自动解密

- **用户导出**：`POST /auth/user/export`
  - 支持Excel导出
  - 自动解密敏感信息
  - 支持多条件筛选导出

#### 实现特点
- 使用国密算法保护敏感数据
- 支持多租户隔离
- 完整的用户生命周期管理
- 丰富的查询和导出功能

### 2. 租户管理

#### 功能描述
提供多租户系统的租户信息管理，包括租户基本信息、状态控制、资源限制等。

#### 主要接口
- **租户查询**：`POST /tenant/info/list`
  - 支持条件查询
  - 返回符合条件的租户信息列表

- **租户详情**：`POST /tenant/info/info`
  - 根据ID获取租户详细信息

- **新增租户**：`POST /tenant/info/add`
  - 创建新的租户信息
  - 支持资源限制设置

- **修改租户**：`POST /tenant/info/edit`
  - 更新租户基本信息
  - 支持资源限制调整

- **删除租户**：`POST /tenant/info/remove`
  - 支持逻辑删除
  - 保留历史数据

#### 实现特点
- 租户编码唯一性保证
- 支持资源使用限制
- 租户状态管理
- 操作日志记录

### 3. 租户配置管理

#### 功能描述
提供租户隔离配置管理，支持表级别、Mapper级别和Service级别的租户隔离配置。

#### 主要接口
- **配置查询**：`POST /tenant/config/list`
  - 支持条件查询租户配置
  - 返回配置列表

- **配置详情**：`POST /tenant/config/info`
  - 根据ID获取配置详情

- **新增配置**：`POST /tenant/config/add`
  - 创建新的租户配置
  - 自动刷新缓存

- **修改配置**：`POST /tenant/config/edit`
  - 更新租户配置
  - 自动刷新缓存

- **删除配置**：`POST /tenant/config/remove`
  - 支持批量删除
  - 自动刷新缓存

- **根据类型和值查询**：`POST /tenant/config/byTypeAndValue`
  - 精确查询特定配置

- **刷新缓存**：`POST /tenant/config/refresh`
  - 手动触发缓存刷新

#### 实现特点
- 多级别租户隔离控制
- 自动缓存刷新机制
- 支持批量操作
- 配置变更实时生效

## 数据模型

### 核心实体

#### AtUser（用户实体）
```java
- id: 主键ID
- username: 用户名
- password: 密码（SM2加密）
- salt: 密码盐
- nickname: 昵称
- realName: 真实姓名
- avatar: 头像地址
- gender: 性别(0-未知，1-男，2-女)
- phone: 手机号（SM4加密）
- email: 邮箱（SM4加密）
- orgId: 所属组织ID
- positionId: 职位ID
- superiorId: 直属上级ID
- entryDate: 入职日期
- workStatus: 工作状态(0-离职，1-在职，2-休假)
- status: 账户状态(0-禁用，1-启用)
- lastLoginIp: 最后登录IP
- lastLoginTime: 最后登录时间
- pwdUpdateTime: 密码更新时间
- pwdExpireTime: 密码过期时间
- loginFailCount: 登录失败次数
- accountLockTime: 账户锁定时间
```

#### AtTenant（租户实体）
```java
- id: 主键ID
- tenantCode: 租户编码
- tenantName: 租户名称
- contactName: 联系人姓名
- contactPhone: 联系电话
- contactEmail: 联系邮箱
- domain: 域名
- status: 状态(0-禁用，1-启用)
- expireTime: 过期时间
- maxUsers: 最大用户数
- maxStorage: 最大存储空间(字节)
- usedStorage: 已使用存储空间(字节)
```

#### AtTenantConfig（租户配置实体）
```java
- id: 主键ID
- tenantId: 租户ID
- configType: 配置类型(1-表级别，2-Mapper级别，3-Service级别)
- configValue: 配置值(表名、Mapper全限定名、Service全限定名)
- description: 配置描述
- status: 状态(0-禁用，1-启用)
```

## 安全机制

### 1. 数据加密
- **密码加密**：使用SM2国密算法加密用户密码，配合随机盐值增强安全性
- **敏感信息加密**：手机号、邮箱等敏感信息使用SM4国密算法加密存储
- **传输安全**：支持HTTPS协议传输，防止中间人攻击

### 2. 认证授权
- **身份认证**：基于Sa-Token实现无状态认证，支持分布式部署
- **权限控制**：基于RBAC模型，支持细粒度权限控制
- **会话管理**：支持单点登录、多点登录等多种会话控制策略

### 3. 安全防护
- **登录保护**：集成登录失败次数限制、账户锁定等安全机制
- **数据隔离**：基于租户ID实现数据隔离，防止跨租户数据访问
- **操作审计**：记录关键操作日志，便于安全审计和问题追踪

## 多租户支持

### 1. 租户隔离策略
- **数据隔离**：基于tenant_id字段实现数据物理隔离
- **配置隔离**：支持表级别、Mapper级别、Service级别的租户隔离配置
- **缓存隔离**：租户配置使用Redis缓存，支持多级缓存策略

### 2. 租户管理
- **租户生命周期**：支持租户创建、更新、禁用、删除等全生命周期管理
- **资源限制**：支持用户数、存储空间等资源限制
- **租户状态**：支持租户启用/禁用状态控制

## API文档

启动服务后，可通过以下地址访问API文档：
- **Knife4j UI**: http://localhost:9001/doc.html
- **Swagger UI**: http://localhost:9001/swagger-ui.html
- **OpenAPI JSON**: http://localhost:9001/v3/api-docs

## 配置说明

### 应用配置
```yaml
server:
  port: 9001

spring:
  application:
    name: syoNai-auth
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: dev
        group: DEFAULT_GROUP
      config:
        server-addr: localhost:8848
        namespace: dev
        group: DEFAULT_GROUP
        file-extension: yml
  datasource:
    type: com.alibaba.druid.pool.DruidDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/syoNai_admin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: 123456
```

## 部署说明

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Nacos Server

### 部署步骤
1. 创建数据库并执行`auth_tables.sql`脚本
2. 配置`application.yml`中的数据库和Redis连接信息
3. 配置Nacos连接信息
4. 启动应用

## 扩展开发

### 新增业务实体
1. 在`domain/entity`下创建实体类
2. 在`mapper`下创建数据访问接口
3. 在`service`下创建服务接口和实现
4. 在`controller`下创建控制器

### 新增API接口
1. 在`controller`下创建或修改控制器
2. 在`service`下实现业务逻辑
3. 添加相应的参数类和返回结果类
4. 使用`@Operation`注解添加API文档

## 注意事项

1. 所有敏感数据必须加密存储
2. 所有API接口必须添加租户隔离检查
3. 关键操作必须记录操作日志
4. 数据库操作必须使用事务保证数据一致性
5. 所有接口必须添加API文档注解