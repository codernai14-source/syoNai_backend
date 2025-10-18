# syoNai-workflow模块开发文档

## 模块概述

syoNai-workflow是系统的工作流引擎模块，基于Flowable工作流引擎构建，提供完整的流程定义、流程实例管理、任务管理等功能。该模块负责处理系统中的业务流程，支持流程设计、流程部署、流程执行、任务分配、流程监控等核心功能，为业务系统提供灵活的流程编排能力。

## 技术栈

- **Flowable**: 开源工作流引擎
- **Spring Boot**: 应用框架
- **Spring Cloud**: 微服务架构
- **Nacos**: 服务发现与配置中心
- **MyBatis Plus**: ORM框架
- **MySQL**: 数据持久化
- **Redis**: 分布式缓存
- **Sa-Token**: 认证授权框架

## 模块结构

```
syoNai-workflow/
├── src/main/java/com/syonai/workflow/
│   ├── SyoNaiWorkflowApplication.java # 工作流服务启动类
│   ├── api/                           # API接口定义
│   ├── controller/                    # 控制器层
│   ├── domain/                        # 领域模型
│   │   ├── dto/                       # 数据传输对象
│   │   ├── entity/                    # 实体类
│   │   │   ├── WorkflowDefinition.java # 工作流定义实体
│   │   │   ├── WorkflowInstance.java  # 工作流实例实体
│   │   │   └── WorkflowTask.java      # 工作流任务实体
│   │   ├── param/                     # 请求参数对象
│   │   ├── result/                    # 返回结果对象
│   │   └── vo/                        # 视图对象
│   │       ├── WorkflowFormDataResponse.java # 工作流表单数据响应对象
│   │       └── WorkflowVariablesResponse.java # 工作流变量响应对象
│   ├── mapper/                        # 数据映射层
│   └── service/                       # 服务层
│       └── impl/                      # 服务实现层
└── src/main/resources/
    ├── application.yml                # 应用配置文件
    └── sql/                           # SQL脚本目录
        └── workflow_tables.sql        # 工作流表结构
```

## 核心功能

### 1. 流程定义管理

#### 功能描述
提供流程定义的全生命周期管理，包括流程设计、部署、版本控制、挂起/激活等功能。

#### 数据模型
- **表名**: workflow_definition
- **主要字段**:
  - id: 流程定义ID（主键）
  - process_key: 流程定义Key
  - process_name: 流程名称
  - version: 版本
  - category: 流程分类
  - form_key: 表单Key
  - description: 描述
  - is_latest: 是否最新版本
  - is_suspended: 是否挂起
  - tenant_id: 租户ID

#### 实体类
- **WorkflowDefinition**: 工作流定义实体类
  - definitionId: 流程定义ID
  - definitionKey: 流程定义Key
  - definitionName: 流程定义名称
  - version: 流程定义版本
  - deploymentId: 流程部署ID
  - resourceName: 流程资源名称
  - diagramResourceName: 流程图资源名称
  - description: 流程描述
  - category: 流程分类
  - latestVersion: 是否最新版本
  - suspended: 是否挂起
  - deploymentTime: 部署时间
  - xmlContent: 流程XML内容
  - diagramContent: 流程图内容（Base64编码）

#### 主要功能
- 流程定义部署
- 流程定义查询
- 流程定义版本管理
- 流程定义挂起/激活
- 流程图生成
- 流程定义删除

### 2. 流程实例管理

#### 功能描述
提供流程实例的全生命周期管理，包括流程启动、挂起、激活、删除等功能。

#### 数据模型
- **表名**: workflow_instance
- **主要字段**:
  - id: 流程实例ID（主键）
  - definition_id: 流程定义ID
  - process_key: 流程定义Key
  - version: 版本
  - business_key: 业务Key
  - status: 状态
  - start_time: 开始时间
  - end_time: 结束时间
  - duration: 持续时间(毫秒)
  - start_user_id: 发起人ID
  - start_user_name: 发起人名称
  - tenant_id: 租户ID

