# SCP Foundation

SCP Foundation for **Minecraft 1.20.1 (Forge)**. Overworld containment sites, a statue that only moves when you look away, clearance ID cards, saluting guards, and a Nine-Tailed Fox squad you can send through the Backrooms.

> Secure. Contain. Protect.

---

## Features

### Containment sites in the overworld

Rare world generation (roughly 1 in 160 chunks, any overworld biome) builds a small Foundation site: a concrete hut on the surface, a ladder shaft, and an underground containment chamber. Two supply chests hold ID cards, badges, an anomaly detector, iron, food and torches.

The centre of the chamber is a glass cage with a containment pod. Approach the pod and it opens — releasing **SCP-173**.

### SCP-173

- 200 health, cannot be pushed, does not burn in daylight.
- **It does not move while any player is looking at it.** Line of sight is sampled through glass, water and leaves, so containment glass neither hides it from you nor blinds you to it.
- When nobody is watching it closes the distance extremely fast and snaps necks: 9 damage, nausea and a short blindness.
- It can be contained again by looking at it while it is caged.

### Clearance cards and salutes

Carrying an ID card in your inventory (hotbar, main inventory or offhand) grants clearance:

| Card | Clearance |
| --- | --- |
| Level 1 / 2 / 3 / 4 / 5 ID card | 1-5 |
| MTF operative badge | 4 |
| MTF commander badge | 5 |
| O5 Council card | 6 |

- Clearance 3+: Foundation guards stop, face you and **salute** (right arm raised, action-bar line, armour clink).
- Clearance 4+: Nine-Tailed Fox operatives salute too.
- Right-clicking a guard or operative salutes immediately.

### Foundation terminal and MTF dispatch

Right-click a Foundation terminal with a Level 4+ card to deploy a mixed squad: **3 Foundation guards + 3 MTF Epsilon-11 operatives**.

### Optional Backrooms integration

SCP Foundation does **not** compile against The Backrooms and does not require it. It detects it at runtime three ways: the mod list, the dimension namespace, and the block registry.

If The Backrooms **1.3.1+** is installed, a dispatched squad waits with you and deploys at your side the moment you enter a Backrooms level. Every Foundation mob carries the `thebackrooms:visitor` tag, so the Backrooms' entity sweep leaves them alone. Without The Backrooms the same terminal simply deploys a squad that patrols and fights hostiles.

### Anomaly detector

Right-click to scan: Backrooms signature, current dimension, your clearance level and any anomalies within 24 blocks.

## Commands

| Command | Permission | Description |
| --- | --- | --- |
| `/scp info` | everyone | Print mod status and run a scan |
| `/scp squad` | OP | Deploy a containment squad |
| `/scp site` | OP | Build a containment site where you stand |
| `/scp salute` | everyone | Make nearby personnel salute you |

## Requirements

- Minecraft **1.20.1**
- Forge **47.x**
- No hard dependencies. The Backrooms 1.3.1+ is optional.

## Installation

1. Install Forge 47.x for Minecraft 1.20.1.
2. Drop `scpfoundation-0.1.2.jar` into `mods/`.
3. Optional: add `thebackrooms-1.3.1.jar` for the Backrooms integration.
4. Launch. A "SCP Foundation" creative tab is added.

## Notes

- Containment sites are worldgen content: they appear in newly generated chunks, including unexplored chunks of old worlds.
- Generation is rare by design. Use `/scp site` or `/scp squad` to see the content immediately.
- This mod must be installed on both client and server.

## License and credits

- Code: **GPL-3.0-only**.
- SCP Foundation setting and SCP-173: from the [SCP Wiki](https://scp-wiki.wikidot.com/), **CC BY-SA 3.0**. This mod is not affiliated with the SCP Wiki; the Foundation is fiction.
- Source: <https://github.com/qi-cluadld/scp-foundation>

---

## 中文简介

SCP基金会模组，适用于 Minecraft 1.20.1 Forge。

主世界会随机生成收容区（约 1/160 区块）：地表混凝土小屋 → 竖井爬梯 → 地下收容室，玻璃笼里关着 **SCP-173**——你看着它，它就不动；你移开视线，它会极快地贴上来扭断脖子。

- **身份牌权限**：1~5 级身份牌、O5 议会卡、九尾狐队员/指挥官徽章。3 级以上安保持卫向你敬礼，4 级以上九尾狐队员也致意。
- **基金会终端**：4 级以上身份牌右键，部署 3 名安保 + 3 名九尾狐队员。
- **后室联动（可选）**：安装 The Backrooms 1.3.1+ 后，队伍会随你进入后室；不装也能完整游玩。
- **异常探测器**：右键扫描后室信号、维度、权限与附近异常。

命令：`/scp info`、`/scp squad`、`/scp site`、`/scp salute`。

许可：代码 GPL-3.0-only；SCP 设定 CC BY-SA 3.0（与 SCP Wiki 无官方关联）。
