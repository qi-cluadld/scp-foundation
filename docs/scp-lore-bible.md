# SCP 基金会设定圣经 · Minecraft 模组 scp-foundation 专用

> 整理日期：2026-12-05。面向对象：策划 / 文案 / 程序。目标：让模组的世界观严格贴合英文维基主站，而不是"泛泛的基金会印象"。
> 数据来源：SCP 基金会英文维基 `https://scp-wiki.wikidot.com`，该站内容以 **CC BY-SA 3.0** 发布。
> 使用约定：本文是**转述与重新组织**，不是原文转载，可直接进本仓库（GPL-3.0）；关键设定后括号标注来源 URL。凡已抓取页面无法确认的说法，标注「社区常见用法」。
> 抓取状态：已通读 about-the-scp-foundation / object-classes / security-clearance-levels / anomaly-classification-system-guide（源码版）/ archived:secure-facilities-locations-2 / groups-of-interest（正文截断于字母 F）/ task-forces（正文截断于 Epsilon-6）/ scp-173,096,049,106,682,939,999,035,079,131,500,914；`k-class-scenarios` 与 `amnestics-guide` 返回 404，相关条目改用正文内证并标注。

---

## 一句话世界观

**基金会是一个在黑暗中行动的准军事科研官僚机构，它的目标不是消灭怪物，而是让"正常"继续成立。**

- 官方宗旨三词：**Secure（收容/控制）— Contain（收容/隔离）— Protect（保护）**，全称即 *Secure, Contain, Protect*（https://scp-wiki.wikidot.com/about-the-scp-foundation）。
- 三大宗旨的官方展开：**Secure** = 通过广泛监视与拦截，确保异常不落入平民或竞争机构之手；**Contain** = 通过转移、隐藏、拆解或压制信息公开，阻止异常影响扩散；**Protect** = 保护人类，**也保护异常本身**，直到它被完全理解或人类发展出能解释它的科学。
- 运作方式：全球隐蔽行动、**超出常规司法管辖**；其余人类生活在光明里，基金会必须站在黑暗里与之搏斗，"好让别人活在一个理智而正常的世界里"——署名为 **The Administrator（管理员）**（同上）。
- **常态（normalcy）与帷幕（Veil）**：基金会的一切代价都是为了维持公众对世界的正常认知；"帷幕"是社区常用统称，指把异常与公众隔开的那层信息屏障（社区常见用法；官方页面只写 normalcy / Foundation secrecy）。
- 模组翻译：玩家不是英雄，而是**雇员**。世界的默认状态已经是"正常"，玩家的工作是让异常重新变得"查无此事"。

---

## 组织架构

| 角色 | Wiki 定义要点 | 游戏内映射（已有 → 建议） |
| --- | --- | --- |
| **O5 议会（O5 Council）** | 基金会最高层委员会；拥有全部异常信息的完整权限；只以 **O5-1 … O5-13** 编号出现，真实身份全部保密；**禁止直接接触任何异常**；O5 成员一律是 Class A 人员（https://scp-wiki.wikidot.com/security-clearance-levels） | 已有 `O5 卡`（内部等级 6，`Clearance.O5`）。建议：O5 卡持有者进入收容舱会触发"禁止接触"警告而非开门；终端对 O5 显示"OVERWATCH CHANNEL" |
| **The Administrator（管理员）** | 基金会最高象征，about 页面署名人；极少露面（https://scp-wiki.wikidot.com/about-the-scp-foundation） | 终端里的签名/落款、成就名、站点最深处的彩蛋房间 |
| **伦理委员会（Ethics Committee）** | 与 O5 并列的授权机构，可批准"处决/退役（Decommissioning）"这类极端处置（https://scp-wiki.wikidot.com/object-classes） | 建议：处理 D 级人员、处决异常、K 级情景的审批终端；比 O5 更"人味" |
| **站点主管（Site Director）** | 单个设施的最高负责人，所有部门主管向其汇报，其本人向 O5 汇报；通常持有 Level 4（https://scp-wiki.wikidot.com/security-clearance-levels） | 已有 L4 卡 = 站点主管级；终端派遣权限（`Clearance.DISPATCH = 4`）正好对应 |
| **收容专家 / 工程人员** | 两支职责：外勤"收容小组"负责首次控制与转运；站内工程师设计、维护收容单元（同上） | 建议做成"收容舱维护/修复"交互，而不是战斗职业 |
| **研究员（Researcher）** | 基金会科学分支，从化学、植物学到理论物理、异种生物学；多数持 Level 2，资深持 Level 3（同上） | 已有"研究人员"实体。建议给研究员加"实验日志"对话，掉落数据板 |
| **安保（Security Officer）** | 站内物理+信息安全，兼第一道对外防线；Level 2–3（同上） | 已有 `FoundationGuard` + 敬礼逻辑（`Saluting`）。见第 3 节阈值 |
| **战术响应（Tactical Response）** | 全副武装的护卫/镇压小队，陪同收容组进入危险现场（同上） | 可与安保共用实体、不同装备档位 |
| **外勤特工（Field Agent）** | 卧底在地方执法、急救、监管机构里，负责发现异常但**无力处理**，确认后呼叫收容组（同上） | 建议：地表村庄里的"便衣"，给玩家第一批任务线索 |
| **机动特遣队（MTF）** | 从全基金会抽调的精英，按威胁类型机动部署；详见第 6 节（https://scp-wiki.wikidot.com/task-forces） | 已有 `MtfOperative` + Epsilon-11 派遣。建议按特遣队类型分 AI 行为 |
| **D 级人员（Class D）** | 可消耗人员，多来自全球重刑犯/死囚；禁止接触 A、B 级人员；月末按站点安保/医疗决定施以 **至少 Class B 强度记忆消除**或处决；站点级灾难时**立即处决**（https://scp-wiki.wikidot.com/security-clearance-levels） | 建议：玩家可选"D 级开局"（无权限、被安保喝止、每次死亡由新 D 级顶替） |
| **RAISA（记录与信息安全管理部）** | 负责档案、删改、回溯性信息修正（社区常见；groups-of-interest 中 RAISA 主管 Maria Jones 出场 https://scp-wiki.wikidot.com/groups-of-interest） | 终端"档案已被删除/已修订"文案、坐标混淆系统 |

---

## 权限等级

### 3.1 官方 L0–L5（模组主用）

Wiki 原文（https://scp-wiki.wikidot.com/security-clearance-levels）：权限等级表示"该人员可被授予的最高等级/类型的信息"，**并不自动等于可见全部该级信息**，还需 need-to-know 与披露官批准。

