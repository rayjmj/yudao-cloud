# 芋道后端（Spring Boot 微服务）

基于 **Spring Boot 3.5 + Spring Cloud + MyBatis Plus** 的企业级 Java 后端，采用微服务架构。提供系统管理、BPM 审批工作流、考勤、IM 即时通讯、会议、云盘、CRM、ERP、AI 大模型等完整企业办公能力。

---

## 项目概况

| 指标 | 数值 |
|------|------|
| Java 源码文件数 | ~2,461 个 |
| 代码行数 | ~173,000 行 |
| 微服务模块数 | 7 个业务模块 + 1 网关 + 1 框架层 |
| Java 版本 | 17+（运行环境推荐 21） |
| Spring Boot | 3.5.4 |
| 版本 | 2025.10-SNAPSHOT |
| Admin API 接口数 | ~170 个 Controller |

---

## 技术栈

| 分类 | 技术 |
|------|------|
| **基础框架** | Spring Boot 3.5、Spring Cloud |
| **ORM** | MyBatis Plus |
| **数据库** | MySQL |
| **缓存** | Redis（Redisson） |
| **消息队列** | 支持 RocketMQ / RabbitMQ / Kafka |
| **定时任务** | Quartz |
| **网关** | Spring Cloud Gateway |
| **注册/配置中心** | Nacos |
| **RPC** | Spring Cloud OpenFeign |
| **安全** | Spring Security + OAuth2 |
| **API 文档** | Swagger / Knife4j |
| **监控** | Spring Boot Actuator、SkyWalking |
| **容器化** | Docker、Docker Compose |
| **工作流** | Flowable（BPM 引擎） |
| **对象存储** | S3 协议（MinIO / 阿里云 OSS / 七牛等） |
| **音视频** | LiveKit Server（会议/通话） |
| **IM** | RocketChat（即时通讯） |
| **AI** | 多模型适配（OpenAI / Claude / 通义千问 / 文心一言等） |
| **BI** | DataEase 嵌入式集成 |
| **Excel** | EasyExcel 导入导出 |

---

## 微服务模块

```
yudao-cloud/
├── yudao-server/               # 主启动服务（单体模式：所有模块合并启动）
├── yudao-gateway/              # Spring Cloud Gateway 网关
├── yudao-framework/            # 通用框架层（starter 组件）
├── yudao-dependencies/         # BOM 依赖版本管理
├── yudao-module-system/        # 系统管理模块
├── yudao-module-infra/         # 基础设施模块
├── yudao-module-bpm/           # BPM 审批 + 考勤 + 汇报 + 云盘 + 会议
├── yudao-module-ai/            # AI 大模型模块
├── yudao-module-crm/           # CRM 客户关系管理
├── yudao-module-erp/           # ERP 进销存
├── yudao-module-report/        # 数据报表模块
├── sql/                        # 数据库初始化脚本
├── script/                     # 部署脚本
│   └── docker/                 #   Docker Compose 编排
└── docs/                       # 文档
```

---

## 各模块功能明细

### yudao-module-system（系统管理）

| 功能 | 说明 |
|------|------|
| 用户管理 | 账号 CRUD、密码重置、头像 |
| 角色管理 | 角色权限、数据权限 |
| 菜单管理 | 菜单树、按钮权限 |
| 部门管理 | 组织架构树 |
| 岗位管理 | 职位维护 |
| 字典管理 | 字典类型与数据 |
| 租户管理 | 多租户、租户套餐 |
| 通知公告 | 系统通知 |
| 站内信 | 消息通知、模板 |
| 邮件管理 | 邮件账号、模板、发送 |
| 短信管理 | 短信渠道、模板、发送 |
| OAuth2 | 客户端管理、Token |
| 社交登录 | 微信/钉钉等第三方登录 |
| 操作日志 | 操作审计 |
| 登录日志 | 登录审计 |
| 区域管理 | 省市区数据 |
| 用户协议 | 协议与隐私政策 |
| IM 通讯 | RocketChat 集成（账号同步、消息转发） |
| 音视频通话 | LiveKit Token 签发、通话记录 |
| 群组通话 | 群组音视频通话管理 |
| 推送通知 | 设备 Push Token 管理、推送偏好 |
| 语音识别 | 语音转文字 |
| DataEase | BI 报表集成（嵌入、同步、权限） |

