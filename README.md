# ValoMode — 给 FPSMatch 用的 Valorant 回合模式

> **v0.1.0** · MC 1.20.1 / Forge 47.4.23 / FPSMatch 1.2.5 / TaCZ
>
> 给 FPSMatch 补上一个可玩的 `valorant` 游戏类型：100 血制、13 分制、半场换边、经济系统、
> Spike、大招、商店、选角、敌人描边、死亡观战、两页结算，以及位于比赛场地之外的大厅。
> 代码和构建产物都已入库；玩法的取舍与数据都写在 `ValorantMap` / `ValoGunStats` 的常量里。

## 它是什么

FPSMatch 1.2.5 本体只有框架（地图、队伍、回合骨架、经济、商店、HUD 基础设施），
**不自带任何可玩模式** —— 这个模组补上一个 `valorant` 游戏类型。

| 功能 | 说明 |
|---|---|
| 回合制 | 先到 13 分获胜 |
| 半场 | 第 12 回合后攻守交换，同时重置经济（回 800）、连败、大招与技能 |
| 买枪阶段 | 首回合 45 秒，之后 30 秒；PvP 伤害与友伤都在此阶段禁用 |
| 战斗阶段 | 100 秒，超时防守方得分 |
| 回合间隔 | 7 秒 |
| 血量 | 100（持续校准，防止被其它 mod / 重生流程拉回 20） |
| 护甲 | 50 上限，吸收 66%；轻甲 25 / 重甲 50；靶子同样适用 |
| 经济 | 起始 800，击杀 +200，下包 +300，胜 +3000，负 1900（连败每局 +500，封顶 2900），上限 9000 |
| Spike | 安放 4 秒、拆除 7 秒、引爆 45 秒；携带者死亡会掉落；攻方可见高亮 |
| 大招 | 击杀 / 下包 / 拆包 / 吸能量球各 +1，死亡不给；每名英雄上限不同 |
| 英雄 | `jett` / `phoenix` / `sage` / `raze` / `clove`，各有技能与大招 |
| 商店 | GUI 买枪买甲，本局内可反复买；枪 / 刀 / 护甲 / 技能位 |
| 选角 | 开局 15 秒选角界面，大厅内可随时换英雄 |
| 记分板（Tab） | 透明背景 + 蓝色线框，只显示玩家名与 K/D |
| 敌人描边 | 红/青两色；**有视线才显示，不穿墙** |
| 死亡观战 | 自动跟队友，←/→ 切换，顶部显示「正在观战：XXX」 |
| 结算 | 两页：结果页（胜方 + 比分）→ 点击 / 空格 → 战绩页（K/D + 伤害，按击杀排序） |
| 大厅 | 比赛场地之外的等待区：进服即到、比赛结束自动送回、场内无限资金 |
| 训练场 | 靶子生成 / 重生 / 护甲等级；`/valo practice` 补满备弹 |
| 枪械伤害 | 按官方 100 血制逐枪校准（见下表），爆头倍率独立配置 |
| 刀 | 左键 50 / 右键 75（配置 49 × 1.5 + 基础 1） |

### 枪械伤害表

`ValoGunStats`（单颗弹丸身体伤害 / 爆头倍率）：

| 枪 | 身体 | 爆头倍率 | 一枪头 |
|---|---|---|---|
| classic | 26 | 3.0 | 78 |
| ghost | 30 | 3.5 | 105 |
| judge | 12 × 12 颗 | 3.0 | — |
| odin | 38 | 2.5 | 95 |
| operator | 150 | 1.7 | 255 |
| outlaw | 140 | 1.7 | 238 |
| phantom | 39 | 3.59 | 140 |
| sheriff | 55 | 2.89 | 159 |
| vandal | 40 | 4.0 | 160 |

TaCZ 的伤害链路有两处无法关掉的内容，所以由 `BulletAttackMixin` 在
`tacAttackEntity` 入口直接替换成官方数值：

- 内部有 1.6 倍加成（26 → 41.6）
- `head_shot_multiplier` 不生效，实际固定 1.5

关于伤害链路的取证（字节码级）见 [`docs/damage-forensics.md`](docs/damage-forensics.md)。

## 安装

依赖（`mods/` 里需要同时有）：

- Minecraft Forge 1.20.1-47.4.23
- FPSMatch 1.2.5（Forge 版）
- TaCZ
- lrtactical
- valorantx

把发布页的 `valomode-0.1.0.jar` 放进 `mods/`，启动日志出现
`[ValoMode] registered game type 'valorant'` 即成功。

## 开一局

```
# 1. 创建 valorant 地图（站在地图对角，用 F3 看坐标）
/fpsm map create valorant ascent from <x1> <y1> <z1> to <x2> <y2> <z2>

# 2. 两队加入
/fpsm team join attackers @s
/fpsm team join defenders <玩家名>

# 3. 开始
/valo start
```

规则默认值可在 `ValorantMap` 顶部常量（或 `config/valomode.json`）里改：
`roundsToWin`、`halfRounds`、`buySeconds`、`liveSeconds`、`spikeSeconds`、`startCredits`…
改完用 `/valo reload` 热加载。

## 大厅（等待区）

大厅是一场比赛场地之外的坐标。设置一次即可：

```
/valo lobby set     # 把当前脚下设为大厅原点（写入存档）
/valo lobby         # 传送回大厅
```

