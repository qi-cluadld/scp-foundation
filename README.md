# SCP Foundation（SCP基金会）

Minecraft **1.20.1 Forge** 模组：基金会在地表之下建造收容区，九尾狐特遣队追着异常走，
而通行权限决定谁会向你敬礼。

> Secure. Contain. Protect.

- 源码 / 问题反馈：[GitHub](https://github.com/qi-cluadld/scp-foundation)
- 环境：Minecraft 1.20.1 + Forge 47.x（唯一硬依赖）
- 可选联动：The Backrooms 1.3.1+（不装也能完整游玩）
- 发布材料（BBSMC / MC百科 / Modrinth 文案与截图清单）：[docs/publish/](docs/publish/README.md)

## 是什么

- 主世界会**随机生成收容区**：混凝土地堡 → 竖井 → 地下收容室，玻璃牢笼里躺着
  **SCP-173**。靠近收容舱它就会开舱，然后开始"眨眼游戏"——你看着它，它就不动。
- **身份牌 / 权限系统**：1~5 级身份牌、O5 议会身份牌、九尾狐队员与指挥官徽章。
  携带 3 级以上身份牌时，基金会安保持卫会停下脚步向你敬礼；4 级以上时，
  九尾狐队员也会向你致意。
- **基金会终端**：用 4 级以上身份牌右键终端，会派遣一支混合队伍
  （3 名安保持卫 + 3 名九尾狐队员）。队伍会待命，等你进入后室时跟着你一起穿过去；
  所有基金会生物都带 `thebackrooms:visitor` 标签，后室那边不会把它们当成野生生物清掉
  （需要 The Backrooms 1.3.1 及以上）。
- **后室联动（可选，非硬依赖）**：
  - 运行时检测 `thebackrooms` 模组是否存在（`ModList` + 维度命名空间 + 方块注册表三重检测）；
  - 检测到后室维度时，派遣的队伍会**主动进入后室**；
  - 没装后室也完全能玩，只是队伍改成就地巡逻。
- **异常探测器**：右键扫描——后室信号、当前维度、你的权限等级、附近异常实体数量。

## 权限等级

| 等级 | 物品 | 效果 |
| --- | --- | --- |
| 1~2 | 1级 / 2级身份牌 | 收容区翻箱底能找到 |
| 3 | 3级身份牌 | 安保持卫开始向你敬礼 |
| 4 | 4级身份牌、九尾狐队员徽章 | 可操作基金会终端派遣队伍；九尾狐敬礼 |
| 5 | 5级身份牌、九尾狐指挥官徽章 | 同上 |
| 6 | O5 议会身份牌 | 最高权限 |

## 命令

- `/scp info` — 状态与异常扫描
- `/scp squad` — 立刻派遣一支队伍（需要 OP）
- `/scp site` — 在你脚下生成一座收容区（需要 OP，方便测试）
- `/scp salute` — 让附近所有基金会人员向你敬礼

## 构建

需要 JDK 17。和兄弟项目 The Backrooms 共用本机的 Gradle / ForgeGradle 离线缓存：

```bash
./gradlew build --offline
```

产物在 `build/libs/scpfoundation-0.1.0.jar`。

无头冒烟测试（会生成一座收容区并检查收容舱）：

```bash
./gradlew runServer --offline -x downloadAssets \
  -Dscp.selftest=true -Dscp.selftest.exit=true
```

## 与 The Backrooms 的关系

本模组**不编译依赖** The Backrooms，也不需要它。检测全部在运行时完成，代码集中在
`com.scpfoundation.common.backrooms.BackroomsCompat`：

1. `ModList.get().isLoaded("thebackrooms")` —— 模组在不在；
2. 维度命名空间是否为 `thebackrooms` —— 玩家/队伍是不是站在后室里；
3. 注册表里有没有 `thebackrooms:yellow_wallpaper` —— 独立于元数据的第二重证明。

另外两个模组约定了一个公开的实体标签 **`thebackrooms:visitor`**：后室的刷怪清理会跳过带这个
标签的生物（标签存在实体 NBT 里，跨维度也还在），所以基金会队伍进后室不会被误删。这个标签
对其它模组同样开放。

因此两个模组可以各装各的；一起装时，用终端召唤的队伍会待命，等你穿进后室时跟着一起过去
（如果队伍走散，会再派一队 Epsilon-11 增援）。

## 版权

- 代码：GPL-3.0-only
- SCP 基金会设定与 SCP-173：来自 [SCP Wiki](https://scp-wiki.wikidot.com/)，CC BY-SA 3.0
- 与 SCP Wiki 无官方关联；"SCP基金会"是虚构创作，不是现实组织

## 致谢

DeepSeek & You。
