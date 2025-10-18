# syoNai-job模块开发文档

## 模块概述

syoNai-job是系统的任务调度与工作流服务模块，基于SnailJob分布式任务调度框架和Quartz定时任务框架构建，提供强大的任务调度、分布式执行、工作流管理等功能。该模块负责处理系统中的定时任务、分布式任务和工作流引擎，支持复杂的业务流程编排和自动化执行。

## 技术栈

- **分布式任务调度**: SnailJob (蜗牛任务)
- **定时任务框架**: Quartz
- **工作流引擎**: 自研轻量级工作流引擎
- **Spring Cloud**: 微服务架构
- **Nacos**: 服务发现与配置中心
- **MyBatis Plus**: ORM框架
- **Redis**: 分布式缓存
- **MySQL**: 数据持久化
- **Spring Boot**: 应用框架

## 模块结构

```
syoNai-job/
├── src/main/java/com/syonai/job/
│   ├── SyoNaiJobApplication.java      # 任务调度服务启动类
│   ├── api/                           # API接口定义
│   ├── controller/                    # 控制器层
│   ├── domain/                        # 领域模型
│   │   ├── entity/                    # 实体类
│   │   │   ├── SysJob.java           # 定时任务实体
│   │   │   └── SysJobLog.java        # 任务日志实体
│   │   ├── dto/                       # 数据传输对象
│   │   ├── param/                     # 请求参数对象
│   │   ├── result/                    # 返回结果对象
│   │   └── vo/                        # 视图对象
│   ├── mapper/                        # 数据映射层
│   └── service/                       # 服务层
│       └── impl/                      # 服务实现层
└── src/main/resources/
    ├── application.yml                # 应用配置文件
    └── sql/                           # SQL脚本目录
        ├── job_tables.sql            # 任务调度表结构
        └── job_workflow_tables.sql   # 工作流表结构
```

## 核心功能

### 1. 定时任务调度

基于Quartz框架实现的定时任务调度功能，支持Cron表达式表达复杂的调度规则：

```java
@Data
@EqualsAndHashCode(callSuper = true)
public class SysJob extends BaseEntity implements Serializable {
    private Long jobId;              // 任务ID
    private String jobName;          // 任务名称
    private String jobGroup;         // 任务组名
    private String invokeTarget;     // 调用目标字符串
    private String cronExpression;   // cron执行表达式
    private String misfirePolicy;    // cron计划策略
    private String concurrent;       // 是否并发执行（0允许 1禁止）
    private String status;           // 任务状态（0正常 1暂停）
}
```

#### 任务调度配置

```yaml
job:
  # 调度器类型（quartz/snailljob）
  scheduler-type: quartz
  # 是否自动启动调度器
  auto-start: true
  # 线程池配置
  pool:
    core-size: 10
    max-size: 20
    queue-capacity: 200
    keep-alive-seconds: 60
  # 任务执行配置
  execution:
    # 是否记录任务执行日志
    log-enabled: true
    # 任务执行超时时间（秒）
    timeout: 300
    # 是否允许并发执行
    concurrent: false
```

### 2. 分布式任务调度

基于SnailJob分布式任务调度框架，支持大规模分布式任务的执行和管理：

```yaml
snail-job:
  # 任务调度服务器信息
  server:
    host: 127.0.0.1
    port: 17888
  # 命名空间
  namespace: 764d604ec6fc45f68cd92514c40e9e1a
  # 接入组名
  group: test_sj_group
  # 接入组 token
  token: SJ_C5ffkUocRNtcES5bHbgvwrT0V4K9k3zE
  # 客户端绑定IP
  host: 192.168.0.133
  # 客户端通讯端口
  port: 1789
```

### 3. 工作流引擎

自研轻量级工作流引擎，支持业务流程的建模、执行和监控：

#### 工作流定义

```sql
CREATE TABLE workflow_definition (
    id BIGINT AUTO_INCREMENT COMMENT '流程定义ID',
    process_key VARCHAR(64) NOT NULL COMMENT '流程定义Key',
    process_name VARCHAR(255) NOT NULL COMMENT '流程名称',
    version INT NOT NULL DEFAULT 1 COMMENT '版本',
    category VARCHAR(64) DEFAULT NULL COMMENT '流程分类',
    form_key VARCHAR(255) DEFAULT NULL COMMENT '表单Key',
    description TEXT COMMENT '描述',
    is_latest TINYINT DEFAULT 1 COMMENT '是否最新版本',
    is_suspended TINYINT DEFAULT 0 COMMENT '是否挂起',
    tenant_id VARCHAR(64) DEFAULT '' COMMENT '租户ID',
    -- 其他审计字段
    PRIMARY KEY (id),
    UNIQUE KEY uk_process_key_version (process_key, version)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流定义表';
```

