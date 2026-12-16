# Time In A Bottle: Fossil（时间之瓶：化石）

[English](README.md) | 简体中文

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
![Minecraft 1.7.10](https://img.shields.io/badge/Minecraft-1.7.10-green.svg)
![Forge 10.13.4.1614](https://img.shields.io/badge/Forge-10.13.4.1614-orange.svg)
![Mod ID: tiabf](https://img.shields.io/badge/Mod%20ID-tiabf-blue.svg)
[![Latest tag](https://img.shields.io/github/v/tag/jessie-dare/time-in-a-bottle-fossil)](https://github.com/jessie-dare/time-in-a-bottle-fossil/tags)

![时间之瓶物品贴图](docs/time_in_a_bottle.png)

**Time In A Bottle: Fossil**（`tiabf`）是
[Time In A Bottle](https://github.com/haoict/time-in-a-bottle) 的 Minecraft 1.7.10 Forge 移植版；
原版物品出自 [Random Things](https://github.com/lumien231/Random-Things) 的独立抽取版本。
命名参考 1.12.2 的回移植版 [时间之瓶：遗产（Time in a Bottle: Legacy）](https://www.mcmod.cn/class/8070.html)，
取“更古老的版本（化石）”之意。上游 1.16-1.20.1 源码保存在 `legacy/` 目录供对照（已被 Git 忽略）。

## 目录

- [玩法与使用](#玩法与使用)
- [安装](#安装)
- [配置](#配置)
- [兼容性](#兼容性)
- [已知限制](#已知限制)
- [与原版的差异](#与原版的差异)
- [开发与构建](#开发与构建)
- [许可与致谢](#许可与致谢)

## 玩法与使用

- **被动累积时间**：时间之瓶放在背包中每秒累积 20 ticks（1 秒）的存储时间，上限为
  `Max Stored Time`（默认 622,080,000 ticks，约 360 天）。tooltip 显示已存储时间与累计总时间。
- **多瓶去重**：背包里有多瓶时，存时少于其他瓶子的那瓶每 10 秒会被清零。
- **右键加速方块**：消耗存储时间生成一个隐形加速实体：
  - 方块实体（熔炉、酿造台等）：按倍率重复调用其 `updateEntity`；
  - 随机刻方块（小麦、甘蔗、树苗等）：按概率额外触发 `updateTick`。
  - 首次右键消耗 30 秒（x1），之后每次右键倍率翻倍并延长持续时间；默认最高倍率为
    `2^(Max Time Rate Power - 1) = 128`。
  - 单次效果持续 30 秒（`Each Use Duration` 可调），实体六个面显示当前倍率。
- **音效**：升级加速倍率时播放竖琴音符，音高随倍率升高。
- **命令**（权限等级 2，仅限玩家；对背包中所有瓶子生效）：
  - `/tiabf addTime <秒数>`
  - `/tiabf removeTime <秒数>`
- **合成**（3x3 有序配方）：

  ```text
  金锭     金锭        金锭
  钻石     时钟        钻石
  青金石   玻璃瓶      青金石
  ```

- **物品 ID**：`tiabf:time_in_a_bottle`（注册名 `time_in_a_bottle`）。

## 安装

- **GTNH / Forge 1.7.10**：从
  [Releases 页面](https://github.com/jessie-dare/time-in-a-bottle-fossil/releases)
  下载 `tiabf-<版本>.jar`，放入客户端和服务端的 `mods/` 目录。
- **从源码构建**：克隆仓库后按[开发与构建](#开发与构建)构建。

## 配置

配置文件为 `config/tiabf.cfg`（分类 `Time In A Bottle: Fossil`）。

| 配置项 | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| Max Time Rate Power | 8 | 1-12 | 最高倍率为 `2^(值 - 1)`（8 -> 128）。 |
| Each Use Duration | 30 | 1-60 | 单次加速持续时间，单位秒。 |
| Average Update Random Tick | 1365 | 600-2100 | 随机刻尝试的平均间隔，单位 tick（原版平均约 1365）。 |
| Max Stored Time | 622080000 | 600-622080000 | 最大存储时间，单位 tick。 |
| Time Accelerator Entity ID | 21723 | 1-32767 | 加速实体的 mod 内网络 ID，客户端与服务端必须一致。 |

## 兼容性

- 目标版本：Minecraft 1.7.10、Forge 10.13.4.1614、MCP `stable_12`。
- 产物为 Java 8 字节码（由 jabel 编译），可运行在 GTNH 使用的 Java 运行时上
  （GTNH 支持 Java 8 或 Java 17+，当前 GTNH 官方安装指南推荐 Java 25+）。见
  [GTNH 安装与迁移文档](https://wiki.gtnewhorizons.com/wiki/Installing_and_Migrating)。
- 渲染使用 1.7.10 传统 `RenderEntity` / `FontRenderer` 与固定管线 OpenGL API，
  GTNH 使用的 Angelica / lwjgl3ify 渲染链对其提供支持。

## 已知限制

- 1.7.10 没有 `isRandomlyTicking` 方块标志，随机刻方块通过「方块类是否覆写 `updateTick`」判断，
  因此少数仅为计划刻/邻接更新而覆写 `updateTick` 的非随机刻方块（如 `BlockFalling`、`BlockFire`、
  部分红石或楼梯方块）也会被视为可加速；右键这类方块会浪费存储时间并生成一个无效果的加速实体。
- 1.7.10 没有物品级 `inventoryTick`，累积与去重由服务器端 `PlayerTickEvent` 处理器驱动（行为与原版一致）。
- 若在 Angelica 下倍率文字的朝向或缩放不正确，可调整 `RenderTimeAccelerator` 中的
  `SCALE` / `FACE_OFFSET` 常量。
- 加速实体 ID 可配置，必须在服务端和所有客户端保持一致。

## 与原版的差异

- 累积逻辑使用 `PlayerTickEvent`，而非 `Item#inventoryTick`。
- 随机刻探测使用反射遍历方块类继承链（`RandomTickBlocks`，带缓存，同时匹配 MCP 与 SRG 方法名）。
- 倍率文字显示实际倍率；原版显示为 `2 x rate`，与实际速率不符。
- 命令消息每条汇总一次，`removeTime` 按每个瓶子的实际存量独立截断。
- 配方直接构造 `ShapedRecipes`，并精确匹配元数据。
- 命令与 tooltip 消息通过 `en_US.lang` / `zh_CN.lang` 本地化。

## 开发与构建

项目基于 [GTNewHorizons ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10)
（RetroFuturaGradle）。需要 JDK；工具链已在 Java 25 上验证，产物为 Java 8 字节码。

```bash
./gradlew setupDecompWorkspace   # 首次：下载并反编译 MC 1.7.10 + Forge
./gradlew build                  # 产物在 build/libs/
./gradlew runClient              # 可选：启动开发客户端
```

产物：`build/libs/tiabf-<版本>.jar`（运行时）、`-dev.jar` 与 `-sources.jar`。

源码结构（`src/main/java/com/haoict/tiab`）：

| 路径 | 作用 |
| --- | --- |
| `Tiab.java` | mod 主入口、配置加载、物品与实体注册 |
| `CommonProxy.java`、`ClientProxy.java` | 双端初始化与渲染器注册 |
| `config/` | `Constants`、`NBTKeys`、`TiabConfig` |
| `items/` | `AbstractTiabItem`、`TimeInABottleItem` |
| `entities/TimeAcceleratorEntity.java` | 隐形加速实体与 tick 逻辑 |
| `events/TimeTickHandler.java` | 被动累积与去重清零 |
| `commands/CommandTiab.java` | `/tiabf` 命令 |
| `client/renderer/RenderTimeAccelerator.java` | 六面倍率文字渲染 |
| `utils/` | `RandomTickBlocks`、`PlaySound` |
| `api/TimeInABottleAPI.java` | 获取物品的 API |

资源位于 `src/main/resources/assets/tiabf/`（语言文件在 `lang/`，动画贴图在 `textures/items/`）。
上游参考源码位于 `legacy/`，已被 Git 忽略。

## 许可与致谢

- 许可：[MIT](LICENSE)。原始版权 (c) 2015 lumien；独立版作者
  [haoict](https://github.com/haoict/time-in-a-bottle)。
- 物品概念：[Random Things](https://github.com/lumien231/Random-Things)（作者 Lumien231）。
- 命名参考：[时间之瓶：遗产（Time in a Bottle: Legacy）](https://www.mcmod.cn/class/8070.html)（1.12.2 回移植）。
- 构建工具链：[GTNewHorizons ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10)。
- 问题反馈：[GitHub Issues](https://github.com/jessie-dare/time-in-a-bottle-fossil/issues)。