- 玩家**进入服务器时立即**被送到大厅（若当前没有进行中的对局）
- 比赛正常结束（某一方到 13 分）或 `/valo stop` 后，所有玩家自动回大厅
- 站在大厅里信用点自动补满 9000，可随时 `/valo agent <name>` 换英雄

## 训练场

```
/valo range add              # 把当前脚下记为一个靶位
/valo range spawn            # 生成靶子
/valo range clear            # 清空靶子
/valo range origin           # 把当前脚下设为靶场原点（靶场模式判定用）
/valo range tp               # 传送到靶场
/valo range armor 0|1|2      # 靶子护甲：无 / 轻甲 25 / 重甲 50（重新 spawn 生效）
/valo practice               # 背包里每把枪补满备弹 9999
```

## 命令一览

| 命令 | 作用 |
|---|---|
| `/valo start` | 开始比赛（先自动把在线玩家拉进对局） |
| `/valo stop` | 中止比赛并重置，所有人回大厅 |
| `/valo round` | 强制进入下一回合 |
| `/valo reload` | 热加载 `valomode.json` |
| `/valo info` | 回合数 / 阶段 / 比分 |
| `/valo lobby [set]` | 大厅传送 / 设点 |
| `/valo agent <name>` | 选英雄（大厅内随时可用）；`/valo agent list` 看已有英雄 |
| `/valo shop` | 打开商店 |
| `/valo debug <子命令>` | 调试：`live` / `kill` / `win` / `score` / `plant` / `defuse` / `revive` / `orb` / `guns` / `ult` / `credits` / `team` … |
| `/valo map` / `/valo barrier` / `/valo bombsite` / `/valo orb` / `/valo spike` | 地图与场地配置 |

其它会话标记（`ValoLog.DEBUG`）默认关闭；需要排查时在代码里打开。

## 从源码构建

仓库**不含**依赖 jar（`libs/*.jar` 已 `.gitignore`），构建前把它们从游戏的 `mods/` 目录
复制到 `libs/`：`fpsmatch.jar`、`tacz.jar`、`lrtactical.jar`、`valorantx.jar`
（`libs/README.md` 有说明）。

```powershell
$env:GRADLE_USER_HOME="D:\dsh\cache\gradle-home"
$env:JAVA_HOME="D:\mc\.minecraft\1.20.1 + fabric\runtime\java-runtime-gamma\windows-x64\java-runtime-gamma"
& "D:\dsh\downloads\gradle-8.5\bin\gradle.bat" -p D:\mc\mods\valorant\valomode build --offline
```

产物：`build\libs\valomode-0.1.0.jar`。更细的构建说明见 [`BUILD.md`](BUILD.md)。

## 仓库结构

```
valomode/
├─ build.gradle / settings.gradle   # ForgeGradle 6 + MC 1.20.1 + 本地 libs/*.jar
├─ gradle.properties                # JDK 与 GDL 路径（按本机调整）
├─ README.md / BUILD.md / 使用手册.md
├─ docs/damage-forensics.md         # TACZ 伤害链路取证
├─ snapshots/                       # 已验证可用的构建产物（用于回档）
├─ tools/                           # 映射 / 脚本工具
├─ test-scripts/
└─ src/main/
   ├─ java/com/yg/valomode/
   │  ├─ ValoMode.java              # @Mod 入口：事件、保存、恢复、大厅传送
   │  ├─ ValorantMap.java           # 回合状态机 + 经济 + Spike + 大招 + 大厅
   │  ├─ ValoCommand.java           # /valo 命令树
   │  ├─ ValoNetwork.java           # 网络包（记分板 / 选角 / 结算 / 商店）
   │  ├─ ValoHud.java               # HUD 叠层（含 Tab 记分板）
   │  ├─ ValoScoreboardScreen.java  # 计分板绘制（透明 + 蓝线框 + 蓝色字）
   │  ├─ ValoVictoryScreen.java     # 两页结算（结果页 / 战绩页）
   │  ├─ ValoShopScreen.java …      # 商店、选角等界面
   │  ├─ ValoGunStats.java          # 枪械官方伤害表
   │  ├─ ValoGunContext.java        # 事件 → 伤害 Mixin 的部位传递
   │  ├─ ValoLog.java               # 日志分级（DEBUG 开关）
   │  └─ mixin/                     # 9 个 Mixin
   └─ resources/                    # 音效、贴图、lang、mixins.json
```

## 版本与回档

- 最新发布见 **[Releases](https://github.com/gjtnap-dev/valomode/releases)**
- `snapshots/` 下保留了经测试的构建产物（例如 `valomode-0.1.0-known-good-2026-12-19-2012.jar`）
- 源码回档：`git log` 查看历史，`git checkout <commit> -- src/`

## 已知限制

- 音效：枪包 `*_display.json` 里缺失的 `put_away` 引用已移除；`clove.meddle.ready` 等来自
  第三方枪包的声音事件仍缺失（不影响运行）
- 大厅与比赛必须在同一存档/世界：`lobbyOrigin` 只是一个坐标
- 靶场的靶子用 `Zombie`（关 AI、静音、戴头盔防晒）模拟，不是独立实体

## 许可

本项目未声明开源许可；请勿在未获许可的情况下再分发。
