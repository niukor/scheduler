# Future Payment Quartz (Spring Boot 3, Java 17)

可快速构建并运行：接收未来一次性支付与循环支付，使用 Quartz 调度，在执行时生成并提交 `pain.001`。

## 构建与运行

- 构建：
  ```powershell
  mvn -DskipTests package
  ```
- 运行：
  ```powershell
  java -jar boot/target/boot-0.0.1-SNAPSHOT.jar
  ```
- 默认端口：`8088`

## H2 控制台

- 控制台地址：`http://localhost:8088/h2-console`
- JDBC URL：`jdbc:h2:file:./data/quartzdb;AUTO_SERVER=TRUE`
- Driver Class：`org.h2.Driver`
- 用户名：`sa`
- 密码：留空
- 常用查询：
  ```sql
  SELECT JOB_NAME, JOB_GROUP FROM QRTZ_JOB_DETAILS;
  SELECT TRIGGER_NAME, TRIGGER_GROUP, TRIGGER_STATE FROM QRTZ_TRIGGERS;
  SELECT TRIGGER_NAME, CRON_EXPRESSION FROM QRTZ_CRON_TRIGGERS;
  ```

## 一次性未来支付示例（curl）

```bash
curl -sS -X POST 'http://localhost:8088/api/payments/schedule' \
  -H 'Content-Type: application/json' \
  -d '{
    "debtorName": "Alice",
    "debtorIban": "DE89370400440532013000",
    "creditorName": "Bob",
    "creditorIban": "FR7630006000011234567890189",
    "amount": 100.50,
    "currency": "EUR",
    "executeAt": "<REPLACE_WITH_UTC_ISO_TIME_IN_FUTURE>",
    "endToEndId": "E2E-README-ONCE"
  }'
```
> 将 `executeAt` 替换为当前时间向后几分钟的 UTC ISO 时间，例如 `2025-12-02T12:30:00Z`。

## 循环支付示例（curl，每 10 秒一次）

```bash
curl -sS -X POST 'http://localhost:8088/api/payments/recurring' \
  -H 'Content-Type: application/json' \
  -d '{
    "debtorName": "Alice",
    "debtorIban": "DE89370400440532013000",
    "creditorName": "Bob",
    "creditorIban": "FR7630006000011234567890189",
    "amount": 1.00,
    "currency": "EUR",
    "cron": "0/10 * * * * ?",
    "startAt": "<REPLACE_WITH_UTC_ISO_TIME_AFTER_NOW>",
    "endToEndId": "E2E-README-CRON"
  }'
```
> 将 `startAt` 设置为当前时间之后几秒（UTC），例如 `2025-12-02T12:30:05Z`。

执行成功后返回 `jobId`，你可以在 H2 控制台查看任务与触发器记录。

## 暂停 / 恢复 / 删除任务（curl，使用返回的 `jobId`）

```bash
# 暂停
curl -sS -X POST "http://localhost:8088/api/jobs/<JOB_ID>/pause"

# 恢复
curl -sS -X POST "http://localhost:8088/api/jobs/<JOB_ID>/resume"

# 删除
curl -sS -X DELETE "http://localhost:8088/api/jobs/<JOB_ID>"
```

- 暂停状态可在 `QRTZ_TRIGGERS.TRIGGER_STATE` 查看（值为 `PAUSED`）。
- 删除后对应 `JOB_DETAILS/TRIGGERS/CRON_TRIGGERS` 记录会消失。

## 下游提交说明

- 默认目标：`http://localhost:9090/pain001`（`application.yml` 中可配置 `downstream.url`）
- 若未启动下游服务，日志会显示网络错误，但 Quartz 任务仍正常触发并生成 `pain.001`。

## 模块分层说明

- `domain`：领域模型与校验；仅包含数据结构与约束。
- `application`：业务用例编排与服务；调用调度与集成，不含技术细节实现。
- `scheduler`：Quartz 作业与触发相关代码；定义 `Job` 的执行逻辑。
- `integration`：技术适配与外部集成；包含下游 HTTP 客户端与通用工具。
- `api`：HTTP 控制器层；暴露 REST 接口，调用应用层服务。
- `boot`：启动与装配层；Spring Boot 入口与配置、最终打包运行的模块。

依赖关系（自上而下）：
- `boot` → `api`, `application`, `scheduler`, `integration`, `domain`
- `api` → `application`, `domain`
- `application` → `scheduler`, `integration`, `domain`
- `scheduler` → `integration`, `domain`
- `integration` → `domain`
- `domain` → 无
