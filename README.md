# ddd-engine

> 面向金融级场景的 DDD + 事件溯源 + CQRS 实战框架。
> 内置发件箱（Outbox）、快照（Snapshot）、事件驱动通信，三大存储统一抽象
> 当前版本：`v0.1.*`，处于早期演进阶段，核心 API 已可用，后续将逐步补充相关能力。

## ✨ 核心特性

- **Event Sourcing + CQRS**：聚合根通过事件流重建，支持快照加速与时间旅行查询。
- **Transactional Outbox**：发件箱模式保证跨服务最终一致性，内建状态机、指数退避重试与分区顺序投递。
- **事件双发布与无感监听**：本地 + 远程双发布，远程事件消费后无缝转为本地事件监听；结合发件箱（Outbox）保障跨服务投递一致性、重试与顺序性。
- **双轨快照策略**：Redis 读时加速与 DB 写时兜底解耦，支持按聚合类型定制触发策略。
- **SPI 可插拔**：事件注册器、事件序列化、快照序列化、MQ 生产者/消费者、快照存储均可替换。
- **零 Spring 污染的核心契约**：`ddd-eventsourcing-core` 纯 Java 接口与值对象，与 Spring/MyBatis 完全隔离。
- **更多功能，敬请探索**

## 🏗️ 模块结构

| 模块 | 职责 |
| :--- | :--- |
| `ddd-eventsourcing-core` | 聚合根、领域事件、快照、发件箱消息等**纯契约** |
| `ddd-eventsourcing-spring-boot-starter` | MyBatis/Redis/RocketMQ 的具体实现与自动装配 |
| `ddd-eventsourcing-demo` | 最小可运行示例|
| `db` | 框架核心库表脚本：`ddd-engine.sql`|

## 📌 版本与变更

当前版本：`v0.1.1`。完整变更记录见 [CHANGELOG.md](./CHANGELOG.md)。

## 🚀 快速开始

### 1. 引入依赖

```xml
<dependency>
    <groupId>com.wayne.ddd</groupId>
    <artifactId>ddd-eventsourcing-spring-boot-starter</artifactId>
    <version>0.1.1</version>
</dependency>
```

### 2、初始化数据库

执行仓库根目录下的脚本：

```text
db/ddd_engine.sql
```

该脚本会创建三大核心表：

| 表名 | 用途 |
| :--- | :--- |
| `event_records` | 领域事件存储表 |
| `snapshot_records` | 聚合快照存储表 |
| `outbox_messages` | 事务发件箱表 |

### 3. 配置应用

以下为示例配置，请根据实际情况选择配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/ddd_demo?useUnicode=true&characterEncoding=utf8
    username: root
    password: root

ddd:
  event:
    registry:
      auto-register: true
      base-package: com.wayne.ddd.demo.domain.event

    outbox:
      enabled: true
      batch:
        batch-size: 50
      retry:
        max-attempts: 3
      scheduler:
        scheduling-enabled: true

    rocketmq:
      producer:
        endpoints: 127.0.0.1:8081
      consumer:
        endpoints: 127.0.0.1:8081
    messaging:
      default-topic: ddd-domain-events
      listeners:
        - topic: ddd-domain-events
          tag: '*'
          consumerGroup: ddd-demo-consumer-group

  snapshot:
    default-policy:
      cache:
        enabled: true
        version-threshold: 20
        retention-period: 7d
      persistent:
        enabled: true
        time-threshold: 24h
        version-threshold: 100
```

### 4. Demo运行及演示

com.wayne.ddd.demo.api.WalletController 提供了示例调用API

| URI | 功能 |
| :--- | :--- |
| `POST /wallet/create` | 创建一个钱包，返回WalletId，后续请求请使用该ID |
| `GET /wallet/{id}` | 查询一个钱包余额状态 |
| `POST /wallet/deposit` | 向钱包存入一笔金额 |
| `POST /wallet/withdraw` | 向钱包提取一笔金额 |


## 📌 设计约定与注意事项

### 事务边界
仓储 save 默认保证单聚合写入（事件、快照、发件箱）的原子性；跨聚合用例请在应用服务或领域服务方法上添加 @Transactional，Spring 事务传播会自动合并。

## 📄 License

[Apache License 2.0](./LICENSE)