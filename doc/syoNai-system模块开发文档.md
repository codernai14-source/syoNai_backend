# syoNai-system模块开发文档

## 模块概述

syoNai-system是系统的核心管理模块，负责提供系统基础管理功能，包括用户管理、角色管理、菜单管理、部门管理、岗位管理、字典管理、参数配置、通知公告等核心功能。该模块作为整个系统的基础支撑，为其他业务模块提供统一的组织架构和权限管理能力。

## 技术栈

- **Spring Boot**: 应用框架
- **Spring Cloud**: 微服务架构
- **Nacos**: 服务发现与配置中心
- **MyBatis Plus**: ORM框架
- **MySQL**: 数据持久化
- **Redis**: 分布式缓存
- **Sa-Token**: 认证授权框架
- **Druid**: 数据库连接池

## 模块结构

```
syoNai-system/
├── src/main/java/com/syonai/system/
│   ├── SyonaiSystemApplication.java   # 系统管理服务启动类
│   ├── api/                           # API接口定义
│   ├── controller/                    # 控制器层
│   ├── domain/                        # 领域模型
│   │   ├── dto/                       # 数据传输对象
│   │   ├── entity/                    # 实体类
│   │   ├── param/                     # 请求参数对象
│   │   ├── result/                    # 返回结果对象
│   │   └── vo/                        # 视图对象
│   ├── mapper/                        # 数据映射层
│   └── service/                       # 服务层
│       └── impl/                      # 服务实现层
└── src/main/resources/
    ├── application.yml                # 应用配置文件
    └── sql/                           # SQL脚本目录
        └── system_tables.sql          # 系统管理表结构
```

## 核心功能

### 1. 用户管理

#### 功能描述
提供用户全生命周期管理，包括用户注册、信息修改、状态管理、密码重置等功能。

#### 数据模型
- **表名**: sys_user
- **主要字段**:
  - user_id: 用户ID（主键）
  - user_name: 用户账号
  - nick_name: 用户昵称
  - email: 用户邮箱
  - phonenumber: 手机号码
  - sex: 用户性别（0男 1女 2未知）
  - avatar: 头像地址
  - password: 密码
  - status: 帐号状态（0正常 1停用）
  - del_flag: 删除标志（0代表存在 2代表删除）
  - login_ip: 最后登录IP
  - login_date: 最后登录时间

#### 主要功能
- 用户信息增删改查
- 用户状态管理（启用/禁用）
- 用户密码重置
- 用户导入导出
- 用户分配角色和岗位

### 2. 角色管理

#### 功能描述
提供角色权限管理，支持角色创建、权限分配、数据权限控制等功能。

#### 数据模型
- **表名**: sys_role
- **主要字段**:
  - role_id: 角色ID（主键）
  - role_name: 角色名称
  - role_key: 角色权限字符串
  - role_sort: 显示顺序
  - data_scope: 数据范围（1：全部数据权限 2：自定义数据权限 3：本部门数据权限 4：本部门及以下数据权限）
  - menu_check_strictly: 菜单树选择项是否关联显示
  - dept_check_strictly: 部门树选择项是否关联显示
  - status: 角色状态（0正常 1停用）

#### 主要功能
- 角色信息增删改查
- 角色权限分配（菜单权限）
- 角色数据权限设置
- 角色状态管理
- 角色分配用户

### 3. 菜单管理

#### 功能描述
提供系统菜单权限管理，支持菜单树结构管理、路由配置、权限标识等功能。

#### 数据模型
- **表名**: sys_menu
- **主要字段**:
  - menu_id: 菜单ID（主键）
  - menu_name: 菜单名称
  - parent_id: 父菜单ID
  - order_num: 显示顺序
  - path: 路由地址
  - component: 组件路径
  - query: 路由参数
  - is_frame: 是否为外链（0是 1否）
  - is_cache: 是否缓存（0缓存 1不缓存）
  - menu_type: 菜单类型（M目录 C菜单 F按钮）
  - visible: 菜单状态（0显示 1隐藏）
  - status: 菜单状态（0正常 1停用）
  - perms: 权限标识
  - icon: 菜单图标

#### 主要功能
- 菜单树结构管理
- 菜单增删改查
- 菜单权限配置
- 菜单排序调整
- 菜单图标配置

### 4. 部门管理

#### 功能描述
提供组织架构管理，支持部门树结构管理、部门层级关系维护等功能。