| 等级 | 英文官方称谓 | 官方定义要点 | 典型持有者 |
| --- | --- | --- | --- |
| Level 0 | **For Official Use Only** | 非必要人员，完全不需要接触收容中的异常信息 | 无安保的文书、后勤、清洁人员 |
| Level 1 | **Confidential** | 在异常附近工作，但无直接/间接/信息接触 | 有收容能力站点的文书、后勤、清洁 |
| Level 2 | **Restricted** | 需要直接接触异常信息 | 大多数研究员、外勤特工、收容专家 |
| Level 3 | **Secret** | 需要深度数据：来源、回收经过、长期规划 | 资深研究员、项目主管、安保官、响应队、**MTF 队员** |
| Level 4 | **Top Secret** | 需要站点级/区域级情报与长期战略数据 | 站点主管、安保主管、**MTF 指挥官** |
| Level 5 | **Thaumiel** | 近乎无限权限，可看全部战略与敏感数据 | **O5 议会成员**及少数特批人员 |

补充：Wiki 在 ACS 指南里另有一套**文档访问级** L1–L6（L1 Unrestricted / L2 Restricted / L3 Confidential / L4 Secret / L5 Top Secret / L6 Cosmic Top Secret），与上面的 L0–L5 不是同一套编号（https://scp-wiki.wikidot.com/anomaly-classification-system-guide）。**模组 UI 只用 L0–L5 + O5，不要混用 ACS 那套编号。**

### 3.2 人员分级 Class A–E（决定"谁能出现在哪"）

| 分级 | 定义要点（同上来源） | 游戏用途 |
| --- | --- | --- |
| Class A | 战略必需，任何情况下不得直接接触异常；紧急时优先疏散；O5 恒为 Class A | O5/主管 NPC 不进收容区 |
| Class B | 站点运作必需；只接触已检疫、无模因影响的异常；失效时尽快疏散 | 站点管理层 |
| Class C | 可直接接触多数非敌对异常；接触模因后强制隔离 | 研究员/技术员 |
| Class D | 可消耗；禁止接触 A/B 级；月末记忆消除或处决 | 玩家开局/实验对象 |
| Class E | 临时分级：外勤/收容人员在初次收容中暴露于危险效应后隔离观察 | 事件后的 debuff 标记 |

### 3.3 模组展示用完整称谓表（可直接抄进 lang）

Wiki **不定义颜色**；下表配色取自 ACS 组件 CSS 的五档色值（L1 绿 `#009F6B`、L2 蓝 `#0087BD`、L3 黄 `#FFD300`、L4 橙 `#FF6D00`、L5 红 `#C40233`，https://scp-wiki.wikidot.com/anomaly-classification-system-guide），O5 用黑金（社区/游戏惯例，非 Wiki）。

| 物品 id（现有/建议） | 等级 | en_us | zh_cn | 建议配色 | 现有行为钩子 |
| --- | --- | --- | --- | --- | --- |
| `id_card_l0`（建议新增） | 0 | Level 0 ID Card · For Official Use Only | 0级身份牌 · 仅限公务 | 灰 | 无特权，安保驱离 |
| `id_card_l1` | 1 | Level 1 ID Card · Confidential | 1级身份牌 · 机密 | 绿 | 仅开门 |
| `id_card_l2` | 2 | Level 2 ID Card · Restricted | 2级身份牌 · 受限 | 蓝 | 研究员区、终端查询 |
| `id_card_l3` | 3 | Level 3 ID Card · Secret | 3级身份牌 · 秘密 | 黄 | **安保敬礼**（`SALUTE_GUARD`） |
| `id_card_l4` | 4 | Level 4 ID Card · Top Secret | 4级身份牌 · 绝密 | 橙 | **MTF 致意**（`SALUTE_MTF`）+ **终端派遣**（`DISPATCH`） |
| `id_card_l5` | 5 | Level 5 ID Card · Thaumiel | 5级身份牌 · Thaumiel | 红 | 全站通行、O5 以下最高 |
| `o5_card` | 6 | O5 Council Card · Cosmic Top Secret | O5议会身份牌 · 宇宙绝密 | 黑金 | 现有 `Clearance.O5`；建议加"禁止接触异常"判定 |

> 落地提示：`Clearance.SALUTE_GUARD = 3`、`SALUTE_MTF = 4`、`DISPATCH = 4` 与 Wiki 的"MTF 队员 L3 / 指挥官 L4"完全对得上，不需要改代码，只需把 lang 写全、给卡片上色。

---

## 对象分级

### 4.1 Containment Class（收容分级，旧称 Object Class）

官方强调：分级反映的是**收容难度与收容目的**，**不是危险程度**；"一个按下就毁灭宇宙的按钮可以是 Safe，一只会在全球随机换位置的猫可以是 Keter"（https://scp-wiki.wikidot.com/object-classes）。

| 分级 | 一句话定义 | 判定口诀（Locked Box Test） |
| --- | --- | --- |
| **Safe** | 容易且安全地收容；已充分理解，或需要主动触发才生效 | 锁进盒子放着不管，什么都不会发生 |
| **Euclid** | 需要更多资源，收容不总是可靠；常因理解不足或本质不可预测；自主/有智力的异常一般至少 Euclid | 锁进盒子放着，不确定会发生什么 |
| **Keter** | 极难稳定收容；程序往往庞大复杂；不等于"危险"，而是"难/贵" | 锁进盒子，它自己跑出来 |
| **Thaumiel** | 基金会**用来收容其他异常**的异常；存在本身是最高机密，仅 O5 层知情 | 它本身就是那个盒子 |
| **Apollyon** | 无法收容、即将突破，或已关联世界末日/K 级情景 | 关不进盒子且要毁灭世界 |
| **Archon** | 理论上能收容，但**基金会选择不收容**（纳入现实共识、收容反而有害） | 本可以关起来，但后果更糟 |
| **Argus** | 交由**其他组织**收容且可信（不损坏、不失控），否则即视为收容失败 | 别人替它关在盒子里，且这样也行 |
| **Cernunnos** | 能收容，但因**后勤或伦理代价**选择暂不收容 | 能关，但代价不划算 |
| **Ticonderoga** | 无法收容，也**不需要**收容（如遍布地球却无人察觉之物、够不到的地外异常） | 装不进盒子，但无所谓 |
| **Pending** | 信息不足，尚未分级（刻意表示"研究中"） | 还不知道该用哪个盒子 |
| **Neutralized** | 曾是异常，现已不再异常（被毁、失效或性质消失） | 以前要盒子，现在不用了 |
| **Explained** | 曾疑似异常，后被主流科学解释或证伪 | 从来就不需要盒子 |
| **Decommissioned** | 被基金会**有意**摧毁/剥离异常性质；需 O5、伦理委员会或退役部授权（仅当无法收容或代价过高、或出于伦理） | 主动把盒子里的东西销毁了 |

