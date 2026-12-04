# 发布材料（BBSMC / MC百科 / Modrinth）

这个目录是 SCP Foundation 0.1.2 的发布素材。三个平台都需要**账号登录后在网页上提交**，
这里把能提前准备的都准备好了：成品 jar、图标、各平台正文/简介、填写清单。

## 当前发布状态（0.1.2）

| 平台 | 状态 |
| --- | --- |
| Modrinth | **已提交审核**：project id `UdxgYBfz`，slug `scpfoundation`，版本 `9vnShsb0`（0.1.2，jar SHA1 与本地一致），图标已上传。审核通过后公开地址：<https://modrinth.com/mod/scpfoundation>（审核前会 404） |
| BBSMC | 待提交，文案见 `bbsmc-intro.md` |
| MC百科 | 待提交，正文见 `mcmod-body.md` |

Modrinth 发布脚本（已实测）：`tools/publish-modrinth.py`，需要 `MODRINTH_TOKEN`
（scope：PROJECT_CREATE、PROJECT_WRITE、VERSION_CREATE；不需要 USER_READ）。

```powershell
$env:MODRINTH_TOKEN = 'mrp_...'
python tools/publish-modrinth.py            # 发布 0.1.2
python tools/publish-modrinth.py --version 0.1.3
```

## 文件

| 文件 | 用途 |
| --- | --- |
| `scpfoundation-0.1.2.jar`（在项目根 `dist/`） | 上传到三个平台的成品 |
| `icon-512.png` | 平台图标（512×512） |
| `bbsmc-intro.md` | BBSMC 发布页的简介/正文 |
| `mcmod-body.md` | MC百科模组正文（含内容表、玩法、命令、FAQ） |
| `modrinth-description.md` | Modrinth 项目正文（英文为主，附中文） |
| `modrinth-summary.txt` | Modrinth 项目 summary（≤256 字符） |
| `modrinth-project.json` | Modrinth 建项目用的 JSON 元数据 |
| `modrinth-version.json` | Modrinth 上传版本用的 JSON |
| `screenshots.md` | 截图清单和规格（三个平台通用） |

自动化脚本：`tools/publish-modrinth.ps1`（需要 `MODRINTH_TOKEN` 环境变量）。

## 平台 1：BBSMC（bbsmc.net）

1. 登录后进入「发布资源 → 模组」；
2. 标题：**SCP基金会 (SCP Foundation)**
3. 简介/正文：粘贴 `bbsmc-intro.md`；
4. 标签建议：`1.20.1`、`Forge`、`冒险`、`生物`、`世界生成`、`SCP`；
5. 版本：0.1.2；运行环境：Forge；前置：无（The Backrooms 为可选联动）；
6. 上传 `scpfoundation-0.1.2.jar`、`icon-512.png`、游戏内截图；
7. 先在 `mods.toml` 里的模组 ID 是 `scpfoundation`，避免和其它 SCP 模组混淆；
8. 审核注意：BBSMC 会检查**游戏内截图**和原创/授权信息，正文里写清楚"作者本人发布，源码在 GitHub"。

## 平台 2：MC百科（mcmod.cn）

1. 登录后提交模组收录（或编辑已有同名条目）；
2. 中文名：**SCP基金会**；英文名：**SCP Foundation**；缩写：**SCP**；
3. 运行环境：Forge；适用版本：1.20.1；
4. 作者：DeepSeek & You；许可：代码 GPL-3.0-only，设定 CC BY-SA 3.0；
5. 模组正文：粘贴 `mcmod-body.md` 全文；
6. 上传图标 `icon-512.png`、封面/截图；
7. 正文里已有"常见问题"与"版权与致谢"，MC百科审核对这两块比较友好。

## 平台 3：Modrinth（modrinth.com）

Modrinth 已经提交完成了（见上方状态表）。以后发新版本：

1. 打包新 jar（`gradlew build`），把新的 `release-notes-x.y.z.md` 放进本目录；
2. `$env:MODRINTH_TOKEN = 'mrp_...'`，然后跑 `python tools/publish-modrinth.py --version x.y.z`。

手工流程（备用）：新建项目 slug 用 **`scpfoundation`**（`scp-foundation` 已被别人占用）；
分类 adventure / mobs / worldgen；Forge + 1.20.1；许可 GPL-3.0-only。
图标已随项目创建一起上传（`icon-512.png`）。

## 三个平台通用

- **游戏内截图必须有**，至少 3 张：收容区外观、地下收容室 + SCP-173、安保持礼/特遣队。清单见 `screenshots.md`。
- 同一个 jar 三个平台通用，不要重复打包。
- 版本号统一 0.1.2；SHA256 记录在 `dist/SHA256SUMS.txt`。
- 可选后室联动要在简介里注明需要 The Backrooms 1.3.1+，避免玩家用旧版本后报"队伍消失"。