#### 数据模型
- **表名**: sys_dept
- **主要字段**:
  - dept_id: 部门ID（主键）
  - parent_id: 父部门ID
  - ancestors: 祖级列表
  - dept_name: 部门名称
  - order_num: 显示顺序
  - leader: 负责人
  - phone: 联系电话
  - email: 邮箱
  - status: 部门状态（0正常 1停用）

#### 主要功能
- 部门树结构管理
- 部门增删改查
- 部门层级关系维护
- 部门状态管理
- 部门负责人设置

### 5. 岗位管理

#### 功能描述
提供岗位信息管理，支持岗位创建、岗位分配等功能。

#### 数据模型
- **表名**: sys_post
- **主要字段**:
  - post_id: 岗位ID（主键）
  - post_code: 岗位编码
  - post_name: 岗位名称
  - post_sort: 显示顺序
  - status: 状态（0正常 1停用）

#### 主要功能
- 岗位信息增删改查
- 岗位状态管理
- 岗位排序调整
- 岗位分配用户

### 6. 字典管理

#### 功能描述
提供系统字典数据管理，支持字典类型和字典数据的维护。

#### 数据模型
- **字典类型表**: sys_dict_type
  - dict_id: 字典主键
  - dict_name: 字典名称
  - dict_type: 字典类型
  - status: 状态（0正常 1停用）

- **字典数据表**: sys_dict_data
  - dict_code: 字典编码
  - dict_sort: 字典排序
  - dict_label: 字典标签
  - dict_value: 字典键值
  - dict_type: 字典类型
  - css_class: 样式属性
  - list_class: 表格回显样式
  - is_default: 是否默认（Y是 N否）

#### 主要功能
- 字典类型管理
- 字典数据管理
- 字典缓存管理
- 字典导入导出

### 7. 参数配置

#### 功能描述
提供系统参数配置管理，支持系统参数的动态配置。

#### 数据模型
- **表名**: sys_config
- **主要字段**:
  - config_id: 参数主键
  - config_name: 参数名称
  - config_key: 参数键名
  - config_value: 参数键值
  - config_type: 系统内置（Y是 N否）

#### 主要功能
- 参数配置增删改查
- 参数缓存管理
- 参数导入导出

### 8. 通知公告

#### 功能描述
提供系统通知公告管理，支持公告发布、公告类型管理等功能。

#### 数据模型
- **表名**: sys_notice
- **主要字段**:
  - notice_id: 公告ID（主键）
  - notice_title: 公告标题
  - notice_type: 公告类型（1通知 2公告）
  - notice_content: 公告内容
  - status: 公告状态（0正常 1关闭）

#### 主要功能
- 通知公告增删改查
- 公告类型管理
- 公告状态管理
- 公告发布管理

### 9. 操作日志

#### 功能描述
提供系统操作日志记录，记录用户操作行为，便于审计和问题追踪。

#### 数据模型
- **表名**: sys_oper_log
- **主要字段**:
  - oper_id: 日志主键
  - title: 模块标题
  - business_type: 业务类型（0其它 1新增 2修改 3删除）
  - method: 方法名称
  - request_method: 请求方式
  - operator_type: 操作类别（0其它 1后台用户 2手机端用户）
  - oper_name: 操作人员
  - dept_name: 部门名称
  - oper_url: 请求URL
  - oper_ip: 主机地址
  - oper_location: 操作地点
  - oper_param: 请求参数
  - json_result: 返回参数
  - status: 操作状态（0正常 1异常）
  - error_msg: 错误消息
  - oper_time: 操作时间

#### 主要功能
- 操作日志自动记录
- 操作日志查询
- 操作日志导出
- 操作日志清理

## 关联关系

### 1. 用户-角色关系
- **关联表**: sys_user_role
- **关系**: 多对多关系
- **说明**: 一个用户可以拥有多个角色，一个角色可以分配给多个用户

### 2. 角色-菜单关系
- **关联表**: sys_role_menu
- **关系**: 多对多关系
- **说明**: 一个角色可以拥有多个菜单权限，一个菜单可以分配给多个角色

### 3. 角色-部门关系
- **关联表**: sys_role_dept
- **关系**: 多对多关系
- **说明**: 一个角色可以拥有多个部门数据权限，一个部门可以分配给多个角色