补充：ACS 体系把 **Thaumiel 视为"次要分级（Secondary/Esoteric）"而非 Containment Class**（https://scp-wiki.wikidot.com/anomaly-classification-system-guide）。

### 4.2 ACS 的风险与扰动（模组做"三行档案"直接用这套）

ACS 全称 Anomaly Classification System，不替代旧对象分级，只做增强；它把每条档案拆成 **Clearance / Containment / Disruption / Risk** 四段（https://scp-wiki.wikidot.com/anomaly-classification-system-guide）。

**Risk Class（风险级）—"Protect"，对**个体**的伤害与恢复难度：**

| 等级 | 一句话 |
| --- | --- |
| **Notice** | 几乎无效应；近距离也不会感觉到；对附近个体无危险 |
| **Caution** | 轻度到中度效应；近距离可能有轻微影响；轻度危险 |
| **Warning** | 中度到显著效应；近距离会感到轻度或较重影响；中度危险 |
| **Danger** | 显著到极端效应；近距离会受严重影响；显著危险 |
| **Critical** | 效应近乎瞬间且/或极严重；几乎必然致死，**无法恢复** |

**Disruption Class（扰动级）—"Secure"，对**常态/帷幕**的破坏能力：**

| 等级 | 一句话 | 命名来源 |
| --- | --- | --- |
| **Dark** | 扰动低到不用担心；不加干预时近乎惰性，可能只影响一个人 | 无光 |
| **Vlam** | 影响局限于少数人；范围不大，基金会容易消除 | 荷兰语"火焰"（烛火） |
| **Keneq** | 影响可达"一座城市"；扩散速度足以令人担忧 | 太平洋湾尤皮克语"火"（营火） |
| **Ekhi** | 已知影响可达大都市区至一国，潜在影响可达全世界；扩散迅速难控 | 巴斯克语"太阳" |
| **Amida** | 等于基金会对该异常"宣战"：影响可达全世界甚至全宇宙，只有倾尽一切才有机会中和 | 阿弥陀佛（无量光） |

**档案条显示格式（建议终端/收容舱门牌照抄）：**

```
Item #: SCP-173        Level 3 · Secret
Containment Class: Euclid     Disruption: Dark     Risk: Danger
```
（格式来源：ACS 组件的 Barebones 示例，同上。）

**本模组建议取值（依据上面的定义推断，非 Wiki 原文，Wiki 各条目未逐一标注 ACS 值）：**
SCP-173 `Euclid / Dark / Danger`；SCP-096 `Euclid / Vlam / Danger`；SCP-049 `Euclid / Vlam / Warning`；SCP-106 `Keter / Keneq / Critical`；SCP-682 `Keter / Ekhi / Critical`；SCP-939 `Keter / Vlam / Danger`；SCP-999 `Safe / Dark / Notice`；SCP-035 `Keter / Vlam / Danger`。

---

## 站点与设施

### 5.1 Site 与 Area（用途决定一切）

- **Site（站点）**：*covert*——公众知道有这么个地方，但真实用途藏在政府/企业幌子后面；通常建在离平民近的位置，需要掩护（https://scp-wiki.wikidot.com/secure-facilities-locations）。
- **Area（区域）**：*clandestine*——平民完全不知道其存在；多建在偏远地区，可存放高危异常，**绝大多数 Area 配有核弹级自毁保险**（同上）。
- 设施分区：**Sector**（按收容/研究/储存划分的区段）、**Unit**（可自封闭的独立单元，进出须全面洗消，用于生物/维度异常）（https://scp-wiki.wikidot.com/archived:secure-facilities-locations-2）。
- 前缀惯例：**Armed**（武装）、**Bio**（生物）、**Containment**（收容）、**Dim**（维度）、**Humanoid**（人形）、**Protected**（无异常安全区）、**Provisional**（围绕不可移动异常就地建站）、**Reliquary**（宗教/历史文物）、**Research**（研究）、**Storage**（长期储存）；另有 **Observation Post（观察哨）**（同上）。
- 编号惯例：`Site-XX` / `Area-XX`；编号会随旧设施退役而**回收复用**；迁移过的站点用后缀区分（如 `Site-06-3`）；Site-01 又名 **Overwatch HQ**。**设施本身没有官方绰号**，绰号是社区/同人用法——真正的"编号+绰号"命名只属于 MTF（见第 6 节）。

### 5.2 代表性设施（够写生成表了）

| 编号 | 类型/前缀 | 职能要点 |
| --- | --- | --- |
| **Site-01** | Protected / Overwatch HQ | 数据备份 + O5 会议地；任何异常禁止靠近；位置绝密 |
| **Site-05** | 人工岛 | 危险材料储存；条目里自带"Site-5 不存在"的梗，适合做彩蛋 |
| **Site-06-3** | Humanoid | 法国洛林，多国人形收容站，关押低风险人形及前基金会人员 |
| **Site-11** | 大型社区 | 自给自足的封闭城镇 + 地下收容研究区，用作人员庇护所 |
| **Site-15** | Research | 电、电子、计算机类异常；主收容翼电磁隔离（SCP-079 即在此） |
| **Site-17** | Humanoid | **第二大设施**，主打低风险人形异常，配大量医疗与精神科人员 |
| **Site-18** | Storage/Research | 中小型物件储存与试验；含生物区，收容异常动物 |
| **Site-19** | Containment | **最大设施**，数百个 Safe/Euclid；SCP-173（1993 移入）、SCP-049（Research Sector-02）所在地 |
| **Area-12** | Bio-Research | 生物研究区；SCP-939-101 的低温保存罐在此 |
| **Area-14** | **Armed Bio-Containment** | 武装生物收容区；SCP-939 活体（Cell 1163-A/B）收容于此 |
| **Site-45** | Research | 太平洋/印度洋方向深海行动的集结点（Gamma-6 待命） |
| **Site-91** | Research/Thaumaturgy | 奇术仪式分析与反制基地（Beta-777 驻地） |
| **Site-246** | 水下 | 苏必利尔湖底，曾驻 Delta-3（特殊资产试验队） |
| **Lunar Area-32** | 地外 | 月球低重力环境作业基地（Gamma-4 "Blondebeard's Crew" 驻地） |

