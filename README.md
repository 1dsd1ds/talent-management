# 跨组织人才管理系统

基于 Spring Boot 3 的跨组织人才管理系统，支持员工档案管理、工作评价、申诉处理、跨组织访问等功能。

## 功能特性

### 1. 员工档案管理
- 员工档案的增删改查
- 员工状态管理（在职、离职、试用期）
- 个人信息安全保护（使用哈希处理身份证和手机号）

### 2. 工作评价系统
- 工作评价的创建、更新和删除
- 支持多种评价类型和评分系统
- 评价统计分析功能
- AI智能润色评价内容

### 3. 申诉处理机制
- 员工对工作评价的申诉功能
- 申诉状态管理（待处理、已解决、已拒绝）
- 申诉处理流程
- 申诉统计分析

### 4. 跨组织访问
- 跨公司员工档案访问申请
- 访问令牌生成与验证
- 访问权限控制
- 访问记录追踪

### 5. 权限管理
- 角色权限控制（管理员、HR、部门经理、员工）
- 细粒度权限管理
- JWT安全认证

### 6. 系统功能
- 操作日志记录
- AI辅助功能
- 文件上传管理
- 用户管理

## 技术栈

- **后端**: Spring Boot 3.3.5, Java 21
- **数据库**: MySQL 8
- **安全**: Spring Security, JWT
- **数据访问**: Spring Data JPA
- **API文档**: OpenAPI 3 / Swagger
- **AI集成**: 阿里云通义千问
- **构建工具**: Maven

## 系统架构

```
src/main/java/cn/edu/zjut/
├── bean/                 # 实体Bean
│   ├── AccessStatus.java
│   ├── AppealStatus.java
│   ├── EmployeeProfile.java
│   ├── EmploymentStatus.java
│   ├── OperationLog.java
│   └── WorkEvaluation.java
├── config/              # 配置类
│   ├── DataInitializer.java
│   ├── OpenApiConfig.java
│   ├── QwenConfig.java
│   ├── RestTemplateConfig.java
│   └── WebConfig.java
├── constants/           # 常量定义
│   └── PermissionConstants.java
├── controller/          # 控制器层
│   ├── AiController.java
│   ├── AppealController.java
│   ├── AuthController.java
│   ├── CrossOrganizationAccessController.java
│   ├── DashboardController.java
│   ├── EmployeeProfileController.java
│   ├── OperationLogController.java
│   ├── UserController.java
│   └── WorkEvaluationController.java
├── converter/           # 转换器
│   └── AccessStatusConverter.java
├── entity/              # JPA实体
│   ├── ActivityLog.java
│   ├── Appeal.java
│   ├── CrossOrganizationAccess.java
│   ├── PerformanceScore.java
│   ├── Permission.java
│   ├── RolePermission.java
│   └── User.java
├── enums/               # 枚举类
│   └── UserRole.java
├── repository/          # 数据访问层
│   ├── AppealRepository.java
│   ├── CrossOrganizationAccessRepository.java
│   ├── EmployeeProfileRepository.java
│   ├── OperationLogRepository.java
│   ├── UserRepository.java
│   └── WorkEvaluationRepository.java
├── security/            # 安全组件
│   ├── annotation/      # 安全注解
│   ├── aspect/          # 安全切面
│   └── config/          # 安全配置
├── service/             # 业务逻辑层
│   ├── dto/             # 数据传输对象
│   │   ├── request/     # 请求DTO
│   │   └── response/    # 响应DTO
│   ├── AiService.java
│   ├── AppealService.java
│   ├── AuthService.java
│   ├── CrossOrganizationAccessService.java
│   ├── DashboardService.java
│   ├── EmployeeProfileService.java
│   ├── OperationLogService.java
│   ├── PermissionService.java
│   ├── RoleService.java
│   └── WorkEvaluationService.java
└── util/                # 工具类
    ├── AppealEvidenceConverter.java
    ├── DeterministicHashUtil.java
    └── JwtUtil.java
```

## 配置说明

### 数据库配置
在 `application.yml` 中配置数据库连接：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/company?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8&useUnicode=true
    username: root
    password: 'x1474558986'
```

### AI配置
如需使用AI功能，配置阿里云通义千问：

```yaml
ai:
  qwen:
    enabled: true
    api-key: your-api-key
    model: qwen-plus
    api-url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
```

### 文件上传配置
```yaml
app:
  file:
    upload:
      base-path: D:/实验/talent-management-frontend/data/cross-org-talent/uploads
      max-size: 10MB
```

## 启动说明

1. 确保已安装 Java 21 和 MySQL
2. 创建数据库并配置连接信息
3. 运行主应用类 `TalentManagementApplication.java`

系统默认运行在 `http://localhost:8080`

## API文档

系统集成了 Swagger UI，可在以下地址访问API文档：
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API文档: `http://localhost:8080/v3/api-docs`

## 安全特性

- JWT Token认证
- 角色权限控制
- 个人信息安全哈希处理
- 操作日志记录
- 跨组织访问控制

## 部署说明

1. 编译项目：`mvn clean package`
2. 运行jar包：`java -jar talent-management-1.0.0.jar`

## 许可证

MIT License
