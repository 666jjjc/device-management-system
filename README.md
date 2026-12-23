# 设备管理系统（Device Management System）

> Spring Boot 4.1 + Spring AI 2.0 + MyBatis-Plus + MySQL 8 + Redis + MinIO + Vue 3 + Element Plus
> 基于「学院—专业—班级」三级组织的设备统一管理平台，包含 AI 设备助手与按钮级权限控制。

个人项目。建议仓库名：`device-management-system`。

---

## 一、项目简介

系统以「班级」为设备归属的最小单位，统一管理各学院、专业、班级下属的**机房设备、教室设备、宿舍设备**，主要能力包括：

- 组织架构：学院 → 专业 → 班级 三级部门树（`sys_dept.dept_type` 1/2/3）
- 权限体系：用户与角色多对多、角色与权限多对多，权限分**模块 / 目录 / 按钮**三级，前端通过 `v-perm` 指令做按钮级控制
- 数据权限：角色的 `data_scope` 分为全部 / 本部门及以下 / 本部门 / 仅本人，查询设备与维修工单时自动按范围过滤
- 设备台账：统一编号、分类、归属班级、使用场所（机房 / 教室 / 宿舍）、状态、图片（MinIO）、富文本详情，支持多条件筛选、分页与导出 CSV
- 维修工单：待处理 → 维修中 → 已完成，工单完成后自动把设备状态恢复为在用
- 数据看板：首页统计卡片 + ECharts 图表（设备状态分布、分类占比、学院设备数量、维修趋势等）
- AI 设备助手：通过 Spring AI 以 OpenAI 兼容协议接入 DeepSeek，使用工具调用（Tool Calling）实时查询数据库中的真实设备数据，多轮会话保存在 Redis
- 操作审计：`@OperLog` 注解 + AOP 切面记录操作日志到 `sys_oper_log`
- 登录认证：JWT 登录凭证，退出登录后写入 Redis 黑名单；密码使用 BCrypt 加密存储

---

## 二、技术栈

| 层次 | 技术 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot | 4.1.0 |
| AI | Spring AI BOM + `spring-ai-starter-model-openai` | 2.0.1 |
| 大模型 | DeepSeek `deepseek-chat`（OpenAI 兼容） | `https://api.deepseek.com` |
| ORM | MyBatis-Plus Boot4 starter + jsqlparser | 3.5.18 |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis（Lettuce） | 未启动时自动降级 |
| 对象存储 | MinIO Java SDK | 8.5.17 |
| 认证 | jjwt | 0.12.6 |
| 密码 | spring-security-crypto（仅 BCrypt） | - |
| AOP | aspectjweaver | 1.9.24 |
| JDK | JDK | 21 |
| 前端 | Vue 3 / Element Plus / ECharts / Pinia / Vite | 3.5 / 2.9 / 5.6 / 2.3 / 6 |
| 富文本 | wangEditor for Vue | 5.1 |

---

## 三、目录结构

```
device-management-system/
├── backend/                  # Spring Boot 后端（Maven 工程）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/dms/device/
│       │   ├── DeviceManagementApplication.java
│       │   ├── common/       # Result、BusinessException、全局异常、操作日志注解与切面
│       │   ├── config/       # MyBatis-Plus、Web、MinIO、Bean
│       │   ├── controller/   # REST 控制器
│       │   ├── dto/ vo/      # 入参 / 出参对象
│       │   ├── entity/       # 数据表实体
│       │   ├── mapper/       # MyBatis-Plus Mapper（含统计 SQL）
│       │   ├── security/     # JWT、登录拦截器、@RequirePerm、权限切面、用户上下文
│       │   ├── service/      # 业务服务
│       │   └── ai/DeviceTools.java   # 提供给大模型调用的设备查询工具
│       └── resources/application.yml
├── frontend/                 # Vue 3 + Element Plus
│   ├── package.json  vite.config.js  index.html
│   └── src/
│       ├── api/              # auth/system/device/dashboard/ai/file/log
│       ├── components/       # EChart、ImageUpload、RichEditor
│       ├── layout/           # 侧栏 + 面包屑 + 用户下拉
│       ├── router/ store/ styles/ utils/
│       └── views/            # login、dashboard、device、system、ai、monitor、profile
├── docs/                     # 需求、设计、数据库、接口、部署、测试等文档
├── sql/init.sql              # 建库建表 + 演示数据（可重复执行）
├── deploy/                   # Windows 启动脚本
└── README.md
```