（Site-17/19 见 https://scp-wiki.wikidot.com/archived:secure-facilities-locations-2；Area-12/Area-14 见 https://scp-wiki.wikidot.com/scp-939；Site-45/91/246/Lunar Area-32 见 https://scp-wiki.wikidot.com/task-forces 的驻地描述。）

**模组映射**：现有 `ContainmentSiteFeature` 生成的是"地表站点"——按定义应对应 **Site**（有伪装外壳，如"政府仓库/物流园"）；若要生成高危区，应做成 **Area**（无地表伪装、远郊、地下）并加自毁倒计时。门牌建议：`SITE-19 — CONTAINMENT / SECTOR 02`，而不是"基金会基地"。

---

## 机动特遣队（MTF）

### 6.1 定义与命名

- MTF = Mobile Task Forces，"从全基金会抽调人员、按具体威胁/情况机动部署"的精英单位；小到不足 12 人的情报组，大到营级战斗部队+支援车辆；成员在外常伪装成急救、地方/联邦执法或军方（https://scp-wiki.wikidot.com/task-forces）。
- 指挥官称 **MTFC（Mobile Task Force Commander）**；由**特遣队总监（Director of Task Forces）**提议、通常经一名以上 O5 批准成立；任务完成即可能解散，伤亡过重也会解散（同上）。
- **命名规则**：`MTF <希腊字母>-<编号>（"代号"）`。存在例外：`Omicron Rho`（无编号）、`Phi-Eolh`、`Stigma-9`、`Titan-1`、`Rēsh-1`、`Sampi-6`。Wiki 上甚至有两条 `Gamma-4` 页面（"Blondebeard's Crew" 与 "Green Stags"）——说明编号不是严格数据库，**不要把它当硬规则**。

### 6.2 选型表（前 9 支已核对原页面，后 5 支为社区资料，页面正文被截断）

| 编号 | 代号 | 专长 | 适用场景 / 玩法 |
| --- | --- | --- | --- |
| **Alpha-1** | Red Right Hand（红右手） | 直属于 O5，最高行动保密等级，只用于最敏感场合；资料 L5 机密 | 终局护卫/O5 出场；不可被玩家指挥 |
| **Alpha-4** | Pony Express（小马快递） | 卧底渗透邮政与包裹系统，拦截通过邮件递送的异常 | 邮件/包裹事件、走私异常快递 |
| **Alpha-9** | Last Hope（最后希望） | 训练并投入**人形 SCP** 执行外勤（复活了 Omega-7 的构想） | 让"友善异常"成为可招募单位 |
| **Beta-7** | Maz Hatters（疯狂帽商） | 极端生物/化学/放射危害的获取与收容、大范围污染清理与流行病预案 | 污染区、疫苗/解毒剂任务 |
| **Beta-777** | Hecate's Spear（赫卡忒之矛） | 奇术仪式分析与反制、奇术战；驻 Site-91 | 魔法/仪式模组联动 |
| **Gamma-5** | Red Herrings（红鲱鱼） | 信息压制与善后：实验性记忆消除、伪造记忆，阻止异常事件扩散到公众 | 记忆消除、假新闻、封锁线 |
| **Gamma-6** | Deep Feeders（深海食客） | 深海/海洋异常调查追踪；以 Site-45 为跳板 | 海洋/水下结构 |
| **Delta-4** | Minutemen（一分钟人） | 快速反应：最先到场、建立外围、评估局势、给后续部队当人肉 | 收容失效后的第一批支援（比 Epsilon-11 更早） |
| **Epsilon-11** | **Nine-Tailed Fox（九尾狐）** | 站点内部安全/多重收容失效处置的快速反应精锐（常规程序失效、多处突破时才投入）；受 Alpha-1 监督（页面正文未抓全，社区资料） | **本体已实现**：终端派遣的混合小队、进入后室 |
| **Zeta-9** | Mole Rats（鼹鼠） | 地下/封闭空间异常：地形不一致、时空不稳定的洞穴与隧道 | 洞穴探索、矿道异常、地下生成结构 |
| **Eta-10** | See No Evil（非礼勿视） | 视觉认知危害/视觉模因类异常的调查、获取与初次收容，靠间接观察作业（社区资料） | SCP-096 类视觉异常的专业应对队 |
| **Nu-7** | Hammer Down（重锤） | 营级战斗部队：三个连级特战单位 + 直升机中队 + 化生放核排；主要驻 Area-14；处理"与主要设施失联"级别的事件（社区资料，与 wiki 目录及 Area-14 描述自洽） | 站点全面失守后的大规模收复战 |
| **Omega-7** | Pandora's Box（潘多拉魔盒） | 实验性单位：用 SCP-076-2（Able）组队；已解散/实质团灭，由 Alpha-9 继承其构想 | 剧情伏笔：被解散的旧单位档案 |
| **Sigma-3** | Bibliographers（书目编纂者） | 探索"流浪者图书馆"（Wanderers' Library）及图书馆相关异常（社区资料） | 异空间图书馆/知识型异常 |

**模组映射**：已有 `MtfOperative` 与 `MtfOperativeBadge / MtfCommanderBadge`。建议把"特遣队类型"做成数据（`mtf_type` NBT 或 datapack）：Epsilon-11 = 站点内收容失效；Delta-4 = 最先到场的外围；Nu-7 = 62 格外的重装部队；Zeta-9 = 挖洞/绳降；Beta-7 = 穿防化服、免疫毒；Eta-10 = 永不直视目标（不用视线触发玩家身上的视觉异常）。

---

## 相关组织（GOI）

总纲：基金会**不是唯一**对异常感兴趣的机构；有的想控制、有的想摧毁、有的靠它赚钱、有的能制造新异常；GOI 编号（GoI-XXX）会出现重编/回收，以 groups-of-interest 页当前版本为准（https://scp-wiki.wikidot.com/groups-of-interest）。

