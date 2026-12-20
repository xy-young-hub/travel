# travel — AI 文旅智能规划平台（后端）

一个基于 Spring Boot 的文旅社区与 AI 行程规划后端：用户可以发布旅行帖子、评论点赞、接收通知，并通过 AI 对话生成行程规划；路线规划对接高德地图 Web 服务 API。

> 说明：AI Agent 本体是独立的 Python 服务（不在本仓库内），本仓库通过 HTTP 调用它；上游 Agent 为阻塞式接口，本仓库的 SSE 为分片推送 + 心跳保活。Docker Compose 编排文件已提供，但尚未在完整 Docker 环境实测。

## 技术栈

- Java 21、Spring Boot 3.2.2、Spring MVC、Spring AOP
- MyBatis-Plus、MySQL、Flyway（数据库迁移 V1–V16）
- Redis（缓存、登录态、点赞计数）、Redisson（分布式锁、限流）
- RabbitMQ（事件通知、死信队列、延迟队列、消费幂等）
- JWT 登录鉴权、Hutool、Fastjson2、Lombok
- Docker / Docker Compose、Nginx 反向代理（多实例负载均衡配置）

## 核心功能

- **用户与登录**：注册、登录、JWT + Redis 登录态、拦截器鉴权与 token 刷新
- **帖子 / 评论 / 点赞**：发帖、评论、点赞与取消，点赞计数 Redis 原子递增 + 定时批量回写 MySQL
- **通知**：评论/点赞事件经 RabbitMQ 异步生成站内通知
- **AI 对话与行程规划**：多轮会话（thread）、SSE 分片推送、Redisson 限流（每人每分钟 5 次）、统一超时配置
- **路线规划**：高德地图地理编码、地点搜索、驾车/步行/骑行路径规划
- **缓存治理**：空值缓存防穿透、逻辑过期 + Redisson 互斥锁重建防击穿
- **消息可靠性**：生产端携带 messageId、消费幂等表、死信队列兜底、延迟队列
- **全局 ID 工具**：Redis 自增序列 + 雪花算法兜底（含时钟回拨处理，附单元测试）
- **操作日志**：AOP 注解记录接口操作日志
- **静态前端**：`src/main/resources/static/` 下的原生 HTML/CSS/JS 页面

## 本地运行

前置：JDK 21、MySQL、Redis、RabbitMQ（不需要的组件可在配置中关闭自动启动）。

所有敏感配置都通过环境变量注入，不要把真实密码/Key 写进代码：

| 环境变量 | 说明 | 默认值 |
| --- | --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | MySQL 地址与库名 | `127.0.0.1` / `3306` / `demo` |
| `DB_USERNAME` / `DB_PASSWORD` | MySQL 账号密码 | `root` / 空 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis 连接 | `localhost` / `6379` / 空 |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | RabbitMQ 地址 | `localhost` / `5672` |
| `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` / `RABBITMQ_VHOST` | RabbitMQ 账号与虚拟主机 | `guest` / `guest` / `/` |
| `AMAP_API_KEY` | 高德地图 Web 服务 API Key | 空 |
| `AGENT_BASE_URL` | Python Agent 服务地址 | 见 `application.yml` |
| `JWT_SECRET` | JWT 签名密钥（若配置中使用） | 空 |

启动：

```bash
# 设置好上面的环境变量后
./mvnw spring-boot:run
# 或打包运行
./mvnw package -DskipTests && java -jar target/travel-0.0.1-SNAPSHOT.jar
```

Flyway 会在启动时自动执行 `src/main/resources/db/migration/` 下的迁移脚本建表。启动后访问 `http://127.0.0.1:8080/` 打开静态前端。

Docker（编排文件已提供，尚未完整实测）：

```bash
docker compose up -d
```

## 目录结构

```text
src/main/java/com/resterant/travel/
├── ai/            # AI 对话、SSE 流式接口、会话管理
├── post/          # 帖子
├── comment/       # 评论
├── like/          # 点赞与计数同步任务
├── notification/  # 站内通知
├── user/ login/   # 用户与登录
├── TravelMQ/      # RabbitMQ 配置：死信、延迟、幂等
├── config/        # Redis、Redisson、RestTemplate、Web 配置
├── aop/ anno/     # 操作日志切面与注解
├── fitter/        # 过滤器
└── utils/         # JWT、缓存客户端、全局 ID、拦截器等
src/main/resources/
├── application.yml        # 配置（敏感项走环境变量）
├── db/migration/          # Flyway 迁移脚本
└── static/                # 静态前端页面
deploy/nginx.conf          # Nginx 反向代理配置
docker-compose.yml         # MySQL/Redis/RabbitMQ/应用/Nginx 编排
```

仓库根目录另有若干中文设计/接口文档（用户模块 API、评论点赞通知、路线规划 API、前端页面与接口说明等）。