#### 工作流实例

```sql
CREATE TABLE workflow_instance (
    id BIGINT AUTO_INCREMENT COMMENT '流程实例ID',
    definition_id BIGINT NOT NULL COMMENT '流程定义ID',
    process_key VARCHAR(64) NOT NULL COMMENT '流程定义Key',
    process_name VARCHAR(255) NOT NULL COMMENT '流程名称',
    version INT NOT NULL COMMENT '版本',
    business_key VARCHAR(64) DEFAULT NULL COMMENT '业务Key',
    status VARCHAR(20) NOT NULL COMMENT '状态',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    duration BIGINT DEFAULT NULL COMMENT '持续时间(毫秒)',
    start_user_id VARCHAR(64) DEFAULT NULL COMMENT '发起人ID',
    start_user_name VARCHAR(100) DEFAULT NULL COMMENT '发起人名称',
    tenant_id VARCHAR(64) DEFAULT '' COMMENT '租户ID',
    -- 其他审计字段
    PRIMARY KEY (id),
    KEY idx_definition_id (definition_id),
    KEY idx_business_key (business_key),
    KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流实例表';
```

#### 工作流任务

```sql
CREATE TABLE workflow_task (
    id BIGINT AUTO_INCREMENT COMMENT '任务ID',
    instance_id BIGINT NOT NULL COMMENT '流程实例ID',
    definition_id BIGINT NOT NULL COMMENT '流程定义ID',
    task_key VARCHAR(64) NOT NULL COMMENT '任务Key',
    task_name VARCHAR(255) NOT NULL COMMENT '任务名称',
    task_type VARCHAR(64) NOT NULL COMMENT '任务类型',
    assignee VARCHAR(64) DEFAULT NULL COMMENT '处理人',
    candidate_users TEXT COMMENT '候选用户',
    candidate_groups TEXT COMMENT '候选组',
    priority INT DEFAULT 50 COMMENT '优先级',
    due_date DATETIME DEFAULT NULL COMMENT '截止时间',
    status VARCHAR(20) NOT NULL COMMENT '状态',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    claim_time DATETIME DEFAULT NULL COMMENT '认领时间',
    start_time DATETIME DEFAULT NULL COMMENT '开始时间',
    end_time DATETIME DEFAULT NULL COMMENT '结束时间',
    duration BIGINT DEFAULT NULL COMMENT '持续时间(毫秒)',
    tenant_id VARCHAR(64) DEFAULT '' COMMENT '租户ID',
    -- 其他审计字段
    PRIMARY KEY (id),
    KEY idx_instance_id (instance_id),
    KEY idx_definition_id (definition_id),
    KEY idx_assignee (assignee),
    KEY idx_status (status)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COMMENT='工作流任务表';
```

## 数据模型

### 1. 定时任务表 (sys_job)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| job_id | BIGINT | 任务ID（主键） |
| job_name | VARCHAR(64) | 任务名称 |
| job_group | VARCHAR(64) | 任务组名 |
| cron_expression | VARCHAR(255) | cron执行表达式 |
| invoke_target | VARCHAR(500) | 调用目标字符串 |
| args | VARCHAR(500) | 位置参数 |
| job_order | TINYINT | 执行顺序 |
| status | CHAR(1) | 状态（0正常 1暂停） |
| create_by | VARCHAR(64) | 创建者 |
| create_time | DATETIME | 创建时间 |
| update_by | VARCHAR(64) | 更新者 |
| update_time | DATETIME | 更新时间 |
| remark | VARCHAR(500) | 备注信息 |

### 2. 任务调度日志表 (sys_job_log)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| job_log_id | BIGINT | 任务日志ID（主键） |
| job_id | BIGINT | 任务ID |
| job_name | VARCHAR(64) | 任务名称 |
| job_group | VARCHAR(64) | 任务组名 |
| invoke_target | VARCHAR(500) | 调用目标字符串 |
| job_message | VARCHAR(500) | 日志信息 |
| status | CHAR(1) | 执行状态（0正常 1失败） |
| exception_info | VARCHAR(2000) | 异常信息 |
| create_time | DATETIME | 创建时间 |

## 安全机制

### 1. 任务执行安全

- **权限控制**: 只有授权用户可以创建、修改和删除任务
- **参数校验**: 严格校验任务参数，防止恶意代码注入
- **资源隔离**: 不同任务在独立线程池中执行，避免相互影响
- **超时控制**: 设置任务执行超时时间，防止长时间阻塞

