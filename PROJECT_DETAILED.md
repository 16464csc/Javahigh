# NowSpringBoot1 项目详细说明文档

> 学生信息管理系统 —— 基于 Spring Boot 3.3.5 + MyBatis，核心实践**自定义注解 + Spring 拦截器 + JDK 动态代理**实现权限验证、操作日志记录和参数校验。
> 最后更新：2026-06-02

---

## 目录

- [一、技术栈与项目信息](#一技术栈与项目信息)
- [二、项目结构总览](#二项目结构总览)
- [三、依赖与配置](#三依赖与配置)
- [四、实体模型](#四实体模型)
  - [4.1 Student（学生）](#41-student学生)
  - [4.2 Major（专业）](#42-major专业)
  - [4.3 OperationLog（操作日志）](#43-operationlog操作日志)
  - [4.4 LoginSession（登录会话）](#44-loginsession登录会话)
  - [4.5 ApiResult（统一响应）](#45-apiresult统一响应)
  - [4.6 LoginRequest / LoginResponse（登录 DTO）](#46-loginrequest--loginresponse登录-dto)
- [五、自定义注解](#五自定义注解)
  - [5.1 @StringLength](#51-stringlength)
  - [5.2 @NumberRange](#52-numberrange)
  - [5.3 @RequirePermission](#53-requirepermission)
  - [5.4 @LogOperation](#54-logoperation)
- [六、Spring 拦截器](#六spring-拦截器)
  - [6.1 ValidationInterceptor（参数校验拦截器）](#61-validationinterceptor参数校验拦截器)
  - [6.2 RequirePermissionInterceptor（权限验证拦截器）](#62-requirepermissioninterceptor权限验证拦截器)
  - [6.3 LogOperationInterceptor（操作日志拦截器）](#63-logoperationinterceptor操作日志拦截器)
  - [6.4 WebConfig（拦截器注册与代理配置）](#64-webconfig拦截器注册与代理配置)
- [七、JDK 动态代理层](#七jdk-动态代理层)
  - [7.1 ServiceProxyFactory（代理工厂）](#71-serviceproxyfactory代理工厂)
  - [7.2 ValidationInvocationHandler（验证处理器）](#72-validationinvocationhandler验证处理器)
  - [7.3 PermissionInvocationHandler（权限处理器）](#73-permissioninvocationhandler权限处理器)
  - [7.4 LoggingInvocationHandler（日志处理器）](#74-logginginvocationhandler日志处理器)
- [八、Servlet Filter 层](#八servlet-filter层)
  - [8.1 RequestCachingFilter（请求体缓存）](#81-requestcachingfilter请求体缓存)
  - [8.2 CachedBodyHttpServletRequest（缓存请求体包装）](#82-cachedbodyhttpservletrequest缓存请求体包装)
  - [8.3 SecurityFilter（安全过滤器）](#83-securityfilter安全过滤器)
- [九、工具类](#九工具类)
  - [9.1 SecurityContext（安全上下文）](#91-securitycontext安全上下文)
- [十、业务层（Service）](#十业务层service)
  - [10.1 IStudentService（接口）](#101-istudentservice接口)
  - [10.2 StudentService（实现类）](#102-studentservice实现类)
- [十一、持久层（Mapper + XML）](#十一持久层mapper--xml)
  - [11.1 StudentMapper + StudentMapper.xml](#111-studentmapper--studentmapperxml)
  - [11.2 MajorMapper + MajorMapper.xml](#112-majormapper--majormapperxml)
  - [11.3 OperationLogMapper + OperationLogMapper.xml](#113-operationlogmapper--operationlogmapperxml)
  - [11.4 LoginSessionMapper + LoginSessionMapper.xml](#114-loginsessionmapper--loginsessionmapperxml)
- [十二、控制器层](#十二控制器层)
  - [12.1 MyRestController（学生 REST API）](#121-myrestcontroller学生-rest-api)
  - [12.2 MajorController（专业管理 API）](#122-majorcontroller专业管理-api)
  - [12.3 LogController（日志查询 API）](#123-logcontroller日志查询-api)
  - [12.4 MyController（JSP 控制器）](#124-mycontrollerjsp-控制器)
- [十三、API 接口大全](#十三api-接口大全)
  - [13.1 学生管理](#131-学生管理)
  - [13.2 专业管理](#132-专业管理)
  - [13.3 日志管理](#133-日志管理)
  - [13.4 JSP 页面](#134-jsp-页面)
- [十四、完整请求处理链路](#十四完整请求处理链路)
  - [14.1 新增学生（admin 权限）](#141-新增学生admin-权限)
  - [14.2 查询学生列表（需登录）](#142-查询学生列表需登录)
  - [14.3 用户登录](#143-用户登录)
- [十五、数据库表结构](#十五数据库表结构)
  - [15.1 student 表](#151-student-表)
  - [15.2 major 表](#152-major-表)
  - [15.3 operation_log 表](#153-operation_log-表)
  - [15.4 login_session 表](#154-login_session-表)
- [十六、前端页面](#十六前端页面)
- [十七、启动方式](#十七启动方式)

---

## 一、技术栈与项目信息

| 项目 | 内容 |
|------|------|
| **项目名** | NowSpringBoot1 |
| **Java 版本** | 17 |
| **Spring Boot** | 3.3.5 |
| **ORM 框架** | MyBatis Spring Boot Starter 3.0.3 |
| **数据库** | MySQL |
| **JSON 工具** | FastJSON 2.0.32 |
| **视图技术** | JSP + 静态 HTML |
| **构建工具** | Maven |
| **服务器端口** | 8084 |
| **数据库名** | stuuse |

---

## 二、项目结构总览

```
NowSpringBoot1/
├── pom.xml                                              # Maven 依赖配置
├── CLAUDE.md                                            # (已创建) Claude Code 项目指南
├── PROJECT_OVERVIEW.md                                  # (已过期) 旧版项目概述
├── API_DOCUMENT.md                                      # API 文档
├── DATABASE_SCHEMA.md                                   # 数据库设计文档
├── FRONTEND_API.md                                      # 前端对接文档
│
├── src/main/java/org/example/nowspringboot1/
│   ├── NowSpringBoot1Application.java                   # 启动入口
│   │
│   ├── annotation/                                      # ★ 自定义运行时注解
│   │   ├── StringLength.java                            #   字符串长度约束
│   │   ├── NumberRange.java                             #   数值范围约束
│   │   ├── RequirePermission.java                       #   权限控制标记
│   │   └── LogOperation.java                            #   日志记录标记
│   │
│   ├── interceptor/                                     # ★ Spring 拦截器
│   │   ├── ValidationInterceptor.java                   #   参数校验拦截器
│   │   ├── RequirePermissionInterceptor.java            #   权限验证拦截器
│   │   ├── LogOperationInterceptor.java                 #   操作日志拦截器
│   │   └── WebConfig.java                               #   拦截器注册 + 代理配置
│   │
│   ├── proxy/                                           # ★ JDK 动态代理
│   │   ├── ServiceProxyFactory.java                     #   代理工厂
│   │   ├── ValidationInvocationHandler.java             #   注解校验工具
│   │   ├── PermissionInvocationHandler.java             #   权限检查工具
│   │   └── LoggingInvocationHandler.java                #   日志写入工具
│   │
│   ├── filter/                                          # Servlet Filter
│   │   ├── RequestCachingFilter.java                    #   请求体缓存
│   │   ├── CachedBodyHttpServletRequest.java            #   缓存请求体包装类
│   │   └── SecurityFilter.java                          #   安全过滤器（Token→用户）
│   │
│   ├── util/
│   │   └── SecurityContext.java                         #   ThreadLocal 安全上下文
│   │
│   ├── service/
│   │   ├── IStudentService.java                         #   学生服务接口
│   │   └── StudentService.java                          #   学生服务实现
│   │
│   ├── mapper/                                          # MyBatis Mapper 接口
│   │   ├── StudentMapper.java                           #   学生表操作
│   │   ├── MajorMapper.java                             #   专业表操作
│   │   ├── OperationLogMapper.java                      #   日志表操作
│   │   └── LoginSessionMapper.java                      #   登录会话表操作
│   │
│   ├── entities/                                        # 实体 / DTO
│   │   ├── Student.java                                 #   学生实体
│   │   ├── Major.java                                   #   专业实体
│   │   ├── OperationLog.java                            #   日志实体
│   │   ├── LoginSession.java                            #   登录会话实体
│   │   ├── LoginRequest.java                            #   登录请求 DTO
│   │   ├── LoginResponse.java                           #   登录响应 DTO
│   │   └── ApiResult.java                               #   统一响应封装
│   │
│   └── controller/
│       ├── MyRestController.java                        #   学生管理 REST API
│       ├── MajorController.java                         #   专业管理 REST API
│       ├── LogController.java                           #   日志查询 REST API
│       └── MyController.java                            #   JSP 页面控制器
│
├── src/main/resources/
│   ├── application.properties                           #  Spring Boot 配置
│   ├── mappers/                                         #  MyBatis XML 映射
│   │   ├── StudentMapper.xml
│   │   ├── MajorMapper.xml
│   │   ├── OperationLogMapper.xml
│   │   └── LoginSessionMapper.xml
│   ├── static/                                          #  静态前端页面
│   │   ├── login.html                                   #   登录页
│   │   ├── students.html                                #   学生管理页
│   │   └── hello.html
│   └── META-INF/resources/WEB-INF/jsp/
│       └── hello.jsp                                    #  JSP 页面
```

---

## 三、依赖与配置

### pom.xml 核心依赖

| 依赖 | 用途 |
|------|------|
| `spring-boot-starter-web` | Spring MVC + 内嵌 Tomcat |
| `spring-boot-starter-jdbc` | JDBC 数据源 |
| `mybatis-spring-boot-starter:3.0.3` | MyBatis 与 Spring Boot 集成 |
| `mysql-connector-j` | MySQL 驱动 |
| `fastjson:2.0.32` | JSON 序列化 |
| `tomcat-embed-jasper` | JSP 支持 |
| `jakarta.servlet.jsp.jstl` | JSTL 标签库 |
| `lombok` | （引入但未使用，项目为手写 getter/setter） |

### application.properties 核心配置

```properties
server.port=8084

# 数据源
spring.datasource.url=jdbc:mysql://localhost:3306/stuuse?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
spring.datasource.username=root
spring.datasource.password=123456

# MyBatis 配置
mybatis.mapper-locations=classpath:mappers/*.xml
mybatis.type-aliases-package=org.example.nowspringboot1.entities
mybatis.configuration.map-underscore-to-camel-case=true

# JSP 视图
spring.mvc.view.prefix=/WEB-INF/jsp/
spring.mvc.view.suffix=.jsp
```

---

## 四、实体模型

### 4.1 Student（学生）

**文件：** `entities/Student.java`

核心实体，字段上使用了**自定义校验注解**。

```java
public class Student {
    @StringLength(min = 11, max = 11, message = "学号必须为11位")
    private String stuCode;        // 学号（主键）

    private String stuName;        // 姓名
    private Integer majorId;       // 专业 ID（外键）
    private String majorName;      // 专业名称（联表查询，不映射数据库列）
    
    @NumberRange(min = 17, max = 25, message = "年龄必须在17-25之间")
    private int stuAge;            // 年龄
    
    private String phone;          // 电话
    private String role = "user";  // 角色：admin / user（默认 user）
}
```

**字段说明：**

| 字段 | 类型 | 注解约束 | 说明 |
|------|------|----------|------|
| stuCode | String | `@StringLength(11,11)` | 学号，固定11位 |
| stuName | String | 无 | 姓名 |
| majorId | Integer | 无 | 专业ID |
| majorName | String | 无 | 联表查询专用，非数据库列 |
| stuAge | int | `@NumberRange(17,25)` | 年龄，限17-25 |
| phone | String | 无 | 电话 |
| role | String | 无 | 权限角色，默认"user" |

### 4.2 Major（专业）

**文件：** `entities/Major.java`

```java
public class Major {
    private Integer id;         // 主键（自增）
    private String majorName;   // 专业名称
}
```

### 4.3 OperationLog（操作日志）

**文件：** `entities/OperationLog.java`

```java
public class OperationLog {
    private Integer id;            // 主键（自增）
    private String operator;       // 操作人（学号）
    private String operation;      // 操作描述
    private String methodName;     // 方法名（如 MyRestController.addStudent）
    private String params;         // 请求参数（JSON 字符串）
    private String result;         // 结果（"成功" 或 "失败: 错误信息"）
    private LocalDateTime createTime; // 操作时间
}
```

### 4.4 LoginSession（登录会话）

**文件：** `entities/LoginSession.java`

```java
public class LoginSession {
    private String token;       // UUID token（主键）
    private String stuCode;     // 对应学生学号
    private Integer revoked;    // 是否作废（0=有效，非0=无效）
}
```

### 4.5 ApiResult（统一响应）

**文件：** `entities/ApiResult.java`

所有 API 的统一返回格式：

```json
{
    "success": true,
    "message": "操作成功",
    "data": { ... }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| success | boolean | 是否成功 |
| message | String | 提示信息 |
| data | T | 响应数据 |

静态工厂方法：`ApiResult.ok(message, data)`、`ApiResult.fail(message)`

### 4.6 LoginRequest / LoginResponse（登录 DTO）

**LoginRequest：** 登录入参，含 `stuCode` + `stuName`

**LoginResponse：** 登录出参，含 `token`（UUID）+ `student`（学生对象）

---

## 五、自定义注解

核心设计：四个自定义注解，用于**声明式**地表达字段约束、权限需求和日志记录。

### 5.1 @StringLength

**作用：** 标注在**字段**上，约束字符串长度范围。

```java
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface StringLength {
    int min() default 0;
    int max() default Integer.MAX_VALUE;
    String message() default "字符串长度不符合要求";
}
```

**使用示例：** `@StringLength(min = 11, max = 11, message = "学号必须为11位")`

### 5.2 @NumberRange

**作用：** 标注在**字段**上，约束数值范围。

```java
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NumberRange {
    int min() default Integer.MIN_VALUE;
    int max() default Integer.MAX_VALUE;
    String message() default "数值范围不符合要求";
}
```

**使用示例：** `@NumberRange(min = 17, max = 25, message = "年龄必须在17-25之间")`

### 5.3 @RequirePermission

**作用：** 标注在**方法或类**上，声明所需的访问权限角色。支持类级别（该类的所有方法都需要指定权限）和方法级别。

```java
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequirePermission {
    String value();   // 角色名，如 "admin"
}
```

**使用示例：** `@RequirePermission("admin")`

### 5.4 @LogOperation

**作用：** 标注在**方法**上，声明该方法需要记录操作日志。

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogOperation {
    String value();   // 操作描述，如 "新增学生"
}
```

**使用示例：** `@LogOperation("新增学生")`

---

## 六、Spring 拦截器

三个拦截器均实现 `HandlerInterceptor` 接口，在 `WebConfig` 中统一注册。执行顺序固定：

> **ValidationInterceptor → RequirePermissionInterceptor → LogOperationInterceptor**

### 6.1 ValidationInterceptor（参数校验拦截器）

**文件：** `interceptor/ValidationInterceptor.java`

**职责：** 对所有标记有 `@RequestBody` 且参数类型属于 entities 包的方法，自动进行字段注解校验。

**执行流程：**
1. 判断 `handler` 是否为 `HandlerMethod`
2. 遍历方法参数，查找带 `@RequestBody` 注解的参数
3. 确认参数类型在 `org.example.nowspringboot1.entities` 包下
4. 读取请求体 JSON 字符串，反序列化为实体对象
5. 调用 `ValidationInvocationHandler.validate(entity)` 反射校验字段注解
6. 校验失败时返回错误 JSON（状态码 200，success=false）

**关键特性：** 依赖于 `RequestCachingFilter` 缓存请求体，因为 `InputStream` 只能读取一次。

### 6.2 RequirePermissionInterceptor（权限验证拦截器）

**文件：** `interceptor/RequirePermissionInterceptor.java`

**职责：** 对标注了 `@RequirePermission` 的方法或类进行权限验证。

**执行流程：**
1. 获取方法上的 `@RequirePermission` 注解
2. 方法上没有则降级取类级别注解
3. 从 `SecurityContext.getCurrentUser()` 获取当前用户角色
4. 若用户角色不满足要求（如需要 admin 但当前为 user 或未登录），返回权限不足

**权限判定逻辑：**
```java
"admin".equals(requiredRole) && !"admin".equals(userRole)  → 拒绝
```

**覆盖的方法：**
- `MyRestController.addStudentWithToken()` — admin
- `MyRestController.updateStudent()` — admin
- `MyRestController.deleteStudent()` — admin
- `MajorController.addMajor()` — admin
- `MajorController.updateMajor()` — admin
- `MajorController.deleteMajor()` — admin
- `LogController`（类级别） — admin

### 6.3 LogOperationInterceptor（操作日志拦截器）

**文件：** `interceptor/LogOperationInterceptor.java`

**职责：** 对标注了 `@LogOperation` 的方法，自动在方法执行完成后记录操作日志到数据库。

**双阶段处理：**

| 阶段 | 方法 | 操作 |
|------|------|------|
| 请求前 | `preHandle()` | 检测 `@LogOperation` 注解，将操作描述、方法对象、开始时间存入 request 属性 |
| 完成后 | `afterCompletion()` | 读取之前存储的信息，构造 `OperationLog` 对象，写入数据库 |

**日志记录内容：** 操作人（从 SecurityContext 取 stuCode）、操作描述、方法名、请求参数（JSON）、执行结果（成功/失败+异常信息）、操作时间。

### 6.4 WebConfig（拦截器注册与代理配置）

**文件：** `interceptor/WebConfig.java`

**双重职责：**

**① 注册拦截器：**

```java
@Override
public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(validationInterceptor).addPathPatterns("/rest/**");
    registry.addInterceptor(requirePermissionInterceptor).addPathPatterns("/rest/**");
    registry.addInterceptor(logOperationInterceptor).addPathPatterns("/rest/**");
}
```

所有拦截器只作用于 `/rest/**` 路径（REST API），JSP 路径 `/my/**` 不受影响。

**② 创建 Service 动态代理 Bean：**

```java
@Bean
public IStudentService studentServiceProxy(StudentService studentService,
                                            OperationLogMapper operationLogMapper) {
    return ServiceProxyFactory.createProxy(studentService, IStudentService.class, operationLogMapper);
}
```

生成 `IStudentService` 的 JDK 动态代理，使 Service 层也拥有权限验证和日志记录能力（双保险机制）。

---

## 七、JDK 动态代理层

代理层是拦截器的**补充和加固**——即使拦截器出现问题（如路径配置遗漏），代理层仍能拦截。

### 7.1 ServiceProxyFactory（代理工厂）

**文件：** `proxy/ServiceProxyFactory.java`

**职责：** 通过 JDK `Proxy.newProxyInstance` 创建服务接口的动态代理。

**代理执行顺序：**

```
1. 权限验证（检查 @RequirePermission）
       ↓
2. 执行目标方法
       ↓
3. finally 中日志记录（检查 @LogOperation）
```

### 7.2 ValidationInvocationHandler（验证处理器）

**文件：** `proxy/ValidationInvocationHandler.java`

**职责：** 提供静态方法 `validate(Object target)`，通过反射读取对象字段上的 `@StringLength` 和 `@NumberRange` 注解并校验。

**核心逻辑：**
```java
for (Field field : clazz.getDeclaredFields()) {
    // 检查 @StringLength → 比较字符串实际长度
    // 检查 @NumberRange → 比较数值实际大小
    // 不满足时抛出 IllegalArgumentException
}
```

### 7.3 PermissionInvocationHandler（权限处理器）

**文件：** `proxy/PermissionInvocationHandler.java`

**职责：** 提供静态方法 `checkPermission(requiredRole, userRole)`，比较所需角色和实际角色，不匹配则抛出 `SecurityException`。

### 7.4 LoggingInvocationHandler（日志处理器）

**文件：** `proxy/LoggingInvocationHandler.java`

**职责：** 封装日志写入逻辑，将操作信息持久化到 `operation_log` 表。

---

## 八、Servlet Filter 层

Filter 在拦截器之前执行，为后续处理做准备。

### 8.1 RequestCachingFilter（请求体缓存）

**文件：** `filter/RequestCachingFilter.java`

**注解：** `@Order(Ordered.HIGHEST_PRECEDENCE)` — 最高优先级，最先执行。

**职责：** 将 `HttpServletRequest` 包装为 `CachedBodyHttpServletRequest`，使得请求体 `InputStream` 可被多次读取。这是必需的，因为 `ValidationInterceptor` 会读取请求体进行校验，而 Spring 解析 `@RequestBody` 也需要读取一次。

**执行位置：** Filter 链中第一个执行。

### 8.2 CachedBodyHttpServletRequest（缓存请求体包装）

**文件：** `filter/CachedBodyHttpServletRequest.java`

**职责：** 继承 `HttpServletRequestWrapper`，在构造时一次性读取所有请求体字节并缓存到 `byte[]` 数组中，后续每次调用 `getInputStream()` 都返回一个新的 `ByteArrayInputStream`。

### 8.3 SecurityFilter（安全过滤器）

**文件：** `filter/SecurityFilter.java`

**职责：** 从请求头 `X-Token` 中解析 token，查询对应的 `Student` 对象，设置到 `SecurityContext` 中供拦截器使用。

**执行流程：**
1. 读取 `X-Token` 请求头
2. 调用 `studentService.getStudentByToken(token)` 查询学生
3. 查到有效学生则 `SecurityContext.setCurrentUser(student)`
4. 执行后续 Filter 和 拦截器链
5. finally 中 `SecurityContext.clear()` 清理 ThreadLocal

---

## 九、工具类

### 9.1 SecurityContext（安全上下文）

**文件：** `util/SecurityContext.java`

**职责：** 基于 `ThreadLocal` 存储当前登录用户信息，同一请求的各组件间共享。

```java
public class SecurityContext {
    private static final ThreadLocal<Student> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(Student student) { ... }  // 设置（由 SecurityFilter 调用）
    public static Student getCurrentUser() { ... }               // 获取（由拦截器调用）
    public static void clear() { ... }                           // 清理（由 SecurityFilter finally 调用）
}
```

**生命周期：** 请求进入 → SecurityFilter 设置 → 拦截器/Controller 使用 → SecurityFilter finally 清理。

---

## 十、业务层（Service）

### 10.1 IStudentService（接口）

**文件：** `service/IStudentService.java`

```java
public interface IStudentService {
    List<Student> getStudents();                  // 获取所有学生
    List<Student> queryStudents(String code, String name);  // 条件查询
    Student getStudentByCode(String stuCode);     // 按学号查询
    void addStudent(Student student);             // 新增学生
    void updateStudent(Student student);          // 修改学生
    void deleteStudent(String stuCode);           // 删除学生
    LoginResponse login(String stuCode, String stuName);  // 登录
    Student getStudentByToken(String token);      // 按 token 查学生
}
```

### 10.2 StudentService（实现类）

**文件：** `service/StudentService.java`

**核心方法详解：**

| 方法 | 逻辑 |
|------|------|
| **login** | ①参数非空校验 → ②`findByCode`查学生 → ③比对姓名 → ④生成 UUID token → ⑤写入 login_session → ⑥返回 token+student |
| **getStudentByToken** | ①token为空返回null → ②查 login_session → ③revoked非0返回null → ④查 student 并返回 |
| **addStudent** | ①参数/姓名/学号非空校验 → ②学号重复校验 → ③insert |
| **updateStudent** | ①学号非空校验 → ②查是否存在 → ③update |
| **deleteStudent** | ①学号非空校验 → ②查是否存在 → ③deleteByCode |
| **queryStudents** | 委托 Mapper 的 `queryStudents(code, name)` 动态 SQL |

---

## 十一、持久层（Mapper + XML）

MyBatis 映射关系：Mapper 接口全限定名 = XML namespace，接口方法名 = XML 的 id。

### 11.1 StudentMapper + StudentMapper.xml

**文件：** `mapper/StudentMapper.java` + `mappers/StudentMapper.xml`

**支持的 SQL 操作：**

| 方法 | SQL 类型 | 说明 |
|------|----------|------|
| getAllStudents | SELECT + LEFT JOIN major | 查询所有学生（含专业名）|
| queryStudents | SELECT + LEFT JOIN major + 动态 WHERE | 按学号/姓名条件查询 |
| findByCode | SELECT + LEFT JOIN major + WHERE stuCode | 按学号查单个学生 |
| insert | INSERT | 新增学生 |
| update | UPDATE | 修改学生 |
| deleteByCode | DELETE | 按学号删除学生 |

**关键细节：**
- 使用 `<resultMap id="StudentWithMajorMap">` 继承自 `StudentMap`，额外映射 `major_name`
- 条件查询使用 MyBatis 动态 SQL：`<where><if test="code != null">...</if></where>`
- 数据库列名使用原始大小写 `StuCode`、`StuName`（与实体类字段对应）

### 11.2 MajorMapper + MajorMapper.xml

**文件：** `mapper/MajorMapper.java` + `mappers/MajorMapper.xml`

**支持的 SQL 操作：** getAllMajors、findById、insert（自增主键）、update、deleteById

### 11.3 OperationLogMapper + OperationLogMapper.xml

**文件：** `mapper/OperationLogMapper.java` + `mappers/OperationLogMapper.xml`

**支持的 SQL 操作：** insert（自增主键）、findAll（按 create_time DESC 排序）

### 11.4 LoginSessionMapper + LoginSessionMapper.xml

**文件：** `mapper/LoginSessionMapper.java` + `mappers/LoginSessionMapper.xml`

**支持的 SQL 操作：** insert、findByToken

---

## 十二、控制器层

### 12.1 MyRestController（学生 REST API）

**文件：** `controller/MyRestController.java`

**路径：** `/rest/my`

**注解：** `@RestController`、`@CrossOrigin(origins = "*")`

所有返回类型均为 `ApiResult<T>` 统一格式。

| 方法 | HTTP | 路径 | 权限 | @LogOperation | @RequirePermission |
|------|------|------|------|:---:|:---:|
| hello | GET | /hello | 无 | - | - |
| login | POST | /login | 无 | - | - |
| getStudents | GET | /getStudents | 无 | ✅ | - |
| students | GET | /students | 需登录(token) | ✅ | - |
| studentDetail | GET | /students/{stuCode} | 需登录(token) | ✅ | - |
| addStudentWithToken | POST | /addStudent | admin | ✅ | ✅ |
| updateStudent | PUT | /students/{stuCode} | admin | ✅ | ✅ |
| deleteStudent | DELETE | /students/{stuCode} | admin | ✅ | ✅ |

**注意：** `getStudents`（旧接口）没有 token 校验，直接查询全部。`students`（新接口）需要 token 校验登录状态。

### 12.2 MajorController（专业管理 API）

**文件：** `controller/MajorController.java`

**路径：** `/rest/majors`

| 方法 | HTTP | 路径 | 权限 | @LogOperation | @RequirePermission |
|------|------|------|------|:---:|:---:|
| getAllMajors | GET | / | 无 | ✅ | - |
| getMajor | GET | /{id} | 无 | ✅ | - |
| addMajor | POST | / | admin | ✅ | ✅ |
| updateMajor | PUT | /{id} | admin | ✅ | ✅ |
| deleteMajor | DELETE | /{id} | admin | ✅ | ✅ |

### 12.3 LogController（日志查询 API）

**文件：** `controller/LogController.java`

**路径：** `/rest/logs`

**类级别注解：** `@RequirePermission("admin")` — 整个类所有方法都需要 admin 权限。

| 方法 | HTTP | 路径 | 权限 |
|------|------|------|------|
| getLogs | GET | / | admin |

### 12.4 MyController（JSP 控制器）

**文件：** `controller/MyController.java`

**路径：** `/my`

旧版 JSP 控制器，仅作为演示使用，不涉及权限/日志/校验。

| 方法 | HTTP | 路径 | 说明 |
|------|------|------|------|
| hello | GET | /hello | 返回 hello.jsp 视图 |

---

## 十三、API 接口大全

### 13.1 学生管理

**基础路径：** `/rest/my`

#### POST /login — 登录

```
请求体: {"stuCode": "20210010001", "stuName": "张三"}
响应体:
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "uuid-string",
    "student": { ... }
  }
}
```

#### GET /getStudents — 查询学生列表（旧接口，无需登录）

```
参数: ?name=张 (可选)
响应: ApiResult<List<Student>>
```

#### GET /students — 条件查询（需登录）

```
请求头: X-Token: <登录获取的token>
参数: ?code=2021001&name=张 (均可选)
响应: ApiResult<List<Student>>
```

#### GET /students/{stuCode} — 查看详情（需登录）

```
请求头: X-Token: <token>
响应: ApiResult<Student>
```

#### POST /addStudent — 新增学生（需 admin）

```
请求头: X-Token: <admin的token>
请求体: {"stuCode":"20210010001","stuName":"张三","majorId":1,"stuAge":20,"phone":"13800138000","role":"user"}
响应: ApiResult
```

#### PUT /students/{stuCode} — 修改学生（需 admin）

```
请求头: X-Token: <admin的token>
请求体: {"stuName":"李四","majorId":2,"stuAge":21,"phone":"13900139000","role":"user"}
响应: ApiResult
```

#### DELETE /students/{stuCode} — 删除学生（需 admin）

```
请求头: X-Token: <admin的token>
响应: ApiResult
```

### 13.2 专业管理

**基础路径：** `/rest/majors`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | / | 查询所有专业 | 无 |
| GET | /{id} | 查询专业详情 | 无 |
| POST | / | 新增专业 | admin |
| PUT | /{id} | 修改专业 | admin |
| DELETE | /{id} | 删除专业 | admin |

### 13.3 日志管理

**基础路径：** `/rest/logs`

| 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|
| GET | / | 查询所有操作日志（按时间倒序） | admin |

### 13.4 JSP 页面

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /my/hello | JSP 演示页面 |

---

## 十四、完整请求处理链路

### 14.1 新增学生（admin 权限）

```
请求: POST /rest/my/addStudent
       Headers: { X-Token: "admin用户的token" }
       Body: { "stuCode": "20240010001", "stuName": "张三", "stuAge": 20, ... }

 ┌─ Filter 链 ─────────────────────────────────────────────────────┐
 │                                                                  │
 │  1. RequestCachingFilter (HIGHEST_PRECEDENCE)                   │
 │     → 缓存请求体为 byte[]，后续可多次读取 InputStream             │
 │                                                                  │
 │  2. SecurityFilter                                               │
 │     → 读取 X-Token → studentService.getStudentByToken(token)     │
 │     → 查到 Student(role="admin")                                 │
 │     → SecurityContext.setCurrentUser(student)                    │
 │     → chain.doFilter()                                           │
 │     → finally: SecurityContext.clear()                           │
 └──────────────────────────────────────────────────────────────────┘

 ┌─ 拦截器链 ───────────────────────────────────────────────────────┐
 │                                                                  │
 │  3. ValidationInterceptor.preHandle()                            │
 │     → 找 @RequestBody Student 参数                                │
 │     → 反序列化请求体为 Student 对象                               │
 │     → ValidationInvocationHandler.validate(student)              │
 │       → 检查 stuCode: @StringLength(11,11) → 长度11 → OK         │
 │       → 检查 stuAge:  @NumberRange(17,25)  → 值20  → OK         │
 │     → 通过，继续                                                 │
 │                                                                  │
 │  4. RequirePermissionInterceptor.preHandle()                     │
 │     → 找 @RequirePermission("admin")                             │
 │     → SecurityContext.getCurrentUser().getRole() = "admin"       │
 │     → "admin" == "admin" → 通过                                  │
 │                                                                  │
 │  5. LogOperationInterceptor.preHandle()                          │
 │     → 找 @LogOperation("新增学生")                                │
 │     → request.setAttribute("_log_operation", "新增学生")          │
 │     → request.setAttribute("_log_start_time", ...)               │
 └──────────────────────────────────────────────────────────────────┘

 ┌─ Controller ─────────────────────────────────────────────────────┐
 │                                                                  │
 │  6. MyRestController.addStudentWithToken()                       │
 │     → studentService.addStudent(student)                         │
 │       ┌─── JDK 动态代理 ────────────────────────────────────┐    │
 │       │  7. Proxy: 检查 @RequirePermission("admin")          │    │
 │       │     → PermissionInvocationHandler.checkPermission()  │    │
 │       │     → 通过                                           │    │
 │       │                                                      │    │
 │       │  8. StudentService.addStudent(student)               │    │
 │       │     → 参数非空校验                                   │    │
 │       │     → findByCode 查重 → 不存在则 insert              │    │
 │       │                                                      │    │
 │       │  9. finally: 检查 @LogOperation                      │    │
 │       │     → LoggingInvocationHandler.log()                 │    │
 │       │     → 写入 operation_log 表                          │    │
 │       └──────────────────────────────────────────────────────┘    │
 │     → return ApiResult.ok("新增成功", null)                       │
 └──────────────────────────────────────────────────────────────────┘

 ┌─ 拦截器后处理 ────────────────────────────────────────────────────┐
 │                                                                  │
 │  10. LogOperationInterceptor.afterCompletion()                   │
 │      → 构造 OperationLog 对象                                    │
 │      → 操作人: admin的stuCode                                    │
 │      → 操作: "新增学生"                                          │
 │      → 结果: "成功"                                              │
 │      → operationLogMapper.insert(log)                            │
 │                                                                  │
 └──────────────────────────────────────────────────────────────────┘
```

### 14.2 查询学生列表（需登录）

```
请求: GET /rest/my/students?name=张
       Headers: { X-Token: "xxxx" }

简略链路:
  RequestCachingFilter → SecurityFilter (token→user→SecurityContext)
  → ValidationInterceptor (无 @RequestBody，跳过)
  → RequirePermissionInterceptor (无 @RequirePermission，跳过)
  → LogOperationInterceptor (preHandle: 记录 @LogOperation("条件查询学生"))
  → MyRestController.students() (校验token非空，调用queryStudents)
  → LogOperationInterceptor (afterCompletion: 写日志)
```

### 14.3 用户登录

```
请求: POST /rest/my/login
       Body: { "stuCode": "xxx", "stuName": "xxx" }

简略链路:
  RequestCachingFilter → SecurityFilter (无X-Token，跳过)
  → ValidationInterceptor (校验 LoginRequest 对象——LoginRequest没有注解，跳过)
  → RequirePermissionInterceptor (无 @RequirePermission，跳过)
  → LogOperationInterceptor (无 @LogOperation，跳过)
  → MyRestController.login()
     → StudentService.login(stuCode, stuName)
       → findByCode 查学生
       → 比对姓名
       → 生成 UUID token
       → insert login_session
       → 返回 LoginResponse(token, student)
```

---

## 十五、数据库表结构

基于 MyBatis Mapper XML 推断的表结构：

### 15.1 student 表

```sql
CREATE TABLE student (
    StuCode  VARCHAR(11) NOT NULL PRIMARY KEY,  -- 学号（主键）
    StuName  VARCHAR(50),                         -- 姓名
    MajorId  INT,                                 -- 专业ID（关联 major.id）
    StuAge   INT,                                 -- 年龄
    Phone    VARCHAR(20),                         -- 电话
    role     VARCHAR(10) DEFAULT 'user'           -- 角色（admin/user）
);
```

### 15.2 major 表

```sql
CREATE TABLE major (
    id         INT AUTO_INCREMENT PRIMARY KEY,  -- 主键（自增）
    major_name VARCHAR(100)                      -- 专业名称
);
```

### 15.3 operation_log 表

```sql
CREATE TABLE operation_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,  -- 主键（自增）
    operator    VARCHAR(11),                      -- 操作人学号
    operation   VARCHAR(200),                     -- 操作描述
    method_name VARCHAR(200),                     -- 方法名
    params      TEXT,                             -- 请求参数（JSON）
    result      VARCHAR(500),                     -- 执行结果
    create_time DATETIME                          -- 操作时间
);
```

### 15.4 login_session 表

```sql
CREATE TABLE login_session (
    token   VARCHAR(36) PRIMARY KEY,  -- UUID token
    StuCode VARCHAR(11),              -- 学生学号
    revoked INT DEFAULT 0             -- 是否作废（0=有效）
);
```

---

## 十六、前端页面

位于 `src/main/resources/static/`：

| 文件 | 说明 |
|------|------|
| login.html | 登录页面 → POST /rest/my/login → 存 token 到 localStorage → 跳转 students.html |
| students.html | 学生管理页面 → 列表展示、条件查询、新增、修改、删除（通过 X-Token 鉴权）|
| hello.html | 静态测试页面 |

**前后端交互方式：**
- 登录后 token 存 `localStorage`
- 每次请求通过 `fetch(url, { headers: { 'X-Token': token } })` 携带
- 响应统一为 `ApiResult` 格式，前端解析 `success` 和 `message`

---

## 十七、启动方式

```bash
# 1. 确保 MySQL 已启动，数据库 stuuse 已创建
# 2. 确保 application.properties 中的数据库用户名密码正确
# 3. 确保数据库表已创建（参考第十五章）

# 4. 启动项目
cd D:\Code\Javahigh\finalwork\NowSpringBoot1
mvn spring-boot:run

# 或直接运行主类
# org.example.nowspringboot1.NowSpringBoot1Application

# 5. 访问
# 登录页: http://localhost:8084/login.html
# API测试: http://localhost:8084/rest/my/hello
```

---

## 附：设计要点总结

### 双保险机制

| 防护层面 | 权限验证 | 日志记录 | 参数校验 |
|----------|----------|----------|----------|
| **拦截器层** | RequirePermissionInterceptor | LogOperationInterceptor | ValidationInterceptor |
| **代理层** | ServiceProxyFactory | ServiceProxyFactory | ValidationInvocationHandler（工具类） |

### 请求体缓存解决的核心问题

`InputStream` 在 Servlet 规范中只能读取一次。本项目有两个组件需要读取请求体：
1. `ValidationInterceptor` — 反序列化校验字段注解
2. Spring MVC 框架 — 解析 `@RequestBody`

`RequestCachingFilter` 将原始的 `HttpServletRequest` 包装为 `CachedBodyHttpServletRequest`，后续每次调用 `getInputStream()` 都从缓存的 `byte[]` 返回，解决重复读取问题。

### 自定义注解生命周期要求

所有自定义注解的 `@Retention` 都设为 `RUNTIME`，否则运行时反射无法读取。
