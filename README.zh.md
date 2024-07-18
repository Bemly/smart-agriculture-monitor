# 智慧农业监控平台

[English](README.md) | [简体中文](README.zh.md)

前后端分离的智慧农业监控项目，前端基于 Vue 2，后端基于 Java 8 / Spring Boot，并使用 MySQL、Redis、RabbitMQ、MQTT、Flyway 和 Docker Compose。

数字孪生采用 Three.js 程序化温室场景，并读取现有设备链路中的实时遥测数据，不依赖私有 ThingJS 云端场景或内置第三方凭据。

## 已实现功能

- 响应式监控首页与登录认证流程
- Three.js 数字孪生温室与可交互传感器标记
- 设备开关控制及遥测回传驱动的顶棚开闭动画
- 脱敏后的 NodeMCU / ESP8266 Lua 固件示例及 MQTT、JSON 协议文档
- 用户、角色、菜单和权限管理
- 租户注册、审核、通过/驳回和租户列表
- JWT 认证与服务端角色、接口权限校验
- Redis 限流及菜单、权限原子操作
- RabbitMQ 消息投递与 MQTT 设备连接
- 版本化 MySQL 表结构和合成演示数据
- Docker Compose 本地部署与 GitHub Actions 检查

产品、设备、物理模型、行政区域和行业管理尚未形成完整功能，对应导航已通过数据库迁移隐藏，待接口和页面补齐后再发布。

## 运行截图

| 模块 | 运行截图 |
| --- | --- |
| **系统首页** — 监控概览、账号状态和按权限展示的快捷入口 | <img src="docs/images/dashboard.webp" width="560" alt="系统首页" /> |
| **数字孪生** — Three.js 交互温室、传感器选择和顶棚控制 | <img src="docs/images/digital-twin.webp" width="560" alt="数字孪生" /> |
| **租户审核** — 待审核租户、审核状态以及通过/驳回操作 | <img src="docs/images/tenant-audit.webp" width="560" alt="租户审核" /> |
| **菜单管理** — 已发布导航、路由索引和权限值 | <img src="docs/images/menu-management.webp" width="560" alt="菜单管理" /> |
| **用户管理** — 账号列表、搜索、状态以及编辑/删除操作 | <img src="docs/images/user-management.webp" width="560" alt="用户管理" /> |

## 项目结构

```text
smart-agriculture-monitor/
├── backend/
│   ├── iot-commons-parent/
│   │   ├── iot-commons/          实体、DTO、常量与工具
│   │   ├── service-base/         Redis、消息、持久化与异常支持
│   │   └── spring-security/      JWT 过滤器与 Spring Security 配置
│   └── iot-service-parent/
│       ├── iot-web-server/       认证、ACL、租户和 Web API
│       ├── message-center-server/ RabbitMQ 与 MQTT 消息处理
│       └── greenhouse-system/    温室服务
├── db/migration/                 Flyway 表结构、约束、演示数据和菜单修正
├── deploy/                       Docker Compose、Nginx 和环境变量示例
├── firmware/nodemcu/             脱敏 NodeMCU Lua 源码与 MQTT 协议
├── frontend/                     Vue 2 应用与单元测试
└── .github/workflows/            后端、数据库和前端 CI
```

## 技术栈

| 层级 | 技术 |
| --- | --- |
| 前端 | Vue 2.7、Vue Router 3、Vuex 3、Element UI 2、Three.js、Axios、Vue CLI 5、Webpack 5 |
| 后端 | Java 8、Spring Boot 2.7、Spring Security、MyBatis-Plus 3.5 |
| 数据与消息 | MySQL 8、Redis 7、RabbitMQ 3、EMQX 5 |
| 交付 | Flyway 10、Docker Compose、Nginx、GitHub Actions |

## Docker 快速启动

环境要求：Docker Engine 和 Docker Compose。

仓库内置环境仅用于本地演示：

```bash
make up
```

命令会打包后端、构建前端、执行 Flyway 迁移并启动全部服务。

访问地址：

- 前端：http://localhost:8081
- 备用前端端口：http://localhost:8080
- 后端健康检查：http://localhost:9999/actuator/health
- RabbitMQ 管理界面：http://localhost:15672
- EMQX 管理界面：http://localhost:18083

初始管理员账号和密码保存在 `deploy/.env.example`。在将服务暴露到本地环境之外前，请修改所有密码和 `JWT_SIGN`。

自定义部署环境：

```bash
cp deploy/.env.example deploy/.env
# 先编辑 deploy/.env，再启动服务。
docker compose -f deploy/compose.yml --env-file deploy/.env up --build -d
```

停止服务：

```bash
docker compose -f deploy/compose.yml --env-file deploy/.env down
```

## 本地开发

### 后端

环境要求：JDK 8 和运行中的 MySQL。Web 服务还需要 Redis。

```bash
backend/mvnw -f backend/pom.xml test
backend/mvnw -f backend/pom.xml package -DskipTests
```

可在 IDE 中运行 `IotWebApplication`、`MessageCenterApplication` 或 `GreenHouseApplication`，也可以直接运行打包后的 Spring Boot JAR。数据库、Redis、RabbitMQ、MQTT 和 JWT 均通过环境变量配置。

### 前端

环境要求：Node.js 24 和 npm。

```bash
cd frontend
npm ci
npm run serve
npm run lint
npm run test
npm run build
```

开发服务器默认将 `/api` 代理到 `http://localhost:9999`。后端位于其他地址时，可修改 `VUE_APP_DEV_PROXY_TARGET`。

## 数据库迁移

Flyway 迁移由 Compose 的 `migrate` 服务自动执行。针对本地 MySQL 手动执行：

```bash
make migrate
```

迁移会依次创建表结构、约束、合成演示数据和正式菜单集合。已被 Flyway 管理的迁移文件在应用后不应再次修改。

## 测试与 CI

```bash
make test
```

检查内容包括：

- 后端服务单元测试，覆盖菜单树防环、租户审核规则和数字孪生授权
- 前端 lint、格式检查、单元测试和生产构建
- 菜单契约测试，确保每个已发布数据库菜单都有真实前端路由
- GitHub Actions 中的 MySQL 迁移验证

## 安全说明

- 前端权限只控制导航和交互，后端接口仍必须独立鉴权。
- 租户列表响应不包含密码哈希和访问凭证。
- 租户审核仅管理员可操作，审核完成后不能重复提交。
- 不要提交真实密码、令牌、个人信息或生产环境配置。

## 许可证

项目采用 CERN-OHL-P-2.0。前端模板来源和第三方许可证信息见 [LICENSE](LICENSE) 与 [NOTICE](NOTICE)。

协作与交付规范见 [AGENTS.md](AGENTS.md)。NodeMCU 刷写说明和 MQTT 报文见 [firmware/nodemcu/README.md](firmware/nodemcu/README.md) 与 [firmware/nodemcu/MQTT_PROTOCOL.md](firmware/nodemcu/MQTT_PROTOCOL.md)。