### yudao-module-bpm（BPM 审批 + 业务扩展）

| 功能 | 说明 |
|------|------|
| 流程模型 | Flowable BPMN 流程定义 |
| 流程表单 | 动态表单 |
| 流程分类 | 审批分组 |
| 流程实例 | 发起、审批、撤回、抄送 |
| 任务管理 | 待办、已办、转办、委派、加签 |
| 流程表达式 | 条件表达式 |
| 流程监听器 | 事件监听 |
| 用户组 | 审批人组 |
| **考勤管理** | 考勤组、排班、班次、打卡、定位、考勤机、防作弊、补卡、日报、统计 |
| **工作汇报** | 日报/周报/月报、汇报模板、评论、统计 |
| **云盘** | 文件管理、文件夹、分享、权限控制 |
| **会议管理** | 会议室预订、在线会议（LiveKit） |
| **公告/新闻** | 企业公告、新闻发布 |

### yudao-module-ai（AI 大模型）

| 功能 | 说明 |
|------|------|
| AI 对话 | 多模型对话、会话管理、角色扮演 |
| AI 绘图 | 文生图 |
| AI 知识库 | 文档管理、分段、向量检索 |
| AI 思维导图 | 生成思维导图 |
| AI 写作 | 辅助写作 |
| AI 音乐 | 生成音乐 |
| AI 工作流 | 工作流编排 |
| 模型管理 | API Key 管理、多模型适配 |
| AI 工具 | 工具调用 |

### yudao-module-crm（CRM）

线索、客户、联系人、商机、合同、回款、产品、数据统计。

### yudao-module-erp（ERP）

采购（订单/入库/退货）、销售（订单/出库/退货）、库存（入库/出库/调拨/盘点）、产品、财务（收付款/账户）。

### yudao-module-infra（基础设施）

代码生成、配置管理、文件存储、定时任务、API 日志、数据源管理、Redis 监控。

### yudao-module-report（数据报表）

积木报表（JimuReport）、GoView 大屏集成。

---

## 框架层（yudao-framework）

提供可复用的 Spring Boot Starter 组件：

| Starter | 说明 |
|---------|------|
| `yudao-common` | 公共工具、基础类 |
| `yudao-spring-boot-starter-web` | Web 配置、全局异常处理 |
| `yudao-spring-boot-starter-security` | 安全认证（JWT + OAuth2） |
| `yudao-spring-boot-starter-mybatis` | MyBatis Plus 配置、多租户拦截器 |
| `yudao-spring-boot-starter-redis` | Redis 配置、分布式锁 |
| `yudao-spring-boot-starter-mq` | 消息队列（RocketMQ / RabbitMQ / Kafka） |
| `yudao-spring-boot-starter-job` | 定时任务（Quartz） |
| `yudao-spring-boot-starter-excel` | EasyExcel 导入导出 |
| `yudao-spring-boot-starter-rpc` | Feign RPC 调用 |
| `yudao-spring-boot-starter-biz-tenant` | 多租户 |
| `yudao-spring-boot-starter-biz-data-permission` | 数据权限 |
| `yudao-spring-boot-starter-biz-ip` | IP 地域解析 |
| `yudao-spring-boot-starter-protection` | 限流、幂等、分布式锁 |
| `yudao-spring-boot-starter-monitor` | 监控（Actuator） |
| `yudao-spring-boot-starter-websocket` | WebSocket |
| `yudao-spring-boot-starter-env` | 多环境配置 |

---

## 环境要求

