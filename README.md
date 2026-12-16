# Time In A Bottle: Fossil — Minecraft 1.7.10（GTNH 向移植）

「时间之瓶：化石」（Time In A Bottle: Fossil，modId `tiabf`）是「时间之瓶」（Time In A Bottle）的
Minecraft 1.7.10 Forge 移植版；命名参考 1.12.2 的移植版 Time in a Bottle: Legacy，取「化石」之意。
原版物品出自
[lumien 的 Random Things](https://github.com/lumien231/Random-Things)，独立版原作者
[haoict](https://github.com/haoict/time-in-a-bottle)（本仓库 `legacy/` 目录保留了 1.16–1.20.1
各版本的旧代码供对照）。

## 玩法

- **时间之瓶**放在背包中会每秒累积「存储时间」（上限默认 360 天的等效 tick 数），tooltip 显示已存储时间与累计总时间。
- 若背包里有**另一瓶**存时更多，存时较少的瓶子每 10 秒会被清零（防止浪费）。
- **右键方块**消耗存储时间，生成一个加速实体：
  - 方块实体（熔炉、酿造台等）：按倍率重复执行其 `updateEntity`；
  - 随机刻方块（小麦、甘蔗、树苗等）：按概率额外触发 `updateTick`。
  - 首次右键消耗 30 秒（x1），再次右键倍率翻倍并续命，最高到 `2^(Max Time Rate Power - 1)`。
  - 效果持续 30 秒（`Each Use Duration` 可调），实体六面会显示当前倍率。
- 命令：`/tiabf addTime <秒数>`、`/tiabf removeTime <秒数>`（需要权限等级 2，仅限玩家执行），对背包中所有瓶子生效。
- 配置文件：`config/tiabf.cfg`（`Max Time Rate Power` / `Each Use Duration` / `Average Update Random Tick` / `Max Stored Time` / `Time Accelerator Entity ID`）。

合成：上一排 3 个金锭，中排 钻石-时钟-钻石，下排 青金石-玻璃瓶-青金石。

## 构建

需要 JDK（本仓库工具链实测支持 Java 25；产物为 Java 8 字节码，兼容 GTNH 的 Java 25 运行时）：

```bash
./gradlew setupDecompWorkspace   # 首次：下载并反编译 MC 1.7.10 + Forge
./gradlew build                  # 产物在 build/libs/
./gradlew runClient              # 可选：启动开发客户端
```

构建系统来自 [GTNewHorizons/ExampleMod1.7.10](https://github.com/GTNewHorizons/ExampleMod1.7.10)
（RetroFuturaGradle），`build.gradle`/插件版本可按其文档自行升级。

## GTNH 兼容性说明

- 目标 Forge **10.13.4.1614**、MCP `stable_12` 映射，与 GTNH 本体一致。
- 产物为 Java 8 字节码（`enableModernJavaSyntax = jabel`），在 GTNH 的 Java 25 + lwjgl3ify +
  Angelica 2.2.43 环境下可正常加载；渲染使用 1.7.10 传统 `RenderEntity`/`FontRenderer`
  API（Angelica 对固定管线有模拟层）。
- **实体 ID**：加速实体注册 ID 默认 `21723`，可在 `config/tiabf.cfg` 的
  `Time Accelerator Entity ID` 调整（客户端与服务端需保持一致；单人/GTNH 自动一致）。
- 渲染器在实体六个面上绘制倍率文字，如与实际观感有出入（ Angelica 字体管线下），
  可调整 `RenderTimeAccelerator` 中的 `SCALE`/`FACE_OFFSET` 常量。

## 与其他版本的差异

- 1.7.10 没有物品.inventoryTick，累积/去重逻辑改由服务器 `PlayerTickEvent` 驱动
  （`TimeTickHandler`），行为与旧版一致。
- 1.7.10 没有 `isRandomlyTicking` 方块标志，改用「方块类是否覆写 `updateTick`」反射探测
  （`RandomTickBlocks`，带缓存；同时兼容开发环境 MCP 名与正式环境 SRG 名）。
  该判断只是近似：少数仅为计划刻/邻接更新而覆写 `updateTick` 的非随机刻方块（如
  `BlockFalling`、`BlockFire`、部分红石/楼梯方块）也会被视为可加速，右键这类方块会白扣时间并生成一个无效的加速实体。
- 旧版倍率文字显示为 `2×rate`（与实际速率不符，疑似原版笔误），移植版改为显示实际倍率 `rate`。
- 旧版命令对每个瓶子分别发消息，移植版改为每条命令汇总一条消息；`removeTime` 按瓶子各自可用存量截断（比旧版更合理）。

## 许可

MIT（沿用原项目许可，版权归 Lumien231 / haoict 及贡献者所有，见 `LICENSE`）。