### 2. 分布式任务安全

- **Token认证**: 使用Token进行客户端认证
- **命名空间隔离**: 通过命名空间实现多租户任务隔离
- **网络加密**: 支持SSL/TLS加密通信
- **访问控制**: 基于角色的访问控制(RBAC)

### 3. 工作流安全

- **流程权限**: 控制流程定义的创建和修改权限
- **任务权限**: 控制任务的处理权限
- **数据隔离**: 通过租户ID实现工作流数据隔离
- **审计日志**: 记录所有工作流操作日志

## 多租户支持

### 1. 任务调度多租户

- **租户隔离**: 不同租户的任务在逻辑上完全隔离
- **资源配额**: 每个租户可配置任务数量和执行频率限制
- **独立调度**: 每个租户的任务独立调度，互不影响
- **日志隔离**: 任务执行日志按租户隔离存储

### 2. 工作流多租户

- **流程定义隔离**: 每个租户拥有独立的流程定义
- **流程实例隔离**: 不同租户的流程实例完全隔离
- **任务分配隔离**: 任务只能分配给同一租户的用户
- **数据隔离**: 所有工作流相关数据按租户隔离

## 监控与管理

### 1. 任务监控

- **执行状态监控**: 实时监控任务执行状态
- **性能指标监控**: 监控任务执行时间、成功率等指标
- **资源使用监控**: 监控CPU、内存等资源使用情况
- **异常告警**: 任务执行异常时自动告警

### 2. 分布式任务监控

- **集群状态监控**: 监控分布式任务集群状态
- **节点健康检查**: 定期检查节点健康状态
- **负载均衡监控**: 监控任务在各节点的分布情况
- **故障转移**: 自动检测节点故障并转移任务

### 3. 工作流监控

- **流程实例监控**: 监控流程实例的执行状态
- **任务处理监控**: 监控任务的处理进度和状态
- **性能分析**: 分析工作流执行性能瓶颈
- **SLA监控**: 监控工作流服务水平协议达成情况

## API文档

### 1. 定时任务API

#### 创建任务

```http
POST /api/job/create
Content-Type: application/json

{
  "jobName": "数据同步任务",
  "jobGroup": "DATA_SYNC",
  "cronExpression": "0 0 2 * * ?",
  "invokeTarget": "dataSyncTask.syncAllData()",
  "concurrent": "0",
  "remark": "每日凌晨2点执行数据同步"
}
```

#### 更新任务

```http
PUT /api/job/update
Content-Type: application/json

{
  "jobId": 1,
  "jobName": "数据同步任务(更新)",
  "cronExpression": "0 0 3 * * ?",
  "invokeTarget": "dataSyncTask.syncAllData()",
  "concurrent": "0"
}
```

#### 启动/暂停任务

```http
POST /api/job/start/{jobId}
POST /api/job/stop/{jobId}
```

#### 立即执行任务

```http
POST /api/job/trigger/{jobId}
```

#### 查询任务列表

```http
GET /api/job/list?pageNum=1&pageSize=10&jobName=&status=
```

#### 查询任务日志

```http
GET /api/job/log/list?jobId=1&pageNum=1&pageSize=10
```

### 2. 分布式任务API

#### 提交分布式任务

```http
POST /api/distributed/job/submit
Content-Type: application/json

{
  "taskName": "批量数据处理",
  "taskType": "MAP_REDUCE",
  "params": {
    "inputPath": "/data/input",
    "outputPath": "/data/output"
  },
  "shardingCount": 10
}
```

#### 查询任务状态

```http
GET /api/distributed/job/status/{taskId}
```

#### 停止分布式任务

```http
POST /api/distributed/job/stop/{taskId}
```

### 3. 工作流API

#### 部署流程定义

```http
POST /api/workflow/definition/deploy
Content-Type: multipart/form-data

file: workflow.bpmn
```

#### 启动流程实例

```http
POST /api/workflow/instance/start
Content-Type: application/json

{
  "processKey": "leave_approval",
  "businessKey": "LEAVE_20240101_001",
  "variables": {
    "days": 3,
    "reason": "家中有事"
  },
  "startUserId": "user001"
}
```

#### 查询待办任务

```http
GET /api/workflow/task/todo?assignee=user001&pageNum=1&pageSize=10
```

#### 完成任务

```http
POST /api/workflow/task/complete
Content-Type: application/json

{
  "taskId": "task_001",
  "variables": {
    "approved": true,
    "comment": "同意请假"
  }
}
```