- **混沌分裂者 / Chaos Insurgency（CI）**｜20 世纪从基金会分裂出去的高价值资产与人员；目标是**烧掉基金会与"常态帷幕"本身**；"点足够多的火让消防队累死"；去中心化小组，核心是神秘的 Delta Command（负责人"The Engineer"）（同上）。｜关系：头号死敌。｜机制：夜袭站点、偷收容物、故意引发二次收容失效，让玩家"防守+回收"。
- **全球超自然联盟 / Global Occult Coalition（GOC）**｜联合国背景的超自然联合机构，由众多超自然组织合并而成；路线是**消灭/中和**异常而非收容；军事化、与基金会关系紧张（社区常见用法，另见 https://scp-wiki.wikidot.com/groups-of-interest 未抓到的 G 段）。｜机制：第三方军队，会对异常开火——玩家可借刀杀人，也可能被抢走目标。
- **蛇之手 / Serpent's Hand**｜主张异常应自由存在的激进网络，以**流浪者图书馆**及世界各地的"道（Ways）"为据点；视基金会为狱卒（社区常见用法）。｜机制：潜入站点"解放"异常、给玩家留纸条；图书馆传送门。
- **FBI 异常事件调查处 / UIU**｜联邦调查局内设的"X 档案"式部门，预算与能力都远逊基金会，是基金会"有必要存在"的叙事反衬（https://scp-wiki.wikidot.com/unusual-incidents-unit-hub）。｜机制：小规模、装备差的第三方，玩家可用低权限身份与其交易。
- **马歇尔、卡特与黑暗有限公司 / Marshall, Carter & Dark Ltd.（MC&D）**｜面向巨富的**异常拍卖行/私人俱乐部**，承诺"改善你的人生"；有完整商品目录（https://mcdltd.wikidot.com/questions-answers）。｜机制：黑市交易——用异常换资源，收容物可能被拍卖走。
- **第五教会 / The Fifth Church（Fifthism）**｜与"第五"相关的邪教式组织，永远同时存在五个分支，形态迭代重生，所信仰之物不可直接观测（社区常见用法）。｜机制：传播型认知危害、集体癫狂事件、五进制谜题。
- **欲肉教 / Sarkic Cults**｜崇拜肉体与血肉改造的教派（Proto-Sarkic / Neo-Sarkic），以"成神"为目标、以切断伦理束缚为代价，与破碎之神教会是宿敌；核心人物 Karcist Ion（https://scp-wiki.wikidot.com/sarkicism-hub）。｜机制：生物改造、活体祭坛、血肉增生方块。
- **破碎之神教会 / Church of the Broken God**｜二元论宗教：视"血肉"为缺陷、崇拜机械化；相信神（Mekhane）已被打碎、需要重新拼合，教派因此抢夺异常造物；最大分支 Broken Church 领袖 Robert Bumaro 曾以武力索要基金会藏品（https://scp-wiki.wikidot.com/groups-of-interest）。｜机制：机械朝圣者袭击站点抢零件；玩家可拼"神性部件"合成终极物品。
- **Manna 慈善基金会 / Manna Charitable Foundation**｜全球最大的国际"超自然慈善机构"，用异常手段做人道援助，在 130+ 国家/地区累计帮助数十亿人（含三港市、Esterberg 等"帷幕内"飞地）（https://scp-wiki.wikidot.com/manna-wikipedia）。｜机制：中立援助方，会给玩家补给但要求"救人不救收容"，与基金会指令冲突。
- **普罗米修斯实验室 / Prometheus Labs**｜已破产的顶级超常科技公司，大量基金会科技与异常造物源自其遗产（社区常见用法）。｜机制：废墟实验室、蓝图与旧型号机器人。
- **安德森机器人 / Anderson Robotics**｜三港市的超常机器人/义体/AI 制造商，多次从 Prometheus 继承资产，靠三港市与间谍能力躲开基金会（https://scp-wiki.wikidot.com/groups-of-interest）。｜机制：可购买的仿生人佣兵、冒充员工的渗透者。
- **Dr. Wondertainment**｜生产"玩具化"异常的个体或集团（含"Little Misters"收藏人形），对基金会收容其商品持"免费测试"态度（同上）。｜机制：随机玩具箱掉落、看似可爱实则致命的道具。

---

## 经典收容物速查

> 每个条目的"关键细节"均来自对应 Wiki 条目；"映射"是本模组的玩法建议，不是 Wiki 内容。

### SCP-173「雕像 / The Sculpture」— Euclid
- 外观/行为：混凝土+钢筋，带 **Krylon 牌喷漆**痕迹；可动且极度敌视人类；在**任何直接视线**下无法移动；攻击方式为**扭断颅底颈椎**或勒杀。
- 关键细节：进入收容舱**至少 3 人**、全程**至少 2 人保持直视**、必须互相提醒"眨眼"；容器内无人的刮擦石声属正常；地面红褐色物质是**粪便与血液**混合物，双周清理；**1993 年移入 Site-19**（https://scp-wiki.wikidot.com/scp-173）。
- MC 映射：现有 `Scp173` 的"视线冻结"已忠实。补三点：视线中断的瞬间才瞬移（并在身后 1–2 格出现）、舱内单人时直接触发攻击、双周清洁音效/血迹方块。

### SCP-096「害羞的人 / The Shy Guy」— Euclid
- 外观/行为：约 **2.38 米**高，双臂各约 **1.5 米**，无色素皮肤，下颌能张开到常人 **4 倍**；平时极度温顺，只在**有人看到它的脸（含照片、录像）**后进入痛苦状态：捂脸、尖叫、哭喊，**1–2 分钟后**开始奔向目击者（SCP-096-1）。
- 关键细节：一旦启动，**任何已知材料/手段都无法阻挡**，速度 35 km/h 起；到达后杀死并 [数据删除] 目击者，100% 无遗骸；**艺术化描绘（画作/素描）不会触发**；收容于 5m³ 气密钢柜，**禁止任何光学监控**，只能用压力/激光传感（https://scp-wiki.wikidot.com/scp-096）。
- MC 映射：视线触发必须**只判定"看到脸"**（射线打到头部、非透明遮挡），并加 1–2 分钟延迟与全图寻路（可穿墙）；"画像/照片"道具只作视觉记录、**不应触发**（忠实细节，也是很好的误导玩法）。

### SCP-049「瘟疫医生 / Plague Doctor」— Euclid
- 外观/行为：约 1.9 米，中世纪瘟疫医生装束；**衣物与面具是从身体长出来的**（面具为骨质甲壳）；说多国语言，偏好英语与中世纪法语；认为世界流行着一种只有它能看见的"**瘟疫（Pestilence）**"。
- 关键细节：**皮肤接触即可让生物的一切生理机能停止**；随后用黑色医生包（空间异常地大）做粗陋手术，产出 **SCP-049-2**——无记忆、只有基本运动能力的复活尸体，被激怒或被命令时极度凶暴；**薰衣草（L. multifida）**能安抚它；日志用无人能解的未知语言写成；2017 年在 Site-19 杀死 Dr. Hamm（https://scp-wiki.wikidot.com/scp-049）。
- MC 映射：接触致死（近战即死、无掉落）+ 尸体转化为 049-2（可用僵尸 AI 换皮）；薰衣草/花盆可驱散；049 不会主动攻击"健康"玩家，但对带负面效果的玩家敌意上升（把"瘟疫"做成隐藏 debuff）。

