# syoNai-gateway模块开发文档

## 模块概述

syoNai-gateway是系统的API网关模块，基于Spring Cloud Gateway构建，作为微服务架构的统一入口。该模块负责请求路由、负载均衡、认证授权、限流熔断等核心功能，为整个系统提供安全、可靠的访问控制。

## 技术栈

- **Spring Cloud Gateway**: 响应式API网关框架
- **Spring Cloud LoadBalancer**: 客户端负载均衡
- **Nacos**: 服务发现与配置中心
- **Sentinel**: 流量控制与熔断降级
- **Sa-Token**: 认证授权框架
- **Redis**: 分布式缓存与Session存储
- **Spring Boot Actuator**: 健康检查与监控

## 模块结构

```
syoNai-gateway/
├── src/main/java/com/syonai/gateway/
│   ├── SyonaiGatewayApplication.java  # 网关启动类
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
```

## 核心功能

### 1. 路由管理

网关通过配置文件定义了多个路由规则，将外部请求转发到相应的微服务：

```yaml
spring:
  cloud:
    gateway:
      routes:
        # 系统管理模块路由
        - id: syoNai-system
          uri: lb://syoNai-system
          predicates:
            - Path=/system/**
          filters:
            - StripPrefix=1
            
        # 认证授权模块路由
        - id: syoNai-auth
          uri: lb://syoNai-auth
          predicates:
            - Path=/auth/**
          filters:
            - StripPrefix=1
```

### 2. 服务发现与负载均衡

通过Nacos实现服务发现，并使用Spring Cloud LoadBalancer实现客户端负载均衡：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: dev
        group: DEFAULT_GROUP
```

### 3. 认证授权

集成Sa-Token实现统一的认证授权：

```yaml
# Sa-Token配置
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

### 4. 限流熔断

使用Sentinel实现流量控制和熔断降级：

```yaml
# Sentinel配置
spring.cloud.sentinel:
  transport:
    dashboard: localhost:8858
    port: 8719
  scg:
    fallback:
      mode: response
      response-status: 429
      response-body: '{"code": 429, "msg": "请求过于频繁，请稍后再试"}'
```

### 5. 跨域处理

网关提供统一的跨域处理，支持前端应用跨域访问：

```yaml
spring:
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowedOriginPatterns: "*"
            allowedMethods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowedHeaders: "*"
            allowCredentials: true
            maxAge: 3600
```

## 路由配置详解

### 系统管理模块路由

```yaml
- id: syoNai-system
  uri: lb://syoNai-system
  predicates:
    - Path=/system/**
  filters:
    - StripPrefix=1
```

- **路由ID**: syoNai-system
- **目标URI**: lb://syoNai-system (负载均衡到system服务)
- **匹配条件**: 请求路径以/system/开头
- **过滤器**: StripPrefix=1 (去除路径前缀)

### 认证授权模块路由

```yaml
- id: syoNai-auth
  uri: lb://syoNai-auth
  predicates:
    - Path=/auth/**
  filters:
    - StripPrefix=1
```

- **路由ID**: syoNai-auth
- **目标URI**: lb://syoNai-auth (负载均衡到auth服务)
- **匹配条件**: 请求路径以/auth/开头
- **过滤器**: StripPrefix=1 (去除路径前缀)

### MES模块路由

```yaml
- id: syoNai-mes
  uri: lb://syoNai-mes
  predicates:
    - Path=/mes/**
  filters:
    - StripPrefix=1
```

- **路由ID**: syoNai-mes
- **目标URI**: lb://syoNai-mes (负载均衡到mes服务)
- **匹配条件**: 请求路径以/mes/开头
- **过滤器**: StripPrefix=1 (去除路径前缀)

### 工作流模块路由

```yaml
- id: syoNai-workflow
  uri: lb://syoNai-workflow
  predicates:
    - Path=/workflow/**
  filters:
    - StripPrefix=1
```

- **路由ID**: syoNai-workflow
- **目标URI**: lb://syoNai-workflow (负载均衡到workflow服务)
- **匹配条件**: 请求路径以/workflow/开头
- **过滤器**: StripPrefix=1 (去除路径前缀)

