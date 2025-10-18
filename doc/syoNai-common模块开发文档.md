# syoNai-common模块开发文档

## 模块概述

syoNai-common是系统的核心公共模块，提供了多租户隔离、SQL解析与重写、缓存管理等基础功能。该模块专注于实现企业级应用中的租户隔离机制，确保不同租户间的数据安全隔离，同时提供灵活的租户配置管理能力。

## 技术栈

- **Spring Boot**: 应用框架
- **MyBatis Plus**: ORM框架
- **Redis**: 分布式缓存
- **Sa-Token**: 认证授权框架
- **JSQLParser**: SQL解析与重写
- **Spring Cloud OpenFeign**: 服务间调用
- **Jackson**: JSON序列化

## 模块结构

```
syoNai-common/
├── src/main/java/com/syonai/common/
│   ├── annotation/           # 注解定义
│   │   └── SkipTenant.java   # 跳过租户隔离注解
│   ├── config/               # 配置类
│   │   └── TenantEventConfig.java  # 租户事件配置
│   ├── core/                 # 核心领域模型
│   │   └── domain/
│   │       ├── TenantConfig.java   # 租户配置实体
│   │       └── TenantContext.java  # 租户上下文
│   ├── enums/                # 枚举定义
│   │   └── SkipTenantType.java     # 跳过租户隔离类型枚举
│   ├── event/                # 事件处理
│   │   ├── TenantConfigChangeEvent.java      # 租户配置变更事件
│   │   ├── TenantConfigChangeEventPublisher.java  # 事件发布器
│   │   └── TenantConfigChangeEventListener.java # 事件监听器
│   ├── feign/                # Feign客户端
│   │   └── TenantConfigService.java  # 租户配置服务客户端
│   ├── interceptor/          # 拦截器
│   │   ├── EnhancedMybatisTenantInterceptor.java  # 增强版MyBatis租户拦截器
│   │   ├── MybatisTenantInterceptor.java         # MyBatis租户拦截器
│   │   └── TenantInterceptor.java                # 租户拦截器
│   └── utils/                # 工具类
│       ├── SqlParserUtils.java   # SQL解析工具
│       ├── SqlRewriteUtils.java  # SQL重写工具
│       └── tenant/
│           ├── TenantContextHolder.java  # 租户上下文持有者
│           ├── TenantRedisCacheUtils.java # Redis租户缓存工具
│           └── TenantUtils.java          # 租户工具类
└── src/main/resources/
    └── mapper/               # MyBatis映射文件
```

## 核心功能

### 1. 多租户隔离机制

#### 1.1 租户上下文管理

租户上下文通过`TenantContextHolder`类实现，使用ThreadLocal存储当前线程的租户信息：

```java
// 设置租户上下文
TenantContext context = new TenantContext(tenantId);
TenantContextHolder.setContext(context);

// 获取当前租户ID
Long tenantId = TenantContextHolder.getTenantId();

// 清除租户上下文
TenantContextHolder.clear();
```

#### 1.2 租户隔离注解

通过`@SkipTenant`注解可以灵活控制哪些方法或表需要跳过租户隔离：

```java
// 跳过整个Service方法的租户隔离
@SkipTenant(value = SkipTenantType.SERVICE, description = "系统级操作，跳过租户隔离")
public void systemOperation() {
    // 方法实现
}

// 跳过特定表的租户隔离
@SkipTenant(value = SkipTenantType.TABLE, tableName = "sys_config", description = "系统配置表，全局共享")
public List<SysConfig> getConfigs() {
    // 方法实现
}
```

#### 1.3 MyBatis租户拦截器

系统提供了两种MyBatis拦截器实现：

1. **基础版MyBatis租户拦截器** (`MybatisTenantInterceptor`)
   - 拦截Executor的query和update方法
   - 自动在SQL中添加租户条件
   - 支持表级别的租户隔离控制

2. **增强版MyBatis租户拦截器** (`EnhancedMybatisTenantInterceptor`)
   - 支持复杂SQL结构（子查询、JOIN、CTE、集合操作）
   - 提供表缓存机制，提高性能
   - 支持动态添加/移除需要租户隔离的表

### 2. SQL解析与重写

