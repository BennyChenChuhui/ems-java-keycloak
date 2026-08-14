# Education Management System 用户说明书

## 1. 系统概述

Education Management System（教育管理系统）是一个基于 **Spring Boot 3.4.5** 和 **Red Hat Build of Keycloak** 构建的 Web 应用程序。系统通过 Keycloak 实现统一身份认证与角色授权，提供学生管理、学科管理和成绩管理等核心功能。

### 1.1 技术栈

| 组件 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.4.5 |
| 安全认证 | Spring Security + OAuth2/OIDC (Keycloak) |
| 模板引擎 | Thymeleaf |
| 数据库 | H2（内存数据库） |
| ORM | Spring Data JPA / Hibernate |
| JDK | Java 17 |
| 容器化 | Red Hat UBI 8 OpenJDK 17 |

### 1.2 系统角色

系统定义了三种角色，每种角色拥有不同的功能权限：

| 角色 | 权限说明 |
|------|----------|
| **admin（系统管理员）** | 创建和管理教师、学生账号；管理学科；查看所有成绩；可访问所有功能 |
| **teacher（教师）** | 查看学生列表和资料；录入和查看学科成绩 |
| **student（学生）** | 查看个人资料和自己的学科成绩 |

---

## 2. 环境准备与部署

### 2.1 前置条件

- JDK 17 或以上版本
- Maven 3.x
- 一个已部署并运行的 Keycloak 服务实例

### 2.2 Keycloak 配置要求

在 Keycloak 中需要完成以下配置：

1. **创建 Realm**：名称为 `education`（可通过环境变量修改）
2. **创建 Client**：
   - Client ID：`education-app`
   - Client Protocol：openid-connect
   - Access Type：confidential
   - Valid Redirect URIs：`http://localhost:8080/*`（或实际部署地址）
   - 记录 Client Secret
3. **创建 Realm Roles**：
   - `admin`
   - `teacher`
   - `student`
4. **创建用户并分配角色**：
   - 至少创建一个拥有 `admin` 角色的管理员用户

### 2.3 配置参数

应用通过 `application.properties` 或环境变量进行配置：

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `KEYCLOAK_BASE_URL` | Keycloak 服务的基础 URL | 内置默认值 |
| `KEYCLOAK_REALM` | Keycloak Realm 名称 | `education` |
| `KEYCLOAK_CLIENT_ID` | OAuth2 Client ID | `education-app` |
| `KEYCLOAK_CLIENT_SECRET` | OAuth2 Client Secret | 内置默认值 |
| `KEYCLOAK_ADMIN_USERNAME` | Keycloak 管理员用户名（用于 Admin API） | `admin` |
| `KEYCLOAK_ADMIN_PASSWORD` | Keycloak 管理员密码（用于 Admin API） | `admin` |
| `APP_BASE_URL` | 应用自身的访问基础 URL | `http://localhost:8080` |

### 2.4 构建与运行

#### 本地运行

```bash
# 编译打包
mvn clean package -DskipTests

# 运行（使用环境变量覆盖配置）
KEYCLOAK_BASE_URL=https://your-keycloak-server \
KEYCLOAK_CLIENT_SECRET=your-client-secret \
java -jar target/com.education.1.0-SNAPSHOT.jar
```

#### Docker 部署

```bash
# 先编译打包
mvn clean package -DskipTests

# 构建 Docker 镜像
docker build -t education-system .

# 运行容器
docker run -p 8080:8080 \
  -e KEYCLOAK_BASE_URL=https://your-keycloak-server \
  -e KEYCLOAK_REALM=education \
  -e KEYCLOAK_CLIENT_ID=education-app \
  -e KEYCLOAK_CLIENT_SECRET=your-client-secret \
  -e KEYCLOAK_ADMIN_USERNAME=admin \
  -e KEYCLOAK_ADMIN_PASSWORD=admin \
  -e APP_BASE_URL=http://localhost:8080 \
  education-system
```

应用启动后默认在 **8080** 端口提供服务。

### 2.5 预置数据

系统启动时会自动初始化以下 8 门学科：

| 学科 | 描述 |
|------|------|
| 语文 | 中国语文课程 |
| 数学 | 数学课程 |
| 英语 | 英语课程 |
| 物理 | 物理课程 |
| 化学 | 化学课程 |
| 生物 | 生物课程 |
| 历史 | 历史课程 |
| 地理 | 地理课程 |

> **注意**：H2 为内存数据库，应用重启后数据将重置。