### 4. 用户-岗位关系
- **关联表**: sys_user_post
- **关系**: 多对多关系
- **说明**: 一个用户可以拥有多个岗位，一个岗位可以分配给多个用户

## 配置说明

### 1. 应用配置

```yaml
server:
  port: 9004

spring:
  application:
    name: syoNai-system
  profiles:
    active: dev
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: dev
        group: DEFAULT_GROUP
      config:
        server-addr: localhost:8848
        file-extension: yml
        namespace: dev
        group: DEFAULT_GROUP
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/syonai_admin?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: 123456
    druid:
      initial-size: 5
      min-idle: 5
      max-active: 20
      max-wait: 60000
      time-between-eviction-runs-millis: 60000
      min-evictable-idle-time-millis: 300000
      validation-query: SELECT 1
      test-while-idle: true
      test-on-borrow: false
      test-on-return: false
      pool-prepared-statements: true
      max-pool-prepared-statement-per-connection-size: 20
  data:
    redis:
      host: localhost
      port: 6379
      database: 0
      timeout: 10000ms
      lettuce:
        pool:
          max-active: 8
          max-wait: -1ms
          max-idle: 8
          min-idle: 0
```

### 2. MyBatis Plus配置

```yaml
mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  type-aliases-package: com.syonai.system.domain
  configuration:
    map-underscore-to-camel-case: true
    call-setters-on-nulls: true
    jdbc-type-for-null: 'null'
  global-config:
    db-config:
      id-type: AUTO
      logic-delete-field: delFlag
      logic-delete-value: 1
      logic-not-delete-value: 0
```

### 3. Sa-Token配置

```yaml
sa-token:
  token-name: Authorization
  timeout: 2592000
  activity-timeout: -1
  is-concurrent: true
  is-share: true
  token-style: uuid
  is-log: false
  is-print: false
  jwt-secret-key: abcdefghijklmnopqrstuvwxyz
```

### 4. 日志配置

```yaml
logging:
  level:
    com.syonai.system: debug
  pattern:
    console: '%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n'
```

## 安全机制

### 1. 认证机制
- 基于Sa-Token的认证机制
- 支持JWT令牌认证
- 支持会话管理
- 支持单点登录

### 2. 授权机制
- 基于RBAC的权限模型
- 支持菜单权限控制
- 支持按钮权限控制
- 支持数据权限控制

### 3. 数据安全
- 敏感数据加密存储
- SQL注入防护
- XSS攻击防护
- CSRF攻击防护

## 多租户支持

### 1. 租户隔离
- 基于租户ID的数据隔离
- 租户级别的权限隔离
- 租户级别的配置隔离

### 2. 租户管理
- 租户信息管理
- 租户状态管理
- 租户资源配额管理

## 监控与管理

### 1. 系统监控
- 服务健康检查
- 性能指标监控
- 资源使用监控

### 2. 日志管理
- 操作日志记录
- 错误日志记录
- 访问日志记录

## 部署说明

### 1. 环境要求
- **JDK**: 1.8+
- **MySQL**: 5.7+
- **Redis**: 3.0+
- **Nacos**: 2.0+

### 2. 部署步骤
1. 创建数据库`syonai_admin`
2. 执行`system_tables.sql`脚本初始化表结构
3. 修改`application.yml`中的数据库连接配置
4. 修改`application.yml`中的Redis连接配置
5. 修改`application.yml`中的Nacos连接配置
6. 启动应用

### 3. 健康检查
- 访问`http://localhost:9004/actuator/health`检查服务状态

## API文档

启动服务后，可通过以下地址访问API文档：
- Swagger UI: http://localhost:9004/swagger-ui.html
- OpenAPI JSON: http://localhost:9004/v3/api-docs

## 最佳实践

### 1. 权限设计
- 遵循最小权限原则
- 合理设计角色权限
- 定期审查权限分配

### 2. 数据安全
- 定期备份数据
- 敏感数据加密存储
- 访问日志审计

### 3. 性能优化
- 合理使用缓存
- 数据库索引优化
- 查询性能优化

## 总结

syoNai-system模块是整个系统的基础支撑模块，提供了完整的用户管理、角色管理、菜单管理、部门管理等核心功能。该模块采用标准的RBAC权限模型，支持灵活的权限配置和数据权限控制，为整个系统提供了统一的基础管理能力。通过多租户架构设计，确保了不同租户间的数据隔离，满足了企业级应用的需求。