### 分布式任务模块路由

```yaml
- id: syoNai-job
  uri: lb://syoNai-job
  predicates:
    - Path=/job/**
  filters:
    - StripPrefix=1
```

- **路由ID**: syoNai-job
- **目标URI**: lb://syoNai-job (负载均衡到job服务)
- **匹配条件**: 请求路径以/job/开头
- **过滤器**: StripPrefix=1 (去除路径前缀)

### 监控模块路由

```yaml
- id: syoNai-monitor
  uri: lb://syoNai-monitor
  predicates:
    - Path=/monitor/**
  filters:
    - StripPrefix=1
```

- **路由ID**: syoNai-monitor
- **目标URI**: lb://syoNai-monitor (负载均衡到monitor服务)
- **匹配条件**: 请求路径以/monitor/开头
- **过滤器**: StripPrefix=1 (去除路径前缀)

## 安全机制

### 1. 认证流程

1. 客户端请求携带Token
2. 网关验证Token有效性
3. 提取用户信息和权限
4. 将用户信息传递给下游服务

### 2. 授权控制

1. 基于角色的访问控制(RBAC)
2. 接口级别的权限控制
3. 动态权限配置

### 3. 安全防护

1. 请求限流：防止恶意请求
2. 熔断降级：保护系统稳定性
3. 敏感信息过滤：防止数据泄露

## 监控与管理

### 1. 健康检查

```yaml
management:
  endpoints:
    web:
      exposure:
        include: '*'
  endpoint:
    health:
      show-details: always
```

### 2. 日志配置

```yaml
logging:
  level:
    org.springframework.cloud.gateway: DEBUG
    org.springframework.web.reactive: DEBUG
  pattern:
    console: '%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{50} - %msg%n'
```

## 部署配置

### 1. 端口配置

```yaml
server:
  port: 9000
```

### 2. Redis配置

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    database: 0
    password:
    timeout: 10s
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0
```

### 3. Nacos配置

```yaml
spring:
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
        shared-configs:
          - data-id: common-gateway.yml
            group: DEFAULT_GROUP
            refresh: true
```

## 使用示例

### 1. 基本请求转发

```bash
# 请求系统管理模块
curl http://localhost:9000/system/user/list

# 请求认证授权模块
curl http://localhost:9000/auth/login

# 请求MES模块
curl http://localhost:9000/mes/production/list
```

### 2. 带认证的请求

```bash
# 带Token的请求
curl -H "Authorization: Bearer your-token" http://localhost:9000/system/user/list
```

## 最佳实践

1. **路由设计**: 遵循RESTful风格设计路由规则
2. **安全配置**: 合理配置Token过期时间和刷新策略
3. **限流策略**: 根据业务需求设置合理的限流规则
4. **日志记录**: 开启适当的日志级别，便于问题排查
5. **监控告警**: 配置健康检查和监控告警

## 注意事项

1. 确保所有微服务都已注册到Nacos
2. 合理配置Sentinel规则，避免误拦截正常请求
3. 定期检查Redis连接状态，确保认证功能正常
4. 在生产环境中，应使用HTTPS协议保障数据传输安全
5. 定期更新Sa-Token的密钥，提高系统安全性

## 故障排查

### 1. 路由不生效

- 检查路由配置是否正确
- 确认目标服务是否已注册到Nacos
- 查看网关日志，确认路由匹配情况

### 2. 认证失败

- 检查Token是否有效
- 确认Sa-Token配置是否正确
- 查看Redis连接状态

### 3. 服务不可用

- 检查目标服务是否正常运行
- 确认Nacos连接状态
- 查看负载均衡配置

## 性能优化

1. **连接池配置**: 合理配置HTTP客户端连接池
2. **缓存策略**: 对不常变化的数据使用缓存
3. **异步处理**: 使用WebFlux的非阻塞特性
4. **资源限制**: 设置合理的请求超时时间

## 扩展功能

1. **动态路由**: 通过管理界面动态配置路由规则
2. **灰度发布**: 支持按比例将流量转发到新版本服务
3. **请求日志**: 记录详细的请求日志，便于分析
4. **API文档**: 集成Swagger等工具，提供API文档