#### 2.1 SQL解析工具

`SqlParserUtils`类使用JSQLParser库解析SQL，提取所有涉及的表名：

```java
// 从SQL中提取表名
Set<String> tableNames = SqlParserUtils.extractTableNames("SELECT * FROM user u JOIN role r ON u.role_id = r.id");
// 返回: ["user", "role"]
```

#### 2.2 SQL重写工具

`SqlRewriteUtils`类能够自动在SQL中添加租户条件，支持SELECT、INSERT、UPDATE、DELETE等操作：

```java
// 原始SQL
String originalSql = "SELECT * FROM user WHERE status = 1";

// 添加租户条件后的SQL
String rewrittenSql = SqlRewriteUtils.addTenantCondition(originalSql, 1001L);
// 结果: "SELECT * FROM user WHERE status = 1 AND user.tenant_id = 1001"
```

### 3. 租户配置管理

#### 3.1 租户配置实体

`TenantConfig`实体定义了租户隔离的配置信息：

```java
public class TenantConfig extends BaseEntity {
    private String configType;  // 配置类型：TABLE/MAPPER/SERVICE
    private String configValue; // 配置值：表名/方法全限定名
    private Integer status;     // 状态：0-禁用，1-启用
    private String remark;      // 备注
}
```

#### 3.2 租户配置缓存

`TenantRedisCacheUtils`类提供了基于Redis的租户配置缓存管理：

```java
// 添加跳过租户隔离的配置
tenantRedisCacheUtils.addSkipTenantConfig("TABLE", "sys_config");

// 判断是否跳过租户隔离
boolean skip = tenantRedisCacheUtils.isSkipTenantConfig("TABLE", "sys_config");

// 添加需要租户隔离的表
tenantRedisCacheUtils.addTenantTable("user_order");
```

### 4. 事件驱动机制

#### 4.1 事件发布

`TenantConfigChangeEventPublisher`负责发布租户配置变更事件：

```java
// 发布新增配置事件
tenantConfigChangeEventPublisher.publishCreateEvent(configId, "TABLE", "user_profile");

// 发布更新配置事件
tenantConfigChangeEventPublisher.publishUpdateEvent(configId, "TABLE", "user_profile");

// 发布删除配置事件
tenantConfigChangeEventPublisher.publishDeleteEvent(configId, "TABLE", "user_profile");
```

#### 4.2 事件监听

`TenantConfigChangeEventListener`监听配置变更事件，自动更新缓存：

```java
@EventListener
@Async
public void handleTenantConfigChange(TenantConfigChangeEvent event) {
    // 根据事件类型更新缓存
    switch (event.getEventType()) {
        case EVENT_TYPE_CREATE:
        case EVENT_TYPE_UPDATE:
            // 更新缓存
            break;
        case EVENT_TYPE_DELETE:
        case EVENT_TYPE_BATCH_DELETE:
            // 清除缓存
            break;
    }
}
```

## 数据模型

### 租户配置表(at_tenant_config)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | bigint | 主键ID |
| config_type | varchar(20) | 配置类型(TABLE/MAPPER/SERVICE) |
| config_value | varchar(500) | 配置值(表名/方法全限定名) |
| status | int | 状态(0-禁用，1-启用) |
| remark | varchar(500) | 备注 |
| create_by | varchar(64) | 创建者 |
| create_time | datetime | 创建时间 |
| update_by | varchar(64) | 更新者 |
| update_time | datetime | 更新时间 |

## 安全机制

1. **租户隔离**: 通过SQL重写确保数据查询和修改自动添加租户条件
2. **上下文隔离**: 使用ThreadLocal确保不同线程间的租户上下文隔离
3. **缓存安全**: Redis缓存设置过期时间，防止缓存数据长期驻留
4. **异常处理**: SQL解析失败时执行原始SQL，避免系统崩溃

## 多租户支持

### 租户隔离策略

1. **表级别隔离**: 整个表跳过租户隔离，适用于系统表、公共表
2. **Mapper方法级别隔离**: 特定Mapper方法跳过租户隔离，适用于特殊查询
3. **Service方法级别隔离**: 特定Service方法跳过租户隔离，适用于特殊业务逻辑

