# SCP Foundation 0.2.0 · Wiki 设定对齐

Minecraft 1.20.1 Forge。Secure. Contain. Protect.

这一版的主要内容是：**按 SCP Wiki 的世界观重做设定层**，而不是继续堆功能。

## 新增

### 对象分级（ACS）
- 引入 Wiki 的 **Anomaly Classification System**：每份档案都有
  `Containment Class / Disruption Class / Risk Class` 三项（Safe、Euclid、Keter、Thaumiel、
  Apollyon……；Dark、Vlam、Keneq、Ekhi、Amida；Notice、Caution、Warning、Danger、Critical）。
- 终端和异常探测器都按 Wiki 格式显示：`Item #: SCP-173  Euclid / Dark / Danger`。
- 分级只表示**收容难度**，不代表危险程度——和 Wiki 口径一致。

### 站点档案（Site / Sector）
- 每座收容站点现在有编号：`Site-19 / Site-17 / Site-15 / Site-11 / Site-64`，
  配 `SECTOR XX` 与设施类型（CONTAINMENT / HUMANOID / RESEARCH / PROTECTED / STORAGE）。
- 编号由区块坐标决定，同一地点永远是同一座站点；终端打印设施档案，Level 2 才能读，
  Level 3 才能读异常条目。
- 收容舱里关的异常由档案决定：**SCP-173、SCP-096、SCP-049、SCP-939** 四选一
  （939 成对放出）。开舱即触发**收容失效广播**与 Epsilon-11 增援。

### 新收容物
- **SCP-096「害羞的人」**（Euclid / Vlam / Danger）：只判定"看到脸"；先尖叫痛苦 10 秒，
  再进入狂暴直线追击，撞墙拆墙，直到目击者死亡才平静。看画/照片不触发（Wiki 明确设定）。
- **SCP-049「瘟疫医生」**（Euclid / Vlam / Warning）：接触即致死，把尸体转化为 **SCP-049-2**；
  只对带负面效果的玩家有敌意；丁香/牡丹/玫瑰丛可安抚。
- **SCP-049-2**：复活尸体，无记忆、基础运动能力、受命时凶暴。
- **SCP-939「众声」**（Keter / Vlam / Danger）：无眼、靠声音与热感应猎食；会重复玩家
  在附近说过的原话（聊天栏里和真人一模一样）；攻击附带 C 级记忆消除剂（AMN-C227）；
  强光下退走。

### 相关组织（GOI）
- **混沌分裂者**（Chaos Insurgency）：约 1/4 的收容失效现场会出现，攻击基金会人员与玩家。

### 权限与称谓
- 权限卡改用 Wiki 官方称谓：0 级 For Official Use Only、1 级 Confidential、2 级 Restricted、
  3 级 Secret、4 级 Top Secret、5 级 Thaumiel、O5 Cosmic Top Secret。
- 新增 **0 级身份牌**；身份牌 tooltip 显示完整称谓。
- 敬礼阈值与 Wiki 的"MTF 队员 Level 3、指挥官 Level 4"一致（未改动）。

## 说明

- 设定整理见 `docs/scp-lore-bible.md`（约 380 行，60 处 Wiki 来源链接）。
- Wiki 内容为 CC BY-SA 3.0，模组内文案均为转述/自写，未直接搬运原文。
- 与 SCP Wiki 无官方关联。

## 安装

1. Minecraft 1.20.1 + Forge 47.x；
2. 把 `scpfoundation-0.2.0.jar` 放进 `mods/`；
3. 可选：`thebackrooms-1.3.1.jar` 解锁后室联动。

想快速看站点：`/scp site`；想直接看收容失效：找到站点后靠近收容舱。