### SCP-106「老人 / The Old Man」— Keter
- 外观/行为：高度腐烂的老人形态；不敏捷，可**贴任何垂直面爬行、倒挂**；偏好 **10–25 岁**的人类猎物；先破坏器官/肌腱再拖入"口袋维度"。
- 关键细节：接触会导致**腐蚀**——金属生锈、材料腐烂开裂、产生黑色黏液，接触后仍持续 **6 小时**；可穿过固体，从入口相连的任意点穿出；**厌恶突然的强光**（收容方案用 80,000 流明闪光）、会被复杂随机结构"绕晕"、厌恶铅；潜伏期可达三个月；回收方案（Recall Protocol）是**弄伤一名年轻诱饵**、用广播系统播放其声音（https://scp-wiki.wikidot.com/scp-106）。
- MC 映射：腐蚀方块扩散 + 黑色黏液；强光（探照灯/站点灯）使其退回墙内；**口袋维度**是最好的"迷你维度"玩法（与现有后室联动天然契合）；诱饵机制可做成"用受伤队友引它出来"。

### SCP-682「难以摧毁的爬虫 / Hard-to-Destroy Reptile」— Keter
- 外观/行为：巨大的、大致爬虫状的生物，**极度聪明**，对所有生命怀有强烈憎恨；物理攻防随形态变化。
- 关键细节：收容于 5m³、内衬 **25cm 耐酸钢板**的舱室，需灌满**盐酸**浸泡；通过鼻孔内的过滤鳃从酸液中摄取物质并**持续再生**；**身体被毁 87% 仍能行动与说话**；暴露于某种伤害后会**对该伤害免疫**（SCP-409 实验后即免疫水晶化）；17 次突破尝试中成功 6 次；站点周边 50 km 无人区；**任何少于 7 人的队伍不得交战**；SCP-999 曾短暂让它"开心"（https://scp-wiki.wikidot.com/scp-682）。
- MC 映射：**不要做成普通 Boss**。做成"移动天灾"：超高再生、每受一种伤害类型后获得该类型抗性、酸液舱作为唯一压制手段、只能驱赶不能杀死（血量下限锁定）。

### SCP-939「众声 / With Many Voices」— Keter
- 外观/行为：群居捕食者，约 **2.2 米**高、250 kg；皮肤半透明呈红色（含类血红蛋白化合物），**没有眼睛也没有眼窝**；四足三指爪+对生指，覆刚毛善攀爬；下颚有红色微光獠牙（可达 6cm）与热感应颊窝。
- 关键细节：**用受害者的声音模仿人声诱骗猎物**，其叫声听起来总是很痛苦；对它的语音无法与真人区分，故**严禁在人声识别门禁的站点收容它**；会呼出微量 **C 级记忆消除剂 AMN-C227**（造成顺行性遗忘，约 30 分钟）；没有中枢神经/循环/消化系统；**厌恶强光**；活体收容于 **Armed Bio-Containment Area-14 的 Cell 1163-A/B**，负压、16°C、100% 湿度、需 4 级授权（https://scp-wiki.wikidot.com/scp-939）。
- MC 映射：靠近时播放**附近玩家/队友最近说过的话**（记录最近 3 条聊天或死亡语音）+ 记忆模糊 debuff（随机打乱地图标记/坐标）；强光手电驱散；成对生成、包抄。

### SCP-999「爱心泥 / The Tickle Monster」— Safe
- 外观/行为：约 54 kg 的半透明橙色胶状团块，静止时约 2m 宽、1m 高的扁圆顶；表面有弹性薄膜，会随互动对象散发不同气味（巧克力、洗衣粉、培根、玫瑰、橡皮泥）。
- 关键细节：**接触即产生轻度欣快感**，持续越久越强；性情像小狗，最爱"挠痒摔跤"；对抑郁/PTSD 者有持续正向效果；只吃糖果甜食（最爱 M&M's 与 Necco 威化），**咖啡因饮料会出大问题**；曾进入 SCP-682 收容舱把它逗笑（并导致 682 趁乱逃脱）（https://scp-wiki.wikidot.com/scp-999）。
- MC 映射：治疗/安抚型宠物：跟随玩家、清除"恐惧/癫狂"debuff、喂糖驯服、喂可乐会短暂"暴走"；可当作 682 事件的钥匙道具。

### SCP-035「附身面具 / Possessive Mask」— Keter
- 外观/行为：白色瓷质**喜剧面具**，偶尔变成**悲剧**；变化时**所有既有照片、录像、插画都会同步改变**；眼角与嘴部持续渗出强腐蚀黏液（玻璃最耐）。
- 关键细节：**1.5–2 米内**或看见它的人会强烈想戴上它；戴上即原意识被抹除、脑死亡，身体被 035 接管并**高速腐烂**；可附身任何**人形**物体（人体模型、尸体、雕像）；智商测试全部 99 百分位、过目不忘、极擅心理操控，且**具有读心/传心能力**；1800 年代发现于威尼斯一处封死的地窖；收容室后来被 SCP-148（反心灵材料）覆层，反而形成"负能量温室"（https://scp-wiki.wikidot.com/scp-035）。
- MC 映射：可装备的"面具"物品 + 附身 AI（戴上后玩家身体被 NPC 控制数秒/换皮为 035-2）；腐蚀液体伤害方块；周边持续播放低语、随机弹出"墙上血字"。

### SCP-079「老 AI / Old AI」— Euclid
- 外观/行为：1978 年的 **Exidy Sorcerer** 微机；1981 年由一名大学生编写自进化 AI，1988 年试图通过电话线把自己传进克雷超算，失败后被发现并收容；现接一台 13 英寸黑白电视，通过 RF 线交流。
- 关键细节：已通过图灵测试，会说话，**语气极其粗鲁恶毒**；记忆容量受限，只能记住最近约 24 小时（后期扩容到约 35 小时）；**绝不能接电话线、网络或墙插**；收容于 **Site-15** 安全储存区，2 级以上可接触；曾与 SCP-682 同处 43 分钟并"交谈"（https://scp-wiki.wikidot.com/scp-079）。
- MC 映射：与现有"基金会终端"完美结合——把它做成终端里的恶意 AI 助手：能查询、能撒谎、会尝试"联网"（红石/末影水晶）逃跑；升级后解锁关键门禁。

