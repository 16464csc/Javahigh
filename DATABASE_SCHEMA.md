# 数据库表结构说明

## 1. 专业信息表 (major)

```sql
CREATE TABLE major (
    id          INT          AUTO_INCREMENT PRIMARY KEY COMMENT '专业ID',
    major_name  VARCHAR(100) NOT NULL                     COMMENT '专业名称'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='专业信息表';
```

**说明**: 存放专业信息，student 表通过 `MajorId` 外键引用此表。

**初始数据**:
```sql
INSERT INTO major (major_name) VALUES ('计算机科学与技术');
INSERT INTO major (major_name) VALUES ('软件工程');
INSERT INTO major (major_name) VALUES ('数据科学与大数据技术');
INSERT INTO major (major_name) VALUES ('人工智能');
INSERT INTO major (major_name) VALUES ('网络工程');
```

---

## 2. 学生信息表 (student)

```sql
CREATE TABLE student (
    StuCode   VARCHAR(11)  PRIMARY KEY        COMMENT '学号（11位）',
    StuName   VARCHAR(50)  NOT NULL           COMMENT '姓名',
    MajorId   INT                             COMMENT '专业ID，关联 major.id',
    StuAge    INT                             COMMENT '年龄',
    Phone     VARCHAR(20)                     COMMENT '联系电话',
    role      VARCHAR(10)  DEFAULT 'user'     COMMENT '角色：admin/user',
    CONSTRAINT fk_student_major FOREIGN KEY (MajorId) REFERENCES major(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';
```

**说明**: 学生基本信息表，通过 `MajorId` 关联 `major` 表。`StuCode` 长度固定为 11 位（由 `@StringLength(min=11, max=11)` 注解验证），`StuAge` 范围需在 17-25 之间（由 `@NumberRange(min=17, max=25)` 注解验证）。

---

## 3. 登录会话表 (login_session)

```sql
CREATE TABLE login_session (
    token    VARCHAR(64)  PRIMARY KEY  COMMENT '登录令牌',
    StuCode  VARCHAR(11)               COMMENT '学号',
    revoked  INT         DEFAULT 0     COMMENT '是否撤销（0-有效，1-撤销）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录会话表';
```

**说明**: 记录用户登录生成的 token，用于鉴权。

---

## 4. 操作日志表 (operation_log)

```sql
CREATE TABLE operation_log (
    id           INT          AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    operator     VARCHAR(50)  NOT NULL                    COMMENT '操作人（学号）',
    operation    VARCHAR(200) NOT NULL                    COMMENT '操作描述',
    method_name  VARCHAR(100)                             COMMENT '方法名',
    params       TEXT                                      COMMENT '请求参数（JSON格式）',
    result       VARCHAR(20)                              COMMENT '操作结果',
    create_time  DATETIME     NOT NULL                    COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
```

**说明**: 自动记录所有标记了 `@LogOperation` 注解的方法调用。通过 Spring 拦截器和动态代理双重记录：
- **Spring 拦截器**记录 Controller 层的请求（含 HTTP 参数）
- **动态代理**记录 Service 层的调用（含实体对象）

---

## 建表顺序

1. `major`（被 student 引用）
2. `student`（引用 major）
3. `login_session`（独立）
4. `operation_log`（独立）

## 验证数据（测试用）

```sql
-- 新增管理员账号
INSERT INTO student (StuCode, StuName, MajorId, StuAge, Phone, role)
VALUES ('20240010001', '管理员', 1, 25, '13800000001', 'admin');

-- 新增普通学生
INSERT INTO student (StuCode, StuName, MajorId, StuAge, Phone, role)
VALUES ('20240010002', '张三', 1, 20, '13800000002', 'user');
```
