# NowSpringBoot1 项目梳理（Spring Boot + MyBatis）

> 本文档基于当前仓库代码结构梳理：每个类/文件的作用、整体调用链路，以及 **MyBatis 框架在本项目中的体现与工作方式**。

## 1. 项目概览

### 1.1 技术栈

* 后端框架：Spring Boot `3.3.5`
* ORM/持久层：MyBatis Spring Boot Starter `3.0.3`
* 数据库：MySQL（通过 JDBC DataSource 连接）
* 页面：
  * 静态页面：`src/main/resources/static/*.html`
  * JSP：`src/main/resources/META-INF/resources/WEB-INF/jsp/*.jsp`

### 1.2 启动入口

* `src/main/java/org/example/nowspringboot1/NowSpringBoot1Application.java`
  * `@SpringBootApplication`：Spring Boot 启动入口
  * `@MapperScan("org.example.nowspringboot1.mapper")`：**扫描 MyBatis Mapper 接口**（非常关键）

> 说明：`@MapperScan` 会把 `mapper/` 包下的接口注册为 Spring Bean，MyBatis 会为这些接口生成代理对象，调用接口方法时会去执行对应的 XML SQL。

### 1.3 配置文件

* `src/main/resources/application.properties`
  * 端口：`server.port=8084`
  * 数据源（你的库名是 `stuuse`）：
    * `spring.datasource.url=jdbc:mysql://localhost:3306/stuuse...`
    * `spring.datasource.username=root`
    * `spring.datasource.password=123456`
  * MyBatis：
    * `mybatis.mapper-locations=classpath:mappers/*.xml`：**加载 MyBatis XML 映射文件**
    * `mybatis.type-aliases-package=org.example.nowspringboot1.entities`：实体类别名扫描（可选优化）
    * `mybatis.configuration.map-underscore-to-camel-case=true`：下划线转驼峰（本项目主要使用 `resultMap` 显式映射，仍可保留）

## 2. 目录结构与分层职责

```
src/main/java/org/example/nowspringboot1/
  ├─ controller/   # Web 接口层（REST 接口 + JSP 控制器）
  ├─ service/      # 业务层（登录、token 校验、学生增查）
  ├─ mapper/       # MyBatis Mapper 接口层（方法声明）
  ├─ entities/     # 实体/DTO/统一响应模型
  ├─ annotation/   # 自定义注解（反射生成表信息用，非 MyBatis 注解）
  ├─ tableinfo/    # 表结构信息模型（配合 TableUtil 使用）
  └─ utils/        # 工具类（TableUtil）

src/main/resources/
  ├─ mappers/      # MyBatis XML 映射文件（SQL 写在这里）
  ├─ static/       # 静态前端页面（login.html / students.html）
  └─ META-INF/resources/WEB-INF/jsp/  # JSP 视图
```

## 3. Web 层（controller）

### 3.1 `MyController`（JSP 页面控制器）

* 文件：`src/main/java/org/example/nowspringboot1/controller/MyController.java`
* 注解：`@Controller`
* 路径：`/my`
* 作用：演示 JSP 渲染
  * `GET /my/hello`：给 `Model` 写入 `title/userName/items`，返回视图名 `hello`
  * 对应 JSP：`/WEB-INF/jsp/hello.jsp`

### 3.2 `MyRestController`（REST API）

* 文件：`src/main/java/org/example/nowspringboot1/controller/MyRestController.java`
* 注解：`@RestController`
* 基础路径：`/rest/my`
* 依赖：`StudentService`

接口（按是否需要登录 token 分组）：

**无需 token**

* `GET /rest/my/hello`：连通性测试，返回字符串 `hello`
* `POST /rest/my/login`：登录
  * RequestBody：`LoginRequest { stuCode, stuName }`
  * Response：`ApiResult<LoginResponse>`（包含 token + student）

**需要 token（Header：X-Token）**

* `GET /rest/my/students?code=&name=`：学生列表/条件查询
* `GET /rest/my/students/{stuCode}`：学生详情
* `POST /rest/my/addStudent`：新增学生

**兼容旧接口（不做 token 校验）**

* `GET /rest/my/getStudents?name=`：注释写明“兼容旧接口”，直接查询