---

## 3. 系统登录与退出

### 3.1 访问首页

在浏览器中打开 `http://localhost:8080`（或实际部署地址），即可看到系统首页。

首页展示系统简介和三种角色的功能说明。

### 3.2 登录

1. 在首页点击 **"通过 Keycloak 登录"** 按钮
2. 系统将跳转至 Keycloak 登录页面
3. 输入在 Keycloak 中创建的用户名和密码
4. 登录成功后，系统根据用户角色自动跳转至对应的面板：
   - `admin` 角色 → 管理面板（`/admin`）
   - `teacher` 角色 → 教师面板（`/teacher`）
   - `student` 角色 → 学生面板（`/student`）
   - 无特定角色 → 个人信息页（`/protected`）

### 3.3 退出

点击页面右上角的 **"退出登录"** 按钮。系统将同时清除本地会话和 Keycloak 端的登录状态，然后跳转回首页。

---

## 4. 系统管理员操作指南

管理员拥有系统的最高权限，可访问所有功能模块。

### 4.1 管理面板

路径：`/admin`

管理面板展示系统概览统计信息：

- 学生数量
- 教师数量
- 学科数量
- 成绩记录数

面板同时提供快捷入口，可直接跳转到各功能模块。

### 4.2 用户管理

#### 4.2.1 查看用户列表

路径：`/admin/users`

- 页面顶部提供 **"学生"** 和 **"教师"** 两个标签页，用于切换查看不同角色的用户
- 用户列表显示：用户名、姓、名、邮箱
- 点击 **"查看详情"** 可跳转至该用户的详情页面

#### 4.2.2 创建用户

路径：`/admin/users/create`

1. 点击用户管理页面的 **"+ 创建用户"** 按钮
2. 填写以下信息：
   - **角色**（必填）：选择"学生"或"教师"
   - **用户名**（必填）：在 Keycloak 中唯一
   - **姓**（必填）
   - **名**（必填）
   - **邮箱**（必填）
   - **密码**（必填）：至少 6 位
3. 点击 **"创建用户"** 提交

系统将在 Keycloak 中创建该用户并分配对应角色。创建成功后自动跳转至该角色的用户列表。

> **注意**：如果用户名已存在，系统将提示"用户名已存在"。

### 4.3 学科管理

路径：`/admin/subjects`

#### 查看学科列表

页面以表格形式展示所有学科，包含 ID、学科名称和描述。

#### 添加学科

1. 在页面底部的"添加学科"表单中填写：
   - **学科名称**（必填）
   - **描述**（选填）
2. 点击 **"添加"** 按钮

> **注意**：学科名称不能重复，否则系统将提示错误。

### 4.4 成绩查看

路径：`/admin/grades`

以表格形式展示系统中所有成绩记录，包含：

| 列名 | 说明 |
|------|------|
| 学生 | 学生用户名 |
| 学科 | 学科名称 |
| 分数 | 分数值（颜色区分：绿色 >= 80，黄色 >= 60，红色 < 60） |
| 录入教师 | 录入该成绩的教师用户名 |
| 录入时间 | 成绩录入的时间戳 |

### 4.5 录入成绩

管理员同时拥有教师权限，可以通过管理面板的 **"录入成绩"** 快捷入口，或直接访问教师的成绩录入页面（`/teacher/scores/create`）为学生录入成绩。

---

## 5. 教师操作指南

### 5.1 教师面板

路径：`/teacher`

教师面板展示：

- 学生数量
- 学科数量
- 快捷操作入口：**"查看学生"** 和 **"录入成绩"**

如果教师同时拥有 `admin` 角色，导航栏中将额外显示 **"管理面板"** 入口。

### 5.2 查看学生列表

路径：`/teacher/students`

以表格形式展示所有学生信息：用户名、姓、名、邮箱。

每行提供两个操作按钮：

- **"查看详情"**：查看该学生的详细资料和成绩
- **"录入成绩"**：直接为该学生录入成绩（自动预选学生）

### 5.3 查看学生详情

路径：`/teacher/students/{studentId}`

页面分为两部分：

**个人资料区域**：显示学生的用户名、姓名和邮箱。

**学科成绩区域**：以表格形式展示该学生的所有成绩记录，包含学科、分数、录入教师和录入时间。页面右上角提供 **"+ 录入成绩"** 按钮。

### 5.4 录入成绩

路径：`/teacher/scores/create`

