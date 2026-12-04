# 发布材料（BBSMC / MC百科 / Modrinth）

这个目录是 SCP Foundation 0.1.2 的发布素材。三个平台都需要**账号登录后在网页上提交**，
这里把能提前准备的都准备好了：成品 jar、图标、各平台正文/简介、填写清单。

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

Modrinth 有公开 API，可以用脚本提交（也给出网页手工流程）：

1. 新建项目 slug 用 **`scpfoundation`**（`scp-foundation` 已被其它模组占用）；
2. 标题 `SCP Foundation`，summary 用 `modrinth-summary.txt`，正文用 `modrinth-description.md`；
3. 分类：adventure / mobs / worldgen / equipment；加载器：Forge；版本：1.20.1；
4. 许可：GPL-3.0；源码/问题链接指向本仓库；
5. 图标和截图需要**在网页的项目设置里上传**（Modrinth API 不能传图标）；
6. 上传版本 0.1.2（jar），version type 选 release，changelog 用 `release-notes-0.1.2.md`。

自动化（需要把 Modrinth 个人 token 放进环境变量）：

```powershell
$env:MODRINTH_TOKEN = '...'
./tools/publish-modrinth.ps1
```

脚本会：检查/创建项目 → 上传版本 → 打印项目地址。图标和截图仍需网页补传。

## 三个平台通用

- **游戏内截图必须有**，至少 3 张：收容区外观、地下收容室 + SCP-173、安保持礼/特遣队。清单见 `screenshots.md`。
- 同一个 jar 三个平台通用，不要重复打包。
- 版本号统一 0.1.2；SHA256 记录在 `dist/SHA256SUMS.txt`。
- 可选后室联动要在简介里注明需要 The Backrooms 1.3.1+，避免玩家用旧版本后报"队伍消失"。