## 配置说明

### 1. 应用配置

```yaml
server:
  port: 9002

spring:
  application:
    name: syoNai-job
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
    url: jdbc:mysql://localhost:3306/syonai_job?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8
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

### 2. MyBatis Plus配置

```yaml
mybatis-plus:
  mapper-locations: classpath*:mapper/**/*.xml
  type-aliases-package: com.syonai.job.domain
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

### 3. 日志配置

```yaml
logging:
  level:
    com.syonai.job: debug
    org.quartz: debug
  pattern:
    console: '%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n'
```

## 部署说明

### 1. 环境要求

- **JDK**: 1.8+
- **MySQL**: 5.7+
- **Redis**: 3.0+
- **Nacos**: 2.0+
- **SnailJob Server**: 1.8.0+

### 2. 数据库初始化

执行以下SQL脚本初始化数据库：

```sql
-- 创建数据库
CREATE DATABASE syonai_job DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE syonai_job;

-- 执行表结构脚本
SOURCE job_tables.sql;
SOURCE job_workflow_tables.sql;
```

### 3. 应用启动

```bash
# 打包应用
mvn clean package -Dmaven.test.skip=true

# 启动应用
java -jar syoNai-job.jar
```

### 4. 健康检查

应用启动后，可以通过以下接口检查健康状态：

```http
GET http://localhost:9002/actuator/health
```

## 最佳实践

### 1. 任务设计原则

- **单一职责**: 每个任务只负责一个明确的功能
- **幂等性**: 任务执行多次与执行一次结果相同
- **异常处理**: 妥善处理任务执行过程中的异常
- **资源控制**: 合理控制任务使用的资源

### 2. 分布式任务设计

- **数据分片**: 合理设计数据分片策略
- **容错机制**: 设计完善的容错和重试机制
- **负载均衡**: 确保任务在节点间均匀分布
- **状态管理**: 正确管理任务状态转换

### 3. 工作流设计

- **流程建模**: 使用标准化的流程建模方法
- **任务分配**: 合理设计任务分配策略
- **超时处理**: 设置合理的任务超时时间
- **版本管理**: 妥善管理流程定义版本

## 故障排查

### 1. 任务不执行

- 检查任务状态是否为正常
- 检查Cron表达式是否正确
- 检查调度器是否启动
- 检查任务目标方法是否存在

### 2. 分布式任务失败

- 检查SnailJob Server连接状态
- 检查客户端Token配置
- 检查网络连通性
- 查看任务执行日志

### 3. 工作流卡住

- 检查流程定义是否正确
- 检查当前任务是否有处理人
- 检查任务是否超时
- 查看流程实例状态

## 性能优化

### 1. 任务调度优化

- 合理设置线程池大小
- 优化Cron表达式
- 避免任务长时间执行
- 使用任务分片处理大数据量

### 2. 分布式任务优化

- 增加节点数量提高并发能力
- 优化数据分片策略
- 使用并行处理提高效率
- 合理设置重试策略

### 3. 工作流优化

- 简化流程设计
- 减少不必要的审批节点
- 使用并行任务提高效率
- 定期清理历史数据

## 扩展开发

### 1. 自定义任务类型

```java
@Component
public class CustomJobHandler implements JobHandler {
    
    @Override
    public ReturnT<String> execute(String param) throws JobHandlerException {
        // 自定义任务逻辑
        return ReturnT.SUCCESS;
    }
}
```

### 2. 自定义工作流节点

```java
@Component
public class CustomTaskNode implements TaskNode {
    
    @Override
    public void execute(Execution execution) {
        // 自定义节点逻辑
        execution.setVariable("result", "success");
    }
}
```

### 3. 自定义任务监听器

```java
@Component
public class CustomJobListener implements JobListener {
    
    @Override
    public String getName() {
        return "customJobListener";
    }
    
    @Override
    public void jobToBeExecuted(JobExecutionContext context) {
        // 任务执行前处理
    }
    
    @Override
    public void jobExecutionVetoed(JobExecutionContext context) {
        // 任务被否决处理
    }
    
    @Override
    public void jobWasExecuted(JobExecutionContext context, JobExecutionException jobException) {
        // 任务执行后处理
    }
}
```

## 总结

syoNai-job模块是系统的任务调度与工作流核心组件，通过集成Quartz和SnailJob框架，提供了强大的定时任务和分布式任务调度能力，同时通过自研工作流引擎，支持复杂的业务流程编排。该模块采用多租户架构设计，确保不同租户间的任务和工作流数据安全隔离，为系统提供了可靠的任务调度和流程管理能力。