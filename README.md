# SCP Foundation（SCP基金会）

Minecraft **1.20.1 Forge** 模组：基金会在地表之下建造收容站点，收容舱里关着 Wiki 上的经典异常，
九尾狐特遣队在收容失效时赶到，而通行权限决定谁会向你敬礼。

> Secure. Contain. Protect.

- 源码 / 问题反馈：[GitHub](https://github.com/qi-cluadld/scp-foundation)
- 环境：Minecraft 1.20.1 + Forge 47.x（唯一硬依赖）
- 可选联动：The Backrooms 1.3.1+（不装也能完整游玩）
- 设定来源：`docs/scp-lore-bible.md`（整理自 [SCP Wiki](https://scp-wiki.wikidot.com/)）
- 发布材料（BBSMC / MC百科 / Modrinth 文案与截图清单）：[docs/publish/](docs/publish/README.md)

## 是什么

- **收容站点**：主世界随机生成混凝土地堡 → 竖井 → 地下收容室。每座站点有一份
  **设施档案**：`Site-19 / Site-17 / Site-15 …` + `SECTOR 编号` + 收容舱里关的是谁，
  用终端读取。站点编号由区块坐标决定，同一个地方永远是同一座站点。
- **收容舱**：靠近就会开舱——放出来的是档案里那个异常，不是固定的一个。
  开舱即触发**收容失效广播**：站点名、Sector、异常编号、应对程序，同时派 Epsilon-11 增援；
  约 1/4 的概率会有**混沌分裂者**趁乱来偷东西。
- **Wiki 经典异常**（每个都有独立的 ACS 档案与行为）：
  - **SCP-173**（Euclid / Dark / Danger）：被任何直接视线看着就不能动；视线一断就瞬移贴近，
    近身扭断颈椎。
  - **SCP-096**（Euclid / Vlam / Danger）：只看它的**脸**才触发。先尖叫、捂脸、痛苦 10 秒，
    然后进入狂暴——高速直线追击，撞到墙就把墙拆了，直到目击者死掉才平静下来。
    看画、看照片不算（Wiki 明确规定，故意保留）。
  - **SCP-049**（Euclid / Vlam / Warning）：皮肤接触即致死，然后把尸体"治愈"成
    **SCP-049-2**。它只对身上带负面效果（它眼里的"瘟疫"）的玩家有敌意，丁香/牡丹/玫瑰丛
    能安抚它。
  - **SCP-049-2**：无记忆、只有基本运动能力的复活尸体，被激怒时极度凶暴。
  - **SCP-939**（Keter / Vlam / Danger）：没有眼睛，靠声音和热感应猎食。你在它附近说过的话，
    过几秒会用"你自己的名字"在聊天栏里重复一遍；被它打中会吃 **C 级记忆消除剂（AMN-C227）**，
    画面和方向感一起乱掉。强光会让它退走。
- **身份牌 / 权限系统**：0~5 级身份牌（Wiki 官方称谓：For Official Use Only / Confidential /
  Restricted / Secret / Top Secret / Thaumiel）、O5 议会身份牌、九尾狐队员与指挥官徽章。
  3 级以上安保会停下脚步向你敬礼；4 级以上九尾狐队员也会向你致意。
- **基金会终端**：右键读取设施档案（Level 2 以上才能看全文，Level 3 才能看异常条目）；
  4 级以上可派遣混合队伍（3 名安保 + 3 名九尾狐）。队伍待命，进入后室时跟着一起穿过去。
- **异常探测器**：右键扫描——后室信号、当前维度、权限全称、附近每个异常的 ACS 一行式
  （如 `SCP-173  Euclid / Dark / Danger`）。
- **后室联动（可选，非硬依赖）**：运行时三重检测 `thebackrooms`；检测到就派队伍进后室；
  所有基金会生物都带 `thebackrooms:visitor` 标签，后室刷怪清理不会误删它们。

## 对象分级（ACS）

| 异常 | 收容分级 | 扰动 | 风险 | 收容程序（终端可读） |
| --- | --- | --- | --- | --- |
| SCP-173 | Euclid | Dark | Danger | 至少 3 人进入，2 人全程直视并互相提醒眨眼 |
| SCP-096 | Euclid | Vlam | Danger | 禁止任何光学监控，只用压力/激光传感 |
| SCP-049 | Euclid | Vlam | Warning | 无防护接触致命；薰衣草气味安抚 |
| SCP-049-2 | Euclid | Dark | Warning | 无记忆、仅基本运动能力，受命时凶暴 |
| SCP-939 | Keter | Vlam | Danger | 负压 16°C、4 级授权、禁用人声门禁 |
| SCP-682 | Keter | Ekhi | Critical | 酸液浸泡、25cm 耐酸钢衬里、少于 7 人不得交战（档案已入库，实体暂未生成） |

> Keter 是"难收容"，不是"危险"——Wiki 的口径，模组 UI 里也这么写。

## 权限等级

| 等级 | Wiki 称谓 | 物品 | 效果 |
| --- | --- | --- | --- |
| 0 | For Official Use Only | 0级身份牌 | 无特权，档案被拒 |
| 1 | Confidential | 1级身份牌 | 收容区翻箱底能找到 |
| 2 | Restricted | 2级身份牌 | 可读站点评级档案 |
| 3 | Secret | 3级身份牌 | 安保敬礼；可读异常条目 |
| 4 | Top Secret | 4级身份牌、九尾狐队员徽章 | 终端派遣；九尾狐致意 |
| 5 | Thaumiel | 5级身份牌、九尾狐指挥官徽章 | 同上 |
| O5 | Cosmic Top Secret | O5 议会身份牌 | 最高权限 |

## 命令

- `/scp info` — 状态与异常扫描（ACS 行）
- `/scp squad` — 立刻派遣一支队伍（需要 OP）
- `/scp site` — 在你脚下生成一座收容站点并打印设施档案（需要 OP，方便测试）
- `/scp salute` — 让附近所有基金会人员向你敬礼

## 构建

需要 JDK 17。和兄弟项目 The Backrooms 共用本机的 Gradle / ForgeGradle 离线缓存：

```bash
./gradlew build --offline
```

产物在 `build/libs/scpfoundation-0.2.0.jar`。

无头冒烟测试（生成收容站点、检查收容舱/档案/实体注册）：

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

## 版权

- 代码：GPL-3.0-only
- SCP 基金会设定与收容物：来自 [SCP Wiki](https://scp-wiki.wikidot.com/)，CC BY-SA 3.0；
  模组内文案均为转述/自写，未直接搬运 Wiki 原文
- 与 SCP Wiki 无官方关联；"SCP基金会"是虚构创作，不是现实组织

## 致谢

DeepSeek & You。