> 重点：本项目的“鉴权”是手动在 Controller 里调用 `studentService.getStudentByToken(token)` 来判断是否登录。

## 4. 业务层（service）

### 4.1 `StudentService`

* 文件：`src/main/java/org/example/nowspringboot1/service/StudentService.java`
* 注解：`@Service`
* 依赖：
  * `StudentMapper`：操作 `student` 表
  * `LoginSessionMapper`：操作 `login_session` 表（持久化 token 会话）

核心方法：

* `login(stuCode, stuName)`
  1. 校验参数非空
  2. `studentMapper.findByCode(stuCode)` 查询学生
  3. 比对姓名是否一致
  4. 生成 `UUID` token
  5. 写入 `login_session(token, StuCode, revoked)`
  6. 返回 `LoginResponse(token, student)`

* `getStudentByToken(token)`
  1. token 为空 → 返回 `null`
  2. `loginSessionMapper.findByToken(token)`
  3. `revoked != 0` → 视为无效
  4. 再通过 `session.stuCode` 查 student 并返回

* `queryStudents(code, name)`：条件查询
* `getStudentByCode(stuCode)`：根据学号查
* `addStudent(student)`：新增（含参数校验 + 学号重复校验）

## 5. 数据模型（entities）

### 5.1 `Student`

* 文件：`src/main/java/org/example/nowspringboot1/entities/Student.java`
* 作用：学生表实体
* 字段：`stuCode`、`stuName`、`stuAge`

### 5.2 `LoginSession`

* 文件：`src/main/java/org/example/nowspringboot1/entities/LoginSession.java`
* 作用：登录会话（token）表实体
* 字段：
  * `token`：登录 token
  * `stuCode`：对应学生学号（注意数据库列名是 `StuCode`）
  * `revoked`：是否作废（0=有效，非0=无效）

### 5.3 DTO / 统一响应

* `LoginRequest`：登录入参（`stuCode` + `stuName`）
* `LoginResponse`：登录出参（`token` + `student`）
* `ApiResult<T>`：统一返回结构
  * `success`：是否成功
  * `message`：提示信息
  * `data`：数据

## 6. MyBatis 框架在本项目中的体现（重点）

### 6.1 你项目里的 MyBatis 组成部分有哪些？

MyBatis 在本项目主要体现在 **四个位置**：

1. **依赖引入**：`pom.xml`
   * `org.mybatis.spring.boot:mybatis-spring-boot-starter:3.0.3`

2. **Mapper 扫描**：`NowSpringBoot1Application.java`
   * `@MapperScan("org.example.nowspringboot1.mapper")`

3. **Mapper 接口（Java）**：`src/main/java/.../mapper/`
   * `StudentMapper.java`
   * `LoginSessionMapper.java`
   * 这些接口上有 `@Mapper`（即使有 `@MapperScan`，保留也没问题）

4. **SQL 映射（XML）**：`src/main/resources/mappers/`
   * `StudentMapper.xml`
   * `LoginSessionMapper.xml`

> 关键点：**Mapper 接口的方法** 与 **XML 中的 `<select>/<insert>` 的 id** 必须一致；XML 的 `namespace` 必须是 Mapper 接口的“全限定名”。

### 6.2 Mapper 接口 与 XML 的对应关系

#### StudentMapper

* 接口：`org.example.nowspringboot1.mapper.StudentMapper`
  * `List<Student> getAllStudents()`
  * `List<Student> queryStudents(String code, String name)`
  * `Student findByCode(String stuCode)`
  * `int insert(Student student)`

* XML：`mappers/StudentMapper.xml`
  * `<mapper namespace="org.example.nowspringboot1.mapper.StudentMapper">`
  * SQL 片段复用：`<sql id="StudentColumns">StuCode, StuName, StuAge</sql>`
  * 结果映射：`<resultMap id="StudentMap" type="...Student">`
    * `StuCode → stuCode`
    * `StuName → stuName`
    * `StuAge → stuAge`
  * 动态条件查询：
    * `<where>` + `<if test="...">`

> 你特别强调表字段是 `StuCode`：本项目 `StudentMapper.xml` 与 `LoginSessionMapper.xml` 都是按 `StuCode` 显式映射，避免了大小写/驼峰带来的不确定性。

