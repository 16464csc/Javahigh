# NowSpringBoot1 改造说明文档（JDBC -> MyBatis）

> 本文档用于把 JDBC/JdbcTemplate 版本的后端项目改造为 Spring Boot + MyBatis 版本。
> 
> 参考基线：当前 `NowSpringBoot1` 项目中的 MyBatis 接入方式（`Mapper + XML + @MapperScan`）。

## 1. 改造目标

将“DAO 中手写 JDBC 访问数据库”的模式改造为“Service 调用 Mapper，SQL 放在 XML”的模式。

- 改造前：`Controller -> Service -> DAO(JDBC/JdbcTemplate) -> MySQL`
- 改造后：`Controller -> Service -> Mapper Interface -> Mapper XML -> MySQL`

改造收益：

1. SQL 与业务代码解耦，结构更清晰。
2. 复杂查询可用动态 SQL，维护成本更低。
3. 代码层次统一，便于团队协作与后续扩展。

---

## 2. 当前项目中的 MyBatis 基线实现

以下文件已经体现 MyBatis 的接入方式：

- `pom.xml`
  - 已引入 `org.mybatis.spring.boot:mybatis-spring-boot-starter`
- `src/main/resources/application.properties`
  - `mybatis.mapper-locations=classpath:mappers/*.xml`
  - `mybatis.type-aliases-package=org.example.nowspringboot1.entities`
- `src/main/java/org/example/nowspringboot1/NowSpringBoot1Application.java`
  - 使用 `@MapperScan("org.example.nowspringboot1.mapper")`
- `src/main/java/org/example/nowspringboot1/mapper/StudentMapper.java`
  - Mapper 接口（示例：`getAllStudents()`）
- `src/main/resources/mappers/StudentMapper.xml`
  - SQL 映射（`<mapper>` + `<select>`）

当前状态说明：

- `getStudents()` 已通过 MyBatis 查询数据库。
- `addStudent()` 仍是内存集合写入逻辑，尚未完全改为数据库持久化。

---

## 3. JDBC 与 MyBatis 改造对照

| JDBC 版本 | MyBatis 版本 |
|---|---|
| DAO 类中写 SQL | Mapper XML 中写 SQL |
| `JdbcTemplate.query/update` | `Mapper` 接口方法调用 |
| RowMapper 手动映射 | `resultType` / `resultMap` 映射 |
| Service 调用 DAO | Service 调用 Mapper |

---

## 4. 分步骤改造指南

### 4.1 添加依赖

在 `pom.xml` 中确保存在：

```xml
<dependency>
    <groupId>org.mybatis.spring.boot</groupId>
    <artifactId>mybatis-spring-boot-starter</artifactId>
    <version>3.0.3</version>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>

<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

### 4.2 配置数据源与 MyBatis

在 `src/main/resources/application.properties` 中配置：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/myjava
spring.datasource.username=root
spring.datasource.password=你的密码
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

mybatis.type-aliases-package=org.example.nowspringboot1.entities
mybatis.mapper-locations=classpath:mappers/*.xml
```

### 4.3 开启 Mapper 扫描

在启动类上添加：

```java
@MapperScan("org.example.nowspringboot1.mapper")
@SpringBootApplication
public class NowSpringBoot1Application {
}
```

### 4.4 DAO -> Mapper 接口迁移

把原 DAO 方法迁移到 `Mapper` 接口，例如：

```java
@Mapper
public interface StudentMapper {
    List<Student> getAllStudents();
    Student getByCode(String stuCode);
    int insertStudent(Student student);
}
```

### 4.5 SQL 迁移到 XML

在 `src/main/resources/mappers/StudentMapper.xml` 中实现 SQL：

```xml
<?xml version="1.0" encoding="UTF-8" ?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="org.example.nowspringboot1.mapper.StudentMapper">

    <resultMap id="StudentMap" type="org.example.nowspringboot1.entities.Student">
        <result column="stu_code" property="stuCode"/>
        <result column="stu_name" property="stuName"/>
        <result column="stu_age" property="stuAge"/>
    </resultMap>

    <select id="getAllStudents" resultMap="StudentMap">
        select stu_code, stu_name, stu_age from student
    </select>

    <select id="getByCode" parameterType="string" resultMap="StudentMap">
        select stu_code, stu_name, stu_age
        from student
        where stu_code = #{stuCode}
    </select>

    <insert id="insertStudent" parameterType="org.example.nowspringboot1.entities.Student">
        insert into student(stu_code, stu_name, stu_age)
        values(#{stuCode}, #{stuName}, #{stuAge})
    </insert>

</mapper>
```

### 4.6 Service 层替换调用

改造前（示意）：

- `StudentService` 调 `StudentDao` 或直接操作内存集合。

改造后（示意）：

```java
@Service
public class StudentService {
    @Autowired
    private StudentMapper studentMapper;

    public List<Student> getStudents() {
        return studentMapper.getAllStudents();
    }

    public void addStudent(Student student) {
        studentMapper.insertStudent(student);
    }
}
```

### 4.7 Controller 层最小改动

Controller 通常无需大改，只需继续调用 Service，并保持原有 `ApiResult<T>` 返回结构。

---

## 5. 针对当前 NowSpringBoot1 的建议改造项

优先完成以下 4 项：

1. 在 `StudentMapper.java` 中新增 `insertStudent(Student student)`。
2. 在 `StudentMapper.xml` 中新增 `<insert>` SQL。
3. 修改 `StudentService#addStudent`，由内存写入改为 mapper 入库。
4. 去除或弱化静态内存 `List` 作为主数据源的逻辑，保持数据库单一事实来源。

---

## 6. 常见问题与排错

1. `Invalid bound statement`：
   - 检查 XML `namespace` 是否等于 Mapper 接口全限定名。
   - 检查 XML `id` 是否等于接口方法名。

2. 查询字段为空：
   - 数据库字段与 Java 属性命名不一致时，使用 `resultMap` 明确映射。

3. 新增接口成功但数据库无数据：
   - 检查 Service 是否仍在写内存 List。
   - 检查是否调用了 Mapper `insert` 方法。

4. 查不到数据：
   - 检查 `spring.datasource.url` 对应库名是否与实际初始化数据一致。

---

## 7. 验收清单

- [ ] 项目可启动，MyBatis Mapper 正常加载。
- [ ] 查询接口返回数据库真实数据。
- [ ] 新增接口可写入数据库，重启后数据仍在。
- [ ] Service 不再依赖内存 List 作为主数据源。
- [ ] `namespace/id/resultMap` 自检通过。

---

## 8. 结论

本次改造的关键是数据访问层模式切换：

- 用 `Mapper` 接口定义数据操作能力。
- 用 XML 管理 SQL。
- 让 Service 专注业务逻辑。

完成后，项目可维护性与扩展性会明显优于纯 JDBC 写法，并且与当前项目已有实现方式保持一致。