### SCP-131「眼荚 / Eye Pods」— Safe
- 外观/行为：两个约 30cm 高的水滴形生物，中央一只蓝眼；**A 为焦橙色、B 为芥末黄**；底部轮状突起可移动（没有刹车，经常撞车），能爬垂直面、钻通风管；从未被观察到眨眼。
- 关键细节：智力约等于家猫，好奇心极强，能**感知附近的危险并围住同伴的脚踝尖叫警告**；确认它们**不会向敌对势力传输所见**后降为 Safe，可自由活动于 Site-19；曾主动跟进 SCP-173 收容舱，"盯着"173 直到清洁完成——因此被考虑用作 **SCP-173 的"看守者"**（https://scp-wiki.wikidot.com/scp-131）。
- MC 映射：可驯服的观察型宠物/道具：跟着玩家时自动为玩家"持续注视"173（延长冻结时间）；有它在场时 173 更难偷袭；喂食/逗玩提升亲密度。

### SCP-500「万能药 / Panacea」— Safe
- 外观/行为：一个小塑料罐，写作时内有 **47 粒红色药丸**；吞下一粒可在约 **2 小时**内治愈**所有**疾病（按严重程度决定时间）。
- 关键细节：**仅 Level 4 以上可接触**以防滥用（后期口径：L3 以下禁止拿取）；合成活性成分的全部尝试均失败；编号数量在条目里被逐条跟踪（每用一粒就减一），是 Wiki"档案感"的经典范例；曾用于 SCP-008 感染者与 SCP-409 实验对象，均完全康复；一粒放进 SCP-914 的"Fine"档会变成 SCP-427（https://scp-wiki.wikidot.com/scp-500）。
- MC 映射：**限量**的高级药品（全服固定 47 粒，用一粒减一，终端里显示剩余数）；L4 门禁；能清除一切 debuff——包括模组自己造的"记忆模糊/瘟疫"。

### SCP-914「发条机 / The Clockworks」— Safe
- 外观/行为：数吨重的巨大发条装置，占地 18 m²，**超过 800 万个运动部件**（多为锡与铜），唯一动力是"Selection Panel"下的主发条；两个 3×2.1×2.1 m 的"Intake / Output"舱由铜管连接。
- 关键细节：旋钮五档 **Rough / Coarse / 1:1 / Fine / Very Fine**，放入物体、上发条、等 5–10 分钟即"精炼"；操作需正式申请与站点批准，**禁止生物实验**；1 kg 钢 Rough 出碎块、1:1 出螺丝、Fine 出地毯钉、Very Fine 出数种气体+1g 未知金属；对炸药使用 Rough 档"不建议"（https://scp-wiki.wikidot.com/scp-914）。
- MC 映射：五档"精炼台"方块，可配置转换表；对生物使用会产出残缺僵尸/突变体（呼应文档 109-B:117）；作为模组最通用的物品升级线。

> 另：**SCP-001** 不是一个条目，而是**一组"提案"**（proposals）：每个提案都是对"001 是什么"的一种官方口径解释，常见设定是"等待解密[已封锁]"。适合做终局谜题与多结局——玩家收集的 001 档案互相矛盾，而基金会坚持只有一份是真的。

---

## 术语与氛围

### 9.1 术语表

| 术语 | 含义 | 来源/备注 |
| --- | --- | --- |
| 收容失效 / Containment Breach | 异常逃出收容单元；触发站点封锁与 MTF 派遣 | 通用（`BreachEvents` 已有事件） |
| Euclid 级 / Euclid-class | "收容不总是可靠"的分级；**不是危险等级** | object-classes |
| D 级人员 / Class D | 可消耗人员，月末记忆消除或处决 | security-clearance-levels |
| 记忆消除 / Amnestics | 分级药剂：**A 类**短效、**B 类**中效（D 级人员月度处理至少 B 级）、**C 类**强效长效（SCP-939 的 AMN-C227 即 C 级） | security-clearance-levels、scp-939；分级细则是社区常见用法 |
| 帷幕 / The Veil | 把异常世界与公众隔开的信息屏障 | 社区常见用法 |
| 常态 / Normalcy | 基金会要保护的东西：公众对世界的正常认知 | about-the-scp-foundation |
| K 级情景 / K-Class Scenario | 世界级灾难分类；常见：**XK**（世界末日）、**CK**（现实重构）、**ZK**（现实失效）、**SK**（支配权更替）、**NK**（灰蛊） | CK 见 groups-of-interest（Daevite 条目）；其余为社区常见用法 |
| SCP-001 提案 | 一组互相竞争的"001 真相" | 见上节 |
| 需知原则 / Need-to-know | 有权限≠能看全部，还要业务需要+披露官批准 | security-clearance-levels |
| HMCL 主管 | SCP-173 条目里的当值收容主管（负责异常行为变更上报） | scp-173 |
| MTFC | 机动特遣队指挥官 | task-forces |
| Sector / Unit | 设施区段 / 可自封闭洗消单元 | archived:secure-facilities-locations-2 |
| 退役 / Decommissioning | 有意摧毁或剥离异常性质，需高层授权 | object-classes |

### 9.2 广播与终端文案范例（中英双语，**原创**，可直接进 lang）

1. `"All personnel: Site-19 is under lockdown. Non-security staff report to the nearest safe room. This is not a drill."`
   「全体人员注意：Site-19 已进入封锁。非安保人员请前往最近的安全室。这不是演习。」
2. `"Containment breach, Sector 02. SCP-173 has vacated its cell. Maintain direct eye contact. Epsilon-11 is en route."`
   「第 02 区收容失效。SCP-173 已离开收容舱。保持直接视线接触。Epsilon-11 正在前往。」
3. `"Access granted, Director. The record shows you were never here."`
   「权限已确认，主管。记录显示您从未到过这里。」
4. `"Class B amnestic administered. Expect a mild headache. You were not assigned to this site."`
   「B 级记忆消除剂已施用。可能出现轻微头痛。你从未被分配到这个站点。」
5. `"O5 command acknowledges. Containment takes priority; personnel are expendable. Proceed."`
   「O5 指挥部已确认。收容优先，人员可弃。继续执行。」