- **JDK** 17+（推荐 21）
- **Maven** 3.8+
- **MySQL** 8.0+
- **Redis** 6+
- **Nacos** 2.x（微服务模式需要，单体模式可选）

---

## 快速开始

### 单体模式（推荐开发环境使用）

```bash
# 1. 导入数据库
#    创建数据库，执行 sql/mysql/ruoyi-vue-pro.sql
#    其他模块按需执行：bpm_tables.sql、attendance.sql、meeting_room.sql 等

# 2. 修改配置
#    编辑 yudao-server/src/main/resources/application-local.yaml
#    配置 MySQL、Redis 连接信息

# 3. 编译打包
mvn clean package -Dmaven.test.skip=true

# 4. 启动服务
java -jar yudao-server/target/yudao-server.jar

# 服务默认端口：48080
# API 文档：http://localhost:48080/doc.html
```

### 微服务模式

需要先部署 Nacos 注册/配置中心，然后分别启动各模块：

```bash
# 1. 启动 Gateway
cd yudao-gateway && mvn spring-boot:run

# 2. 启动各业务模块
cd yudao-module-system/yudao-module-system-server && mvn spring-boot:run
cd yudao-module-bpm/yudao-module-bpm-server && mvn spring-boot:run
# ... 其他模块类似
```

---

## Docker 部署

```bash
# 构建镜像
cd yudao-server
mvn clean package -Dmaven.test.skip=true
docker build -t yudao-server .

# Docker Compose 启动（微服务模式）
cd script/docker
docker-compose up -d
```

Dockerfile 基于 `eclipse-temurin:21-jre`，暴露端口 `48080`。

---

## 数据库脚本

`sql/mysql/` 目录下提供初始化脚本：

| 脚本 | 说明 |
|------|------|
| `ruoyi-vue-pro.sql` | 核心表（系统管理、基础设施） |
| `bpm_tables.sql` | BPM 审批工作流表 |
| `attendance.sql` | 考勤表 |
| `meeting_room.sql` | 会议室预订表 |
| `meeting_online_menu.sql` | 在线会议菜单 |
| `hr_announcement_news.sql` | 公告/新闻表 |
| `system_agreement.sql` | 用户协议表 |
| `crm-*.sql` | CRM 表 |
| `erp-*.sql` | ERP 表 |
| `report.sql` | 报表表 |
| `quartz.sql` | Quartz 定时任务表 |

---

## API 接口

- **接口前缀**：`/admin-api`
- **认证方式**：JWT Token（Bearer）
- **多租户**：请求头 `tenant-id`
- **API 文档**：启动后访问 `http://localhost:48080/doc.html`（Knife4j）
- **登录接口**：`POST /admin-api/system/auth/login`

---

## 项目结构（模块内部）

每个业务模块遵循统一结构：

```
yudao-module-xxx/
├── yudao-module-xxx-api/       # API 层（对外暴露的接口、DTO、枚举）
│   └── src/main/java/
│       └── cn/iocoder/yudao/module/xxx/
│           ├── api/            #   RPC 接口定义
│           └── enums/          #   枚举常量
└── yudao-module-xxx-server/    # 服务层（业务实现）
    └── src/main/java/
        └── cn/iocoder/yudao/module/xxx/
            ├── controller/     #   REST 控制器
            │   ├── admin/      #     管理端接口
            │   └── app/        #     用户端接口
            ├── service/        #   业务逻辑
            ├── dal/            #   数据访问层（Mapper + DO）
            ├── convert/        #   对象转换（MapStruct）
            └── framework/      #   模块内框架配置
```

---

## 参考文档

- [Spring Boot 文档](https://docs.spring.io/spring-boot/)
- [MyBatis Plus](https://baomidou.com/)
- [Flowable](https://www.flowable.com/open-source)
- [yudao-cloud 原始仓库](https://github.com/YunaiV/ruoyi-vue-pro)