---

## 四、本地启动

### 1. 准备配置

后端配置位于 `backend/src/main/resources/application.yml`，密码和密钥均使用环境变量或占位符，启动前请按本机情况设置：

| 环境变量 | 说明 |
| --- | --- |
| `DB_PASSWORD` | MySQL 密码，未设置时使用占位值 `YOUR_DB_PASSWORD`，需要改成真实密码 |
| `DEEPSEEK_API_KEY` | DeepSeek API Key，不配置时系统可正常运行，AI 助手会提示尚未配置 |
| `JWT_SECRET` | JWT 签名密钥，至少 32 字节，生产环境务必替换 |
| `MINIO_ENDPOINT` / `MINIO_PUBLIC_URL` | MinIO 地址，默认 `http://127.0.0.1:9000` |
| `MINIO_ACCESS_KEY` / `MINIO_SECRET_KEY` | MinIO 访问凭据 |

也可以直接修改 `application.yml` 中的默认值，但不要把真实密码和 Key 提交到仓库。

### 2. 初始化数据库

```bash
mysql -h127.0.0.1 -P3306 -uroot -p --default-character-set=utf8mb4 < sql/init.sql
```

`init.sql` 会删除并重建 `device_management` 库中的相关表，可重复执行，但会清空已有数据。
如果希望使用独立账号，可先执行 `deploy/mysql-init-user.sql`（把其中的 `YOUR_DB_PASSWORD` 换成自己的密码），再把 `application.yml` 的 `username` 改为 `dms`。

### 3. Redis（可选）

默认 `127.0.0.1:6379`。未启动时，Token 黑名单、在线状态、AI 会话历史会自动降级，不影响主流程。

### 4. MinIO（可选，用于头像与设备图片）

首次上传时后端会自动创建存储桶并设置公开只读策略。MinIO 未启动时系统仍可正常使用，只有上传会提示失败。

### 5. 启动后端

```bash
cd backend
mvn clean package -DskipTests
java -jar target/device-management-system.jar
# 或：mvn spring-boot:run
```

### 6. 启动前端

```bash
cd frontend
npm install
npm run dev        # http://localhost:5173 ，/api 代理到 8080
npm run build      # 产物在 dist/
```

---

## 五、演示账号（密码均为 `123456`）

| 账号 | 姓名 | 角色 | 数据范围 |
| --- | --- | --- | --- |
| `admin` | 系统管理员 | 超级管理员 | 全部（权限含 `*:*:*`） |
| `device` | 张伟 | 设备管理员 | 本部门及以下 |
| `college` | 李娜 | 学院管理员 | 本部门及以下 |
| `teacher` | 王强 | 教师 | 本部门 |
| `student` | 刘洋 | 学生 | 本部门 |
| `student2` | 陈晨 | 学生 | 本部门 |

---

## 六、文档索引（docs/）

| 文档 | 内容 |
| --- | --- |
| 01-需求规格说明书.md | 干系人、功能 / 非功能需求、用例 |
| 02-概要设计说明书.md | 架构、模块划分、权限与数据权限设计 |
| 03-详细设计说明书.md | 关键类、AOP 切面、AI 工具调用、前端组件 |
| 04-数据库设计说明书.md | 表结构、E-R 图、索引与初始化数据 |
| 05-接口文档.md | REST 接口、参数、返回示例、错误码 |
| 06-部署运维手册.md | 环境准备、启动、MinIO / Redis / AI 配置 |
| 07-测试报告.md | 测试范围、用例与结果 |
| 08-用户操作手册.md | 各角色操作路径与界面说明 |
| 09-项目计划与里程碑.md | 任务分解、里程碑与风险管理 |