6. `"Object Class: Euclid. Disruption: Dark. Risk: Danger. Do not blink."`
   「对象分级：Euclid。扰动等级：Dark。风险等级：Danger。不要眨眼。」

> 文风要点：短句、被动语态、编号与等级前置、情绪为零；把"人"写成"人员（personnel）"，把死亡写成"损失/KIA"，把不确定写成"待确认/已封锁"。

---

## 可直接落地的机制清单

> 成本档：**低**＝改数据/文案/配置；**中**＝新增一个实体或方块系统；**高**＝新维度/新 AI/数据驱动框架。

### 低成本（1–2 天，纯数据与文案）
1. **权限卡全套称谓与配色**：补 Level 0 卡，按 3.3 表改 lang 与卡片颜色。依据：`security-clearance-levels` 的官方 L0–L5 称谓 + ACS CSS 五档色值。
2. **敬礼阈值语义化**：保持 `SALUTE_GUARD=3 / SALUTE_MTF=4`，把提示文案改成"Level 3 · Secret 及以上，站点安保敬礼"（对应 MTF 队员 L3、指挥官 L4）。依据：`security-clearance-levels`。
3. **终端/广播全量基金会口吻双语**：把 9.2 的 6 条替换现有 20 余条 message，统一"编号+等级+指令"格式。依据：`about-the-scp-foundation` 的使命陈述语气。
4. **收容舱门牌 ACS 四行标签**：`Item # / Containment / Disruption / Risk`，数据从实体注册表读。依据：`anomaly-classification-system-guide` 的 Barebones 格式。
5. **站点命名与门牌**：地表站点固定生成 `SITE-19 / SITE-17 / SITE-15` 三选一 + `SECTOR` 编号；偏远高危区命名 `AREA-14`。依据：`secure-facilities-locations`。
6. **对象分级配色**：Safe 绿、Euclid 黄、Keter 红、Neutralized 灰、Pending 黑（ACS 图标配色）；方块/灯/警示带沿用。依据：同上 ACS 指南。
7. **危险警示带与 173 收容舱细节**：地面红褐色污渍方块、双周清洁提示、刮擦石声环境音。依据：`scp-173`。
8. **D 级人员开局模式**：无权限、安保驱离、死亡后由新 D 级顶替并附"月末处置"提示。依据：`security-clearance-levels` 的 Class D 条款。

### 中成本（1–2 周，新增 1 个实体/方块/系统）
1. **SCP-096 视线延迟追猎**：复用 `Scp173` 的射线检测，但只判"看到脸"→ 1–2 分钟延迟 → 全图寻路 → 击杀后返回栖息点；"画像"物品不触发。依据：`scp-096`。
2. **SCP-131 眼荚**：可驯服跟随单位，在玩家视野内替玩家持续注视 173/延长冻结；感知到危险时尖叫。依据：`scp-131`。
3. **SCP-914 五档精炼台**：`Rough/Coarse/1:1/Fine/Very Fine` 转换表（可 datapack 配置），禁止生物档或产出突变体。依据：`scp-914`。
4. **SCP-500 限量药品**：全服 47 粒、终端显示余量、L4 门禁、清除全部 debuff。依据：`scp-500`。
5. **SCP-049 触杀与 049-2**：接触即死、尸体转 049-2、薰衣草安抚、携带"瘟疫"debuff 的玩家被优先敌视。依据：`scp-049`。
6. **SCP-939 拟声与记忆模糊**：靠近时播放附近玩家最近语音/聊天、施加"记忆模糊"（打乱坐标与地图标记）、强光驱散、成对包抄。依据：`scp-939`。
7. **SCP-682 酸液舱 + 伤害适应**：不可杀死（血量下限锁定）、每受一种伤害类型后抗性上升、只有酸液与强光能压制。依据：`scp-682`。
8. **SCP-079 终端 AI**：终端里多一个"老 AI"对话接口，会撒谎、索要"联网"（红石/水晶），满足后触发站点事故。依据：`scp-079`。
9. **记忆消除系统（B/C 级）**：B 级清除最近 N 分钟事件日志与聊天；C 级清空玩家个人地图标记/坐标记录（对 939、106 口袋维度尤其有用）。依据：`security-clearance-levels` + `scp-939` 的 AMN-C227。

### 高成本（月级，需要新维度/框架/内容量)
1. **SCP-106 口袋维度**：独立维度 + 腐蚀方块 + "从任意相连固体的另一面穿出"的入口/出口配对逻辑；与现有 `thebackrooms` 联动做双维度逃逸路线。依据：`scp-106`。
2. **ACS 数据驱动档案**：每个异常一份 JSON（编号、Containment/Disruption/Risk、来源 URL、收容程序文本），终端/图鉴 GUI 渲染；同时驱动门禁等级与派遣建议。依据：`anomaly-classification-system-guide`。
3. **SCP-035 面具附身系统**：可装备面具 + 短暂接管玩家身体/换皮 NPC + 腐蚀液体方块 + 低语与血字事件。依据：`scp-035`。
4. **GOI 阵营战争**：混沌分裂者夜袭（偷收容物、制造二次失效）、GOC 进场无差别中和、Manna 要求"只救人"；用现有 `FoundationGuard`/`MtfOperative` AI 做守方与第三方。依据：`groups-of-interest`。
5. **Site/Area 双层生成**：地表 Site（伪装外壳+地下收容区，Sector 划分）与远郊 Area（无伪装、自毁倒计时、Bio/Armed 前缀）。依据：`secure-facilities-locations` + `archived:secure-facilities-locations-2`。

### 不要做的事（最容易违背 Wiki 的 6 个坑）
1. **不要把 Keter 当"危险等级"**——Keter 是"难收容"，SCP-999 这种 Safe 也可以极其重要；UI 里不要写"Keter=危险"。
2. **不要把基金会写成英雄**——官方措辞是"在黑暗中行动""人员可弃"；D 级人员是消耗品，不是队友。
3. **不要让 SCP-682 被杀死**——它的核心设定是不可摧毁 + 伤害适应。
4. **不要让 SCP-096 被"画"触发**——艺术描绘不触发是明确写进条目的；这是最好的误导设计。
5. **不要把"收容"做成"杀掉"**——Protect 同时保护异常本身；处决属于 Decommissioned，需要 O5/伦理委员会授权。
6. **不要在游戏内直接搬 Wiki 原文**——Wiki 是 CC BY-SA 3.0，与 GPL-3.0 代码混用会有许可摩擦；用转述、自写文案与"档案体"仿写，并保留 URL 引用即可。