#### 实体类
- **WorkflowInstance**: 工作流实例实体类
  - instanceId: 流程实例ID
  - definitionId: 流程定义ID
  - definitionKey: 流程定义Key
  - definitionName: 流程定义名称
  - definitionVersion: 流程定义版本
  - startUserId: 流程发起人
  - startUserName: 流程发起人姓名
  - startTime: 流程开始时间
  - endTime: 流程结束时间
  - durationInMillis: 流程持续时间（毫秒）
  - status: 流程状态（running:运行中,completed:已完成,suspended:已挂起）
  - businessKey: 业务ID
  - variables: 流程变量
  - deleteReason: 删除原因

#### 主要功能
- 流程实例启动
- 流程实例查询
- 流程实例挂起/激活
- 流程实例删除
- 流程变量管理
- 流程历史查询

### 3. 任务管理

#### 功能描述
提供流程任务的管理，包括任务分配、任务认领、任务完成、任务转办等功能。

#### 数据模型
- **表名**: workflow_task
- **主要字段**:
  - id: 任务ID（主键）
  - instance_id: 流程实例ID
  - definition_id: 流程定义ID
  - task_key: 任务Key
  - task_type: 任务类型
  - assignee: 处理人
  - candidate_users: 候选用户
  - candidate_groups: 候选组
  - priority: 优先级
  - due_date: 截止时间
  - status: 状态
  - create_time: 创建时间
  - claim_time: 认领时间
  - start_time: 开始时间
  - end_time: 结束时间
  - duration: 持续时间(毫秒)
  - tenant_id: 租户ID

#### 实体类
- **WorkflowTask**: 工作流任务实体类
  - taskId: 任务ID
  - instanceId: 流程实例ID
  - definitionId: 流程定义ID
  - definitionKey: 流程定义Key
  - definitionName: 流程定义名称
  - taskName: 任务名称
  - taskKey: 任务Key
  - assignee: 任务处理人
  - assigneeName: 任务处理人姓名
  - candidateUsers: 候选人
  - candidateGroups: 候选组
  - dueDate: 任务到期时间
  - completionTime: 任务完成时间
  - durationInMillis: 任务持续时间（毫秒）
  - status: 任务状态（active:活动,completed:已完成,suspended:已挂起）
  - priority: 任务优先级
  - description: 任务描述
  - variables: 任务变量
  - businessKey: 业务ID
  - formKey: 表单Key
  - taskType: 任务类型（userTask:用户任务,serviceTask:服务任务）

#### 主要功能
- 待办任务查询
- 任务认领
- 任务完成
- 任务转办
- 任务委派
- 任务驳回
- 任务变量设置

### 4. 流程节点管理

#### 功能描述
提供流程节点的管理，包括节点配置、节点属性设置等功能。

#### 数据模型
- **表名**: workflow_node
- **主要字段**:
  - id: 节点ID（主键）
  - definition_id: 流程定义ID
  - node_name: 节点名称
  - node_type: 节点类型
  - position_x: X坐标
  - position_y: Y坐标
  - properties: 节点属性

#### 主要功能
- 节点信息查询
- 节点属性配置
- 节点位置管理

### 5. 流程连线管理

#### 功能描述
提供流程连线的管理，包括连线配置、条件表达式设置等功能。

#### 数据模型
- **表名**: workflow_edge
- **主要字段**:
  - id: 连线ID（主键）
  - definition_id: 流程定义ID
  - source_node_key: 源节点Key
  - target_node_key: 目标节点Key
  - condition_expression: 条件表达式

#### 主要功能
- 连线信息查询
- 连线条件配置
- 连线路径管理

### 6. 流程历史管理

#### 功能描述
提供流程历史记录的管理，包括流程操作记录、审批意见等功能。

#### 数据模型
- **表名**: workflow_history
- **主要字段**:
  - id: 历史ID（主键）
  - instance_id: 流程实例ID
  - task_id: 任务ID
  - node_name: 节点名称
  - action: 操作类型
  - action_user_id: 操作人ID
  - action_user_name: 操作人名称
  - action_time: 操作时间
  - comment: 意见

#### 主要功能
- 流程历史查询
- 审批意见记录
- 操作轨迹追踪

### 7. 表单数据管理

#### 功能描述
提供流程表单数据的管理，包括表单数据存储、表单数据查询等功能。

#### 视图对象
- **WorkflowFormDataResponse**: 工作流表单数据响应对象
  - formData: 表单数据

#### 主要功能
- 表单数据存储
- 表单数据查询
- 表单数据验证

### 8. 流程变量管理