1. 从下拉列表中选择 **学生**（如果从学生详情页跳转，学生将自动预选）
2. 从下拉列表中选择 **学科**
3. 输入 **分数**（0-100，支持 0.5 的步长）
4. 点击 **"提交成绩"**

成绩录入成功后，系统自动跳转至该学生的详情页面。系统会自动记录录入教师和录入时间。

---

## 6. 学生操作指南

### 6.1 学生面板

路径：`/student`

学生面板提供以下信息：

**个人资料**：

- 用户名
- 姓名
- 邮箱

**学科成绩**：

以表格形式展示该学生的所有成绩记录：

| 列名 | 说明 |
|------|------|
| 学科 | 学科名称 |
| 分数 | 分数值（颜色区分：绿色 >= 80，黄色 >= 60，红色 < 60） |
| 录入教师 | 录入该成绩的教师用户名 |
| 录入时间 | 成绩录入的时间戳 |

学生只能查看自己的成绩，无法修改或查看其他学生的信息。

---

## 7. 页面路由总览

| 路径 | 访问权限 | 功能说明 |
|------|----------|----------|
| `/` 或 `/home` | 所有人（含未登录） | 系统首页 |
| `/dashboard` | 已认证用户 | 角色路由分发（自动跳转至对应面板） |
| `/protected` | 已认证用户 | 个人信息页（含 ID Token 展示） |
| `/admin` | admin | 管理面板（概览统计） |
| `/admin/users` | admin | 用户管理列表 |
| `/admin/users/create` | admin | 创建用户表单 |
| `/admin/subjects` | admin | 学科管理 |
| `/admin/grades` | admin | 所有成绩记录 |
| `/teacher` | admin, teacher | 教师面板 |
| `/teacher/students` | admin, teacher | 学生列表 |
| `/teacher/students/{id}` | admin, teacher | 学生详情与成绩 |
| `/teacher/scores/create` | admin, teacher | 录入成绩表单 |
| `/student` | admin, teacher, student | 学生个人面板（查看自己的成绩） |
| `/h2-console` | 所有人（含未登录） | H2 数据库控制台 |

---

## 8. H2 数据库控制台

系统内置 H2 数据库管理控制台，用于开发调试。

- 访问地址：`/h2-console`
- JDBC URL：`jdbc:h2:mem:educationdb`
- 用户名：`sa`
- 密码：（空）

> **注意**：H2 控制台仅应在开发环境中使用，生产环境应禁用。

---

## 9. 数据模型

### 9.1 Subject（学科）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long（自增） | 主键 |
| name | String（唯一） | 学科名称 |
| description | String | 学科描述 |

### 9.2 Grade（成绩）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long（自增） | 主键 |
| student_keycloak_id | String | 学生在 Keycloak 中的 ID |
| subject_id | Long（外键） | 关联的学科 ID |
| score | Double | 分数（0-100） |
| teacher_keycloak_id | String | 录入教师在 Keycloak 中的 ID |
| created_at | LocalDateTime | 创建时间（自动生成） |

> 用户数据（用户名、姓名、邮箱等）存储在 Keycloak 中，系统通过 Keycloak Admin API 实时查询。

---

## 10. 常见问题

### Q1: 登录后页面跳转异常？

确认 Keycloak 中该用户已正确分配角色（`admin`、`teacher` 或 `student`）。未分配特定角色的用户将跳转至 `/protected` 个人信息页。

### Q2: 创建用户失败？

- 确认 `KEYCLOAK_ADMIN_USERNAME` 和 `KEYCLOAK_ADMIN_PASSWORD` 配置正确，且该管理员账号拥有 Keycloak master realm 的管理权限
- 确认用户名未重复

### Q3: 应用启动后无法连接 Keycloak？

- 检查 `KEYCLOAK_BASE_URL` 是否正确指向 Keycloak 服务
- 确认 Keycloak 服务正在运行
- 如果 Keycloak 使用 HTTPS 自签名证书，应用已内置证书信任配置，无需额外操作

### Q4: 重启后数据丢失？

系统使用 H2 内存数据库，重启后学科数据会通过 `data.sql` 自动重建，但成绩记录会丢失。用户数据存储在 Keycloak 中不受影响。如需持久化存储，请替换为 MySQL/PostgreSQL 等外部数据库。

### Q5: 分数显示的颜色含义？

- **绿色**：分数 >= 80（优秀）
- **黄色**：分数 >= 60 且 < 80（及格）
- **红色**：分数 < 60（不及格）
