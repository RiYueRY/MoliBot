# XinBot
![logo](logo.jpeg)
<!-- Badges -->
<p>
  <a href="https://github.com/RiYueRY/MoliBot_v2/releases" target="_blank">
    <img src="https://img.shields.io/github/v/release/RiYueRY/MoliBot_v2?style=for-the-badge&label=Release&color=brightgreen" alt="Latest Release">
  </a>
  <a href="https://github.com/RiYueRY/MoliBot_v2/issues" target="_blank">
    <img src="https://img.shields.io/github/issues/RiYueRY/MoliBot_v2?style=for-the-badge&label=Issues&color=yellow" alt="Issues">
  </a>
  <a href="https://github.com/RiYueRY/MoliBot_v2/blob/master/LICENSE" target="_blank">
    <img src="https://img.shields.io/github/license/RiYueRY/MoliBot_v2?style=for-the-badge&label=License&color=blue" alt="License">
  </a>
  <a href="https://github.com/RiYueRY/MoliBot_v2/stargazers" target="_blank">
    <img src="https://img.shields.io/github/stars/RiYueRY/MoliBot_v2?style=for-the-badge&label=Stars&color=ff69b4" alt="Stars">
  </a>
</p>

---

> 一个轻量级、可扩展的Minecraft机器人客户端，专为2b2t.xin和3c3u.org服务器设计，具有可靠、易读和可定制的特点。
>
[English](README.md) / 简体中文

## 项目简介
XinBot是一个功能强大的Minecraft机器人客户端，支持多种服务器，包括2b2t.xin和3c3u.org。它具有以下特点：

- 清晰的控制台输出，支持颜色代码处理
- 队列位置检测和显示
- 服务器特定的数据包处理
- 强大的错误处理机制
- 可扩展的插件系统
- 官方账号登录支持

## 功能特性

### 核心功能
- **多服务器支持**：支持2b2t.xin和3c3u.org服务器，具有服务器特定的处理逻辑
- **队列系统**：自动检测和显示队列位置信息
- **颜色代码处理**：支持标准Minecraft颜色代码、自定义颜色标签和十六进制颜色代码
- **错误处理**：强大的错误处理机制，防止机器人因异常而崩溃
- **插件系统**：基于Bukkit风格的事件系统，支持自定义插件开发
- **官方账号支持**：可选的在线模式登录，支持浏览器登录流程

### 服务器特定功能

#### 3c3u.org服务器
- 队列位置检测和显示
- 自定义资源包忽略
- 服务器特定的数据包处理
- 颜色代码处理和转换

#### 2b2t.xin服务器
- 自动登录功能
- 服务器特定的事件处理

## 快速开始

### 1. 下载
从Releases页面获取最新版本：
xinbot-[version].jar

### 2. 安装Java
需要Java 17或更高版本。

### 3. 配置
在JAR文件旁边创建一个config.conf文件（示例如下）：

```hocon
{
    "account" : {
        "fullSession" : null,           // 由XinBot自动生成；保持为空
        "name" : "[机器人名称]",          // 机器人用户名
        "onlineMode" : false,           // true = 官方账号登录
        "password" : ""                 // 机器人在服务器中的密码
    }, 
    "enableTranslation" : true,         // 语言文件加载（会增加内存使用）
    "owner" : "[所有者名称]",           // 机器人所有者的名称
    "plugin" : {
        "directory" : "plugin"          // 插件目录
    },
    "proxy" : {
        "enable" : false,               // 是否启用代理连接服务器
        "info" : {
            "address" : "",             // 代理服务器地址
            "type" : "",                // 代理类型(HTTP, SOCKS4, SOCKS5)
            "password" : "",            // 代理密码
            "username" : ""             // 代理用户名
        }
    },
    "server" : {
        "host" : "3c3u.org",            // 服务器地址，支持3c3u.org或2b2t.xin
        "port" : 25565                  // 服务器端口
    }
}
```

### 4. 运行

```bash
# 默认配置路径: ./config.conf
java -jar xinbot-[version].jar [配置文件路径]
```

### 5. 官方登录（可选）
如果onlineMode=true且fullSession为null，控制台将引导您完成基于浏览器的登录流程。

### 6. 开发插件
使用插件添加功能。请参阅插件开发指南（PDG.md）。

## 配置选项

### 基本配置
- **account.name**：机器人的用户名
- **account.onlineMode**：是否使用官方账号登录
- **account.password**：机器人在服务器中的密码
- **owner**：机器人所有者的名称
- **server.host**：服务器地址，支持3c3u.org或2b2t.xin
- **server.port**：服务器端口，默认为25565

### 高级配置
- **enableTranslation**：是否启用语言文件加载
- **plugin.directory**：插件目录路径
- **proxy.enable**：是否启用代理
- **proxy.info**：代理服务器信息

## 服务器特定配置

### 3c3u.org服务器
XinBot会自动处理3c3u.org服务器的特定功能，包括：
- 队列位置检测和显示
- 自定义资源包忽略
- 服务器特定的数据包处理

### 2b2t.xin服务器
XinBot会自动处理2b2t.xin服务器的特定功能，包括：
- 自动登录功能
- 服务器特定的事件处理

## 常见问题

### XinBot是否需要高级账号？
不需要，但您可以启用官方账号登录以获得更好的信任度和兼容性。

### 我可以编写自己的插件吗？
是的 - XinBot提供了一个简单的、基于Bukkit风格的事件系统供您构建。有关详细信息，请参阅[插件开发指南](PDG.md)。

### 如何管理多个机器人？
XinBot支持使用[xinManager](https://github.com/huangdihd/xinManager)来管理多个机器人。

### 如何管理移动和地形？
我们开发了一个名为[MovementSync](https://github.com/huangdihd/movementsync)的插件来管理移动和地形。

### 如何报告问题或请求功能？
在GitHub Issues上打开一个问题。提供清晰的复现步骤会有所帮助。

## 社区和支持
- Issues： bug报告和功能请求
- Discussions：分享想法、代码片段或展示您的插件
- QQ群：XinBot有一个官方插件开发交流群：434173700

如果您喜欢XinBot，一个star对我们来说意义重大！

## 许可证
GPL-3.0-or-later — 有关完整文本，请参阅LICENSE。
- 您可以使用、修改和分发。
- 如果您分发修改后的版本，您必须公开源代码并保持相同的许可证。
- 在再分发中包含版权和许可证声明。

由huangdihd和RiYueRY共同维护