#### 功能描述
提供流程变量的管理，包括变量设置、变量查询等功能。

#### 视图对象
- **WorkflowVariablesResponse**: 工作流变量响应对象
  - variables: 变量数据

#### 主要功能
- 流程变量设置
- 流程变量查询
- 流程变量类型转换

## 配置说明

### 1. 应用配置

```yaml
server:
  port: 9003

spring:
  application:
    name: syoNai-workflow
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
    url: jdbc:mysql://localhost:3306/syonai_workflow?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
    username: root
    password: 123456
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

### 2. 工作流配置

```yaml
# 工作流配置
workflow:
  engine:
    # 流程引擎类型（flowable/activiti）
    type: flowable
    # 是否自动部署流程定义
    auto-deploy: true
    # 流程定义存储位置
    definition-location: classpath:processes/
  # 流程图存储配置
  diagram:
    # 是否生成流程图
    generate: true
    # 流程图存储路径
    path: /diagrams/
```

### 3. MyBatis Plus配置

```yaml
mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  type-aliases-package: com.syonai.workflow.domain
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: false
    call-setters-on-nulls: true
    jdbc-type-for-null: 'null'
  global-config:
    db-config:
      id-type: AUTO
      logic-delete-field: delFlag
      logic-delete-value: 1
      logic-not-delete-value: 0
```

### 4. 日志配置

```yaml
logging:
  level:
    com.syonai.workflow: debug
    org.flowable: debug
  pattern:
    console: '%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n'
```

### 5. Feign配置

```yaml
feign:
  hystrix:
    enabled: true
  compression:
    request:
      enabled: true
    response:
      enabled: true
```

## 安全机制

### 1. 认证机制
- 基于Sa-Token的认证机制
- 支持JWT令牌认证
- 支持会话管理
- 支持单点登录

### 2. 授权机制
- 基于RBAC的权限模型
- 支持流程定义权限控制
- 支持流程实例权限控制
- 支持任务权限控制

### 3. 数据安全
- 流程数据加密存储
- 流程变量敏感信息保护
- 审批日志记录

## 多租户支持

### 1. 租户隔离
- 基于租户ID的流程数据隔离
- 租户级别的流程定义隔离
- 租户级别的流程实例隔离
- 租户级别的任务隔离

### 2. 租户管理
- 租户流程定义管理
- 租户流程实例管理
- 租户任务管理

## 监控与管理

### 1. 流程监控
- 流程实例状态监控
- 任务执行状态监控
- 流程性能监控
- 异常流程监控

### 2. 统计分析
- 流程执行统计
- 任务处理统计
- 流程效率分析
- 用户工作负载分析

## 部署说明

### 1. 环境要求
- **JDK**: 1.8+
- **MySQL**: 5.7+
- **Redis**: 3.0+
- **Nacos**: 2.0+

### 2. 部署步骤
1. 创建数据库`syonai_workflow`
2. 执行`workflow_tables.sql`脚本初始化表结构
3. 修改`application.yml`中的数据库连接配置
4. 修改`application.yml`中的Redis连接配置
5. 修改`application.yml`中的Nacos连接配置
6. 启动应用

### 3. 健康检查
- 访问`http://localhost:9003/actuator/health`检查服务状态

## API文档

启动服务后，可通过以下地址访问API文档：
- Swagger UI: http://localhost:9003/swagger-ui.html
- OpenAPI JSON: http://localhost:9003/v3/api-docs

## 最佳实践

### 1. 流程设计
- 遵循BPMN 2.0规范
- 合理设计流程节点
- 设置合理的审批路径
- 配置适当的条件表达式

### 2. 任务分配
- 合理设置任务处理人
- 配置候选用户和候选组
- 设置任务优先级
- 设置任务到期时间

### 3. 流程优化
- 定期分析流程效率
- 优化流程节点设计
- 减少不必要的审批环节
- 提高流程自动化程度

## 总结

syoNai-workflow模块是系统的工作流引擎核心组件，基于Flowable工作流引擎构建，提供了完整的流程定义、流程实例管理、任务管理等功能。该模块采用多租户架构设计，确保不同租户间的流程数据隔离，支持灵活的流程编排和任务分配，为业务系统提供了强大的流程管理能力。通过丰富的API接口和完善的配置选项，可以满足各种复杂的业务流程需求。