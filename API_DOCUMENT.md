# 学生基本信息管理系统 — API 接口文档

> 后端基础路径：`http://localhost:8084`

---

## 目录

1. [通用说明](#1-通用说明)
2. [认证接口](#2-认证接口)
3. [学生管理接口](#3-学生管理接口)
4. [专业管理接口](#4-专业管理接口)
5. [操作日志接口](#5-操作日志接口)
6. [附录：数据模型](#6-附录数据模型)

---

## 1. 通用说明

### 1.1 请求 / 响应格式

所有接口均使用 **JSON** 格式通信。

### 1.2 通用响应结构

```json
{
  "success": true,
  "message": "操作成功",
  "data": { ... }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| `success` | boolean | `true` 成功 / `false` 失败 |
| `message` | string | 提示信息 |
| `data` | object / array / null | 业务数据 |

### 1.3 鉴权方式

- **登录接口** 不需要 token
- 其他接口需要在 **请求头** 中携带 `X-Token`：
  ```
  X-Token: <登录时获取的token值>
  ```
- Token 来源于 `POST /rest/my/login` 的返回值
- 部分敏感操作（增/删/改）需要 **admin 角色** 权限

### 1.4 角色说明

| 角色 | 说明 |
|------|------|
| `user` | 普通用户，可查询 |
| `admin` | 管理员，可增删改查全部功能 |

新增学生时默认角色为 `user`，需要管理员账号可以在数据库中直接设置为 `admin`。

---

## 2. 认证接口

### 2.1 登录

登录成功后获取 `token`，后续请求需在 Header 中携带。

**请求**

```
POST /rest/my/login
Content-Type: application/json

{
  "stuCode": "20240010001",
  "stuName": "管理员"
}
```

**成功响应**

```json
{
  "success": true,
  "message": "登录成功",
  "data": {
    "token": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "student": {
      "stuCode": "20240010001",
      "stuName": "管理员",
      "majorId": 1,
      "majorName": "计算机科学与技术",
      "stuAge": 25,
      "phone": "13800000001",
      "role": "admin"
    }
  }
}
```

**失败响应**

```json
{
  "success": false,
  "message": "学号或姓名错误",
  "data": null
}
```

**前端需要保存的内容**

| 字段 | 说明 |
|------|------|
| `data.token` | 后续请求的鉴权凭证 |
| `data.student.role` | 当前用户角色，决定界面权限 |

---

## 3. 学生管理接口

### 3.1 查询学生列表（模糊搜索）

**请求**

```
GET /rest/my/getStudents?name=张
```

| 参数 | 位置 | 必填 | 说明 |
|------|------|------|------|
| `name` | Query | 否 | 按姓名模糊搜索（不传则查全部） |

**响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": [
    {
      "stuCode": "20240010001",
      "stuName": "管理员",
      "majorId": 1,
      "majorName": "计算机科学与技术",
      "stuAge": 25,
      "phone": "13800000001",
      "role": "admin"
    },
    {
      "stuCode": "20240010002",
      "stuName": "张三",
      "majorId": 1,
      "majorName": "计算机科学与技术",
      "stuAge": 20,
      "phone": "13800000002",
      "role": "user"
    }
  ]
}
```

> 此接口**不需要** token，适合未登录状态的查询。

### 3.2 条件查询学生（需登录）

**请求**

```
GET /rest/my/students?code=20240010001&name=张
X-Token: <token值>
```

| 参数 | 位置 | 必填 | 说明 |
|------|------|------|------|
| `code` | Query | 否 | 精确学号 |
| `name` | Query | 否 | 模糊姓名 |
| `X-Token` | Header | 是 | 登录凭证 |

> `code` 和 `name` 可同时传，也可只传其中一个。

**响应** 同 3.1。

### 3.3 查看学生详情

**请求**

```
GET /rest/my/students/20240010001
X-Token: <token值>
```

**响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": {
    "stuCode": "20240010001",
    "stuName": "管理员",
    "majorId": 1,
    "majorName": "计算机科学与技术",
    "stuAge": 25,
    "phone": "13800000001",
    "role": "admin"
  }
}
```

### 3.4 新增学生（需 admin 权限）

**请求**

```
POST /rest/my/addStudent
X-Token: <admin的token值>
Content-Type: application/json

{
  "stuCode": "20240010003",
  "stuName": "李四",
  "majorId": 2,
  "stuAge": 19,
  "phone": "13800000003"
}
```

| 字段 | 类型 | 必填 | 约束 |
|------|------|------|------|
| `stuCode` | string | 是 | 长度必须为 **11 位** |
| `stuName` | string | 是 | |
| `majorId` | int | 否 | 对应 `major` 表的 id |
| `stuAge` | int | 否 | 范围 **17 ~ 25** |
| `phone` | string | 否 | |

**成功响应**

```json
{
  "success": true,
  "message": "新增成功",
  "data": null
}
```

**常见失败原因**

| 错误消息 | 说明 |
|----------|------|
| `学号必须为11位` | stuCode 不是正好 11 个字符 |
| `年龄必须在17-25之间` | stuAge 超出范围 |
| `学号已存在: xxx` | 学号重复 |
| `权限不足` | 当前用户不是 admin 角色 |

### 3.5 修改学生信息（需 admin 权限）

**请求**

```
PUT /rest/my/students/20240010003
X-Token: <admin的token值>
Content-Type: application/json

{
  "stuName": "李四改",
  "majorId": 3,
  "stuAge": 20,
  "phone": "13800000099"
}
```

> URL 中的 `{stuCode}` 为要修改的学生学号，**不能修改学号本身**。

**响应**

```json
{
  "success": true,
  "message": "修改成功",
  "data": null
}
```

### 3.6 删除学生（需 admin 权限）

**请求**

```
DELETE /rest/my/students/20240010003
X-Token: <admin的token值>
```

**响应**

```json
{
  "success": true,
  "message": "删除成功",
  "data": null
}
```

---

## 4. 专业管理接口

### 4.1 查询所有专业

**请求**

```
GET /rest/majors
```

> 此接口不需要 token。

**响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": [
    { "id": 1, "majorName": "计算机科学与技术" },
    { "id": 2, "majorName": "软件工程" },
    { "id": 3, "majorName": "数据科学与大数据技术" },
    { "id": 4, "majorName": "人工智能" },
    { "id": 5, "majorName": "网络工程" }
  ]
}
```

### 4.2 查询专业详情

**请求**

```
GET /rest/majors/1
```

**响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": { "id": 1, "majorName": "计算机科学与技术" }
}
```

### 4.3 新增专业（需 admin）

**请求**

```
POST /rest/majors
X-Token: <admin的token值>
Content-Type: application/json

{
  "majorName": "物联网工程"
}
```

### 4.4 修改专业（需 admin）

**请求**

```
PUT /rest/majors/1
X-Token: <admin的token值>
Content-Type: application/json

{
  "majorName": "计算机科学"
}
```

### 4.5 删除专业（需 admin）

**请求**

```
DELETE /rest/majors/1
X-Token: <admin的token值>
```

---

## 5. 操作日志接口

### 5.1 查询操作日志（需 admin）

**请求**

```
GET /rest/logs
X-Token: <admin的token值>
```

**响应**

```json
{
  "success": true,
  "message": "查询成功",
  "data": [
    {
      "id": 1,
      "operator": "20240010001",
      "operation": "新增学生",
      "methodName": "MyRestController.addStudent",
      "params": "{\"stuCode\":\"20240010003\",...}",
      "result": "成功",
      "createTime": "2026-05-25T14:30:00"
    }
  ]
}
```

> `params` 字段为 JSON 字符串格式的请求参数，展示时可直接 `JSON.parse()`。

---

## 6. 附录：数据模型

### 6.1 学生对象 Student

```json
{
  "stuCode": "string (11位)",
  "stuName": "string",
  "majorId": "int | null",
  "majorName": "string (只读，联表查询填充)",
  "stuAge": "int (17~25)",
  "phone": "string",
  "role": "string (user | admin)"
}
```

### 6.2 专业对象 Major

```json
{
  "id": "int",
  "majorName": "string"
}
```

### 6.3 登录请求 LoginRequest

```json
{
  "stuCode": "string",
  "stuName": "string"
}
```

### 6.4 登录响应 LoginResponse

```json
{
  "token": "string (UUID)",
  "student": { "... Student 对象 ..." }
}
```

### 6.5 操作日志 OperationLog

```json
{
  "id": "int",
  "operator": "string (学号)",
  "operation": "string (操作描述)",
  "methodName": "string (控制器方法)",
  "params": "string (JSON 字符串)",
  "result": "string (成功/失败:错误信息)",
  "createTime": "string (ISO 日期时间)"
}
```

---

## 接口速查表

| 方法 | URL | 需登录 | 需 admin | 说明 |
|------|-----|--------|----------|------|
| `POST` | `/rest/my/login` | ✗ | ✗ | 登录获取 token |
| `GET` | `/rest/my/getStudents` | ✗ | ✗ | 模糊搜索学生 |
| `GET` | `/rest/my/students` | ✓ | ✗ | 条件查询学生 |
| `GET` | `/rest/my/students/{code}` | ✓ | ✗ | 学生详情 |
| `POST` | `/rest/my/addStudent` | ✓ | ✓ | 新增学生 |
| `PUT` | `/rest/my/students/{code}` | ✓ | ✓ | 修改学生 |
| `DELETE` | `/rest/my/students/{code}` | ✓ | ✓ | 删除学生 |
| `GET` | `/rest/majors` | ✗ | ✗ | 全部专业 |
| `GET` | `/rest/majors/{id}` | ✗ | ✗ | 专业详情 |
| `POST` | `/rest/majors` | ✓ | ✓ | 新增专业 |
| `PUT` | `/rest/majors/{id}` | ✓ | ✓ | 修改专业 |
| `DELETE` | `/rest/majors/{id}` | ✓ | ✓ | 删除专业 |
| `GET` | `/rest/logs` | ✓ | ✓ | 操作日志 |
