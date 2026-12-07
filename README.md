# mmbots （AI)

一个基于 Telegram AbilityBots 的 Java 机器人示例项目，提供基础问候命令，并收集 Telegram
媒体组消息，在静默一段时间后交给业务处理器。当前示例处理器将媒体组消息信息写入 MySQL。

> **项目状态：**这是一个个人使用的实验项目，尚未经过系统测试。功能和配置可能随时调整，请按个人实验用途使用。

## 技术栈

- Java 17
- Spring Boot 4.2.0、Spring Web
- TelegramBots 10.4.0（Spring Boot Long Polling、Abilities）
- MyBatis-Plus 3.5.15
- MySQL、MySQL Connector/J
- Maven、Lombok
- MapDB：暂存尚未收齐的媒体组，支持应用重启后恢复

## 功能概览

- `/hi 名字`：回复 `Hi 名字`。
- `/him 名字`：回复 `HiM 名字`。
- 媒体组收集：根据 `chatId + mediaGroupId` 聚合消息；一段时间没有新消息后调用 `AlbumHandler`。
- 示例 `DownloadAlbumHandler`：逐条保存媒体组的会话、用户、消息 ID、说明文字等元数据，并回复媒体组 ID。

> 目前示例处理器保存的是媒体消息元数据，不会下载媒体文件本身。非媒体组的单张图片、普通文本等不会作为相册组处理。

## 环境要求

- JDK 17
- Maven 3.8 或更新版本
- MySQL 8.x（或兼容版本）
- Telegram Bot Token，以及创建者的 Telegram 用户 ID

## 配置与启动

### 1. 创建数据库表

项目使用 `sql/init.sql` 初始化 `mmbots` 数据库和 `t_album` 表。先检查 SQL，再在目标 MySQL 实例执行：

```bash
mysql -h 127.0.0.1 -P 3306 -u <数据库用户> -p < sql/init.sql
```

**注意：**脚本包含 `DROP TABLE IF EXISTS t_album`，会删除同名表及其中已有数据。已有数据时请先备份，并移除该删除语句后再执行。

### 2. 配置机器人和数据库连接

可在 `src/main/resources/application.yaml` 中配置机器人 Token、机器人用户名、创建者 Telegram 用户 ID，以及 MySQL
地址、用户名和密码。建议通过环境变量覆盖敏感值：

```bash
export TELEGRAM_BOT_MODE='polling' # webhook 或 polling
export TELEGRAM_BOT_TOKEN='<你的 Telegram Bot Token>'
export TELEGRAM_BOT_USER_NAME='<机器人的用户名>'
export TELEGRAM_BOT_CRATER_ID='<你的 Telegram 数字用户 ID>'
export TELEGRAM_BOT_WEBHOOK_URL='https://bot.example.com:8443'
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/mmbots?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true'
export SPRING_DATASOURCE_USERNAME='<数据库用户>'
export SPRING_DATASOURCE_PASSWORD='<数据库密码>'
```

此项目当前配置单个 Bot。不要将真实 Token 或数据库密码提交到版本库。

### 3. 运行

```bash
mvn spring-boot:run
```

或构建可执行 JAR 后运行：

```bash
mvn package
java -jar target/mmbots-0.0.1-SNAPSHOT.jar
```

机器人采用 polling 接收 Telegram 更新。确保运行环境可以访问 Telegram API，且数据库已启动并可连接。

### 选择更新接收模式

设置 `TELEGRAM_BOT_MODE=webhook` 时，`TELEGRAM_BOT_WEBHOOK_URL` 应是完整公网 HTTPS 地址，例如
`https://your.domain.com:8443/hello-bot`。地址可带端口和一个路径段；该路径必须与 Bot 的 `getBotPath ()
` 一致。Webhook 请求由 Spring Webhook starter 接收，使用 Spring 的 `server.port`（默认 `8080`）；如果应用位于反向代理之后，将
HTTPS 请求转发到该端口。

Bot 实现 TelegramBots 提供的 `TelegramWebhookBot` 接口，并注册到 Spring 的 `TelegramBotsSpringWebhookApplication`
。同一个应用实例只会启动配置选中的一种更新接收模式。启动 long polling 时会先删除 Telegram 上该 Bot 已配置的 webhook；启动
webhook 时会设置 webhook URL。运行时不要同时启动同一 Bot 的多个实例并分别选择不同模式。

## 用法示例

在 Telegram 中找到已配置的机器人并发送：

```text
/hi Alex
```

机器人回复：

```text
Hi Alex
```

发送 `/him Alex` 会回复 `HiM Alex`。发送一组相册照片或视频后，收集器会等媒体组静默达到配置的时间，再把消息列表交给所有
`AlbumHandler` 实现。当前 `DownloadAlbumHandler` 会将每条消息的元数据写入 `t_album`，并在聊天中回复类似
`mediaGroupId :<媒体组 ID>` 的消息。

## 添加媒体组业务处理器

实现 `AlbumHandler` 并注册为 Spring Bean。`shouldHandle` 可用于按聊天或用户筛选媒体组；`onAlbumReady` 在收集完成后接收整组消息：

```java

@Component
public class MyAlbumHandler implements AlbumHandler {
    @Override
    public boolean shouldHandle(long chatId, String mediaGroupId, List<Message> soFar) {
        return true;
    }

    @Override
    public void onAlbumReady(AbilityBot bot, String key, long chatId,
                             String mediaGroupId, List<Message> messages) {
        // 在这里实现自己的媒体组业务
    }
}
```

`AlbumCollector` 会自动收集 Spring 容器中的 `AlbumHandler` 并调用。多个处理器的过滤条件都需要通过，媒体组才会进入后续处理。

## 添加其他 AbilityExtension

普通命令通过实现 `AbilityExtension` 添加。将扩展声明为 Spring Bean，在其中定义返回 `Ability` 的 `public` 方法；AbilityBots
注册时会扫描这些方法。下面是类似项目中 `HelloExtension` 的 `/hello` 命令示例：

```java

@Component
public class GreetingExtension implements AbilityExtension {
    public Ability hello() {
        return Ability.builder()
                .name("hello")
                .locality(Locality.ALL)
                .privacy(Privacy.PUBLIC)
                .action(ctx -> ctx.bot().getSilent()
                        .send("Hello " + ctx.firstArg(), ctx.chatId()))
                .build();
    }
}
```

再把扩展注入 Bot，并提供一个返回 `AbilityExtension` 的访问方法，让 `onRegister()` 能发现并注册它：

```java
private GreetingExtension greetingExtension;

@Autowired
public void setGreetingExtension(GreetingExtension greetingExtension) {
    this.greetingExtension = greetingExtension;
}

public AbilityExtension greetingExtension() {
    return greetingExtension;
}
```

项目已有的 `HelloExtension` 演示了 `/hi` 和 `/him` 命令；`AlbumExtension` 也是 `AbilityExtension`，它定义 `default`
Ability，将媒体更新转交给 `AlbumCollector`。`HelloBot` 初始化时会调用 `onRegister()` 注册这些 Ability。

## 项目结构

```text
src/main/java/com/tbs/mmbots/
├── album/          # 媒体组收集器与处理器接口
├── bot/            # Bot 与配置属性
├── config/         # Spring、MyBatis-Plus 配置
├── entity/mapper/  # 数据实体与 Mapper
├── service/        # 媒体组数据服务
└── extensonhandle/ # Bot 命令与媒体组处理器
sql/init.sql        # MySQL 初始化脚本
```