### 租户隔离流程

1. 请求进入系统，通过拦截器或过滤器设置租户上下文
2. Service方法执行前，检查`@SkipTenant`注解和配置
3. MyBatis执行SQL前，通过拦截器检查是否需要添加租户条件
4. 如需添加租户条件，使用SQL重写工具修改SQL
5. 执行修改后的SQL，实现数据隔离

## API文档

### 租户配置服务Feign客户端

```java
@FeignClient(contextId = "tenantConfigService", value = "syoNai-auth")
public interface TenantConfigService {
    
    // 查询租户配置列表
    @GetMapping("/tenant/config/list")
    R<List<TenantConfig>> list(TenantConfig tenantConfig);
    
    // 获取租户配置详细信息
    @GetMapping("/tenant/config/{id}")
    R<TenantConfig> getInfo(@PathVariable("id") Long id);
    
    // 新增租户配置
    @PostMapping("/tenant/config")
    R<Boolean> add(@RequestBody TenantConfig tenantConfig);
    
    // 修改租户配置
    @PutMapping("/tenant/config")
    R<Boolean> edit(@RequestBody TenantConfig tenantConfig);
    
    // 删除租户配置
    @DeleteMapping("/tenant/config/{ids}")
    R<Boolean> remove(@PathVariable Long[] ids);
}
```

## 配置说明

### Redis配置

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    password: 
    database: 0
    timeout: 5000ms
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0
```

### MyBatis配置

```yaml
mybatis-plus:
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

## 使用示例

### 1. 基本租户隔离使用

```java
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    public List<User> getUserList() {
        // 自动添加租户条件: SELECT * FROM user WHERE user.tenant_id = ?
        return userMapper.selectList(null);
    }
    
    @SkipTenant(value = SkipTenantType.SERVICE, description = "获取所有用户，不限制租户")
    public List<User> getAllUsers() {
        // 不添加租户条件: SELECT * FROM user
        return userMapper.selectList(null);
    }
}
```

### 2. 动态租户隔离控制

```java
@RestController
public class TenantController {
    
    @Autowired
    private TenantUtils tenantUtils;
    
    @PostMapping("/tenant/table/add")
    public R<Boolean> addTenantTable(@RequestParam String tableName) {
        // 动态添加需要租户隔离的表
        tenantUtils.addTenantTable(tableName);
        return R.ok(true);
    }
    
    @PostMapping("/tenant/config/add")
    public R<Boolean> addSkipTenantConfig(@RequestParam String configType, 
                                         @RequestParam String configValue) {
        // 动态添加跳过租户隔离的配置
        tenantUtils.addSkipTenantConfig(configType, configValue);
        return R.ok(true);
    }
}
```

### 3. 手动设置租户上下文

```java
public class TenantContextFilter implements Filter {
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, 
                        FilterChain chain) throws IOException, ServletException {
        try {
            // 从请求中获取租户ID
            Long tenantId = getTenantIdFromRequest((HttpServletRequest) request);
            
            // 设置租户上下文
            if (tenantId != null) {
                TenantContextHolder.setContext(new TenantContext(tenantId));
            }
            
            chain.doFilter(request, response);
        } finally {
            // 清除租户上下文
            TenantContextHolder.clear();
        }
    }
}
```

## 最佳实践

1. **合理使用@SkipTenant注解**: 仅在确实需要跨租户访问的方法上使用，避免滥用导致数据泄露
2. **缓存策略**: 合理设置Redis缓存过期时间，平衡性能与数据一致性
3. **异常处理**: SQL解析失败时执行原始SQL，确保系统稳定性
4. **日志记录**: 开启SQL日志，便于调试租户隔离逻辑
5. **性能优化**: 对于频繁访问的表，考虑使用表缓存机制提高性能

## 注意事项

1. 确保所有需要租户隔离的表都包含`tenant_id`字段
2. 在编写原生SQL时，手动添加租户条件或使用`@SkipTenant`注解
3. 定期清理Redis缓存，避免缓存膨胀
4. 在微服务环境中，确保所有服务都正确配置了租户上下文传递
5. 使用事务时，注意事务内的租户上下文一致性