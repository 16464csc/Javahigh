# NowSpringBoot1 — 项目指南

## 项目概述

Spring Boot 3.3.5 + MyBatis 的学生信息管理系统，核心实践**自定义注解 + Spring 拦截器 + JDK动态代理**实现权限验证、操作日志记录和参数验证。

## 技术栈

- Java 17, Spring Boot 3.3.5, MyBatis 3.0.3, MySQL, FastJSON
- JSP (旧版控制器 `MyController`), 静态 HTML (新版前端, 在 `static/` 下)

## 架构与分层

```
controller/     # REST API 控制器 (MyRestController, MajorController, LogController)
service/        # 业务逻辑 (IStudentService / StudentService)
mapper/         # MyBatis Mapper 接口 (StudentMapper, MajorMapper, LoginSessionMapper, OperationLogMapper)
entities/       # 实体/DTO (Student, Major, LoginSession, OperationLog, LoginRequest, LoginResponse, ApiResult)
annotation/     # 自定义运行时注解
  ├── @StringLength       — 字符串长度校验（字段级）
  ├── @NumberRange        — 数值范围校验（字段级）
  ├── @RequirePermission  — 权限控制（方法/类级）
  └── @LogOperation       — 操作日志（方法级）
interceptor/    # Spring HandlerInterceptor 实现
  ├── ValidationInterceptor        — 读取 @RequestBody 并校验实体字段注解
  ├── RequirePermissionInterceptor — 检查 @RequirePermission 权限
  ├── LogOperationInterceptor      — 记录 @LogOperation 操作日志
  └── WebConfig                    — 注册拦截器 + 创建 Service 动态代理 Bean
proxy/          # JDK 动态代理（Service 层增强）
  ├── ServiceProxyFactory          — 代理工厂，组合三种增强
  ├── ValidationInvocationHandler  — 字段注解校验工具
  ├── PermissionInvocationHandler  — 权限检查工具
  └── LoggingInvocationHandler     — 日志写入工具
filter/         # Servlet Filter
  ├── SecurityFilter         — 解析 X-Token，设置 SecurityContext
  └── RequestCachingFilter   — 缓存请求体（支持多次读取 InputStream）
util/
  └── SecurityContext        — ThreadLocal 存储当前登录用户
```

## 核心流程

### 请求处理链路（以 "新增学生" 为例）

```
POST /rest/my/addStudent (Header: X-Token)
  │
  ├─ RequestCachingFilter (缓存请求体)
  ├─ SecurityFilter (解析token → SecurityContext.setCurrentUser)
  │
  ├─ ValidationInterceptor (读取 @RequestBody Student，校验 @StringLength / @NumberRange)
  ├─ RequirePermissionInterceptor (读取 @RequirePermission("admin")，检查角色)
  ├─ LogOperationInterceptor (读取 @LogOperation("新增学生")，记录开始)
  │
  └─ MyRestController.addStudent()
       └─ studentService.addStudent() ← JDK动态代理
            ├─ PermissionInvocationHandler.checkPermission()
            ├─ StudentService.addStudent()
            └─ LoggingInvocationHandler.log()
```

### 登录认证机制

- 登录：`POST /rest/my/login` → 校验学号+姓名 → 生成 UUID token → 存入 `login_session` 表
- 认证：前端每次请求携带 `X-Token` Header → `SecurityFilter` 解析 → `SecurityContext` 存 `Student` 对象
- 权限：角色字段 `Student.role` = `"admin"` 或 `"user"`，admin 可执行增删改

## 自定义注解使用规范

| 注解 | 目标 | 说明 |
|------|------|------|
| `@StringLength(min,max,message)` | Field | 验证字符串长度 |
| `@NumberRange(min,max,message)` | Field | 验证数值范围 |
| `@RequirePermission("admin")` | Method/Class | 要求 admin 角色 |
| `@LogOperation("操作描述")` | Method | 记录操作日志 |

- 实体类字段约束注解：拦截器层通过 `ValidationInterceptor` 自动校验（`@RequestBody` 入参）
- 权限注解：拦截器层 + 代理层双重校验
- 日志注解：拦截器层（afterCompletion 记录）+ 代理层（finally 记录）双重保障

## 数据库操作日志

`OperationLog` 记录字段：`operator` / `operation` / `method_name` / `params` / `result` / `create_time`
查询接口：`GET /rest/logs`（需 admin 权限）

## API 概览

### 学生管理 (`/rest/my`)
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| POST | /login | 无 | 登录 |
| GET | /getStudents?name= | 无 | 查询学生列表（旧版） |
| GET | /students?code=&name= | 需登录 | 条件查询 |
| GET | /students/{stuCode} | 需登录 | 查看详情 |
| POST | /addStudent | admin | 新增学生 |
| PUT | /students/{stuCode} | admin | 修改学生 |
| DELETE | /students/{stuCode} | admin | 删除学生 |

### 专业管理 (`/rest/majors`)
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | / | 无 | 查询所有专业 |
| GET | /{id} | 无 | 查询专业详情 |
| POST | / | admin | 新增专业 |
| PUT | /{id} | admin | 修改专业 |
| DELETE | /{id} | admin | 删除专业 |

### 日志管理 (`/rest/logs`)
| 方法 | 路径 | 权限 | 说明 |
|------|------|------|------|
| GET | / | admin | 查询操作日志 |

## 注意事项

1. **PROJECT_OVERVIEW.md 已过期** — 该文档引用已经不存在的 `tableinfo`/`TableUtil`/`@Entity`/`@Column` 模块，当前实际架构以 `annotation + interceptor + proxy + filter` 为核心。
2. **请求体读取问题** — `ValidationInterceptor` 需要读取 `InputStream` 进行校验，同时 Spring 也需要读取用于 `@RequestBody`，因此需要 `RequestCachingFilter` 缓存请求体。如果新增接口也需要 `@RequestBody` 校验，确保 `RequestCachingFilter` 优先级最高（`@Order(HIGHEST_PRECEDENCE)`）。
3. **拦截器执行顺序** — WebConfig 中注册顺序：Validation → RequirePermission → LogOperation。如果调整顺序需注意依赖关系。
4. **权限双保险** — `@RequirePermission` 在拦截器层和代理层均会检查，修改其一需同步修改另一层。
5. **前端静态页面** — 在 `src/main/resources/static/` 下，通过 `login.html` 登录后跳转 `students.html`。