#### LoginSessionMapper

* 接口：`org.example.nowspringboot1.mapper.LoginSessionMapper`
  * `int insert(LoginSession session)`
  * `LoginSession findByToken(String token)`

* XML：`mappers/LoginSessionMapper.xml`
  * `insert into login_session(token, StuCode, revoked) ...`
  * `select token, StuCode, revoked from login_session where token = #{token} limit 1`

### 6.3 MyBatis 在运行时是怎么工作的（简化版）

以“查询学生列表”为例：

1. 浏览器请求：`GET /rest/my/students?name=张`
2. `MyRestController.students()`
   * 从 Header 取 `X-Token`
   * 调 `studentService.getStudentByToken(token)` 校验登录
3. `StudentService.queryStudents(code, name)`
4. 调用 MyBatis 代理对象：`studentMapper.queryStudents(code, name)`
5. MyBatis 根据：
   * `namespace = StudentMapper 接口全名`
   * `id = queryStudents`
   找到 XML 中对应 `<select id="queryStudents">` 的 SQL
6. 执行 SQL，把结果按 `resultMap` 映射为 `List<Student>`
7. 返回给 Controller，包装成 `ApiResult.ok(...)`

## 7. 前端静态页面（static）与 token 交互

### 7.1 `login.html`

* 请求：`POST /rest/my/login`
* 成功后：
  * `localStorage.setItem('student_token', token)`
  * 跳转到 `/students.html`

### 7.2 `students.html`

* 页面加载：
  * 从 `localStorage` 读取 `student_token`
  * 若 token 不存在：跳转 `/login.html`
* 请求时携带 token：
  * `fetch('/rest/my/students?...', { headers: { 'X-Token': token } })`
  * `fetch('/rest/my/addStudent', { headers: { 'X-Token': token } })`

## 8. 其他模块（annotation / tableinfo / utils）

这些类 **不是 MyBatis 的一部分**，而是“手写注解 + 反射”的一套表结构描述工具。

### 8.1 `annotation` 包

* `Entity`：类注解，提供 `tableName()`
* `Column`：字段注解，提供 `columnName/type/size/comment`

> 注意：`Column.java` 当前未声明 `@Target/@Retention`，如果希望运行时通过反射读取注解，建议补上（否则默认保留策略可能导致拿不到）。

### 8.2 `tableinfo` 包

* `TableInfo`：包含 `tableName` 与 `List<TableColumn>`，可拼接 `CREATE TABLE` SQL
* `TableColumn`：列信息模型（name/type/size/comment）

### 8.3 `TableUtil`

* `TableUtil.getTableColumns(Object entity)`：
  * 读取实体类上的 `@Entity`
  * 扫描字段上的 `@Column`
  * 组装 `TableInfo` 返回

> 当前项目主业务（登录/学生增查）并未直接使用这套工具；它更像实验扩展/工具示例。

## 9. 两条核心业务链路（摘要）

### 9.1 登录链路

`login.html` → `POST /rest/my/login` → `MyRestController.login` → `StudentService.login`

→ `StudentMapper.findByCode`（查 student）

→ 生成 token → `LoginSessionMapper.insert`（写 login_session） → 返回 token

### 9.2 带 token 的查询/新增链路

`students.html`（带 `X-Token`）

→ `MyRestController.students/addStudent`

→ `StudentService.getStudentByToken`（查 login_session + 查 student）

→ `StudentMapper.queryStudents/insert`

## 10. 常见排查点（和 MyBatis 相关）

1. **接口方法名是否与 XML 的 id 一致**
   * 例如 `StudentMapper.queryStudents` ↔ `<select id="queryStudents">`

2. **namespace 是否为接口全限定名**
   * `<mapper namespace="org.example.nowspringboot1.mapper.StudentMapper">`

3. **数据库字段名大小写/拼写是否一致**
   * 你这里是 `StuCode`，XML 里已显式写死 `StuCode`，这是最稳的写法。

4. **mapper-locations 配置是否能加载到 XML**
   * `mybatis.mapper-locations=classpath:mappers/*.xml`

