# ValoMode — 给 FPSMatch 用的 Valorant 回合模式

> 现状：**MVP v0.1**。提供 gametype `valorant`，回合流程 / 换边 / 经济 / 开局装备已实现；
> Spike 安装拆除与 FPSMatch 商店界面属于 v0.2。

## 它是什么

FPSMatch 1.2.5 本体只有框架（地图、队伍、回合骨架、经济、商店、HUD 基础设施），
**不自带任何可玩模式**——BlockOffensive 才注册 `cs` / `csdm`。
这个模组补上一个 `valorant` 游戏类型。

规则（可在 `ValorantMap` 顶部常量里改）：

| 项 | 默认值 |
|---|---|
| 胜利分数 | 先到 13 分 |
| 半场 | 12 回合后攻守交换 |
| 购买阶段 | 30 秒 |
| 战斗阶段 | 100 秒 |
| 回合间隔 | 7 秒 |
| 初始信用点 | 800 |
| 击杀奖励 | +200 |
| 回合胜利 | +3000 |
| 回合失败 | +1900 |

回合判定（MVP）：一方全灭 → 另一方得分；时间耗尽 → 防守方得分。

## 安装

1. 把 `valomode-0.1.0.jar` 放进 `mods/`（和 fpsmatch、tacz 同目录）。
2. 启动游戏，日志出现 `[ValoMode] registered game type 'valorant'` 即成功。

## 在 Valorant 地图上开局（以 Ascent 为例）

```
# 1. 进存档，站在地图一角
/fpsm map create valorant ascent from <x1> <y1> <z1> to <x2> <y2> <z2>

# 2. 两队加入（先加入的人进 attackers）
/fpsm team join attackers @s
/fpsm team join defenders @p

# 3. 开始比赛
/valo start
```

其它命令：

```
/valo info             # 回合数、阶段、比分
/valo round            # 强制进入下一回合
/valo credits <玩家> <数量>
/valo stop             # 重置比赛
```

## 已知限制（v0.1）

- 没有 Spike：胜负靠全歼/超时，攻方的目标区尚未接入（v0.2 接 FPSM 的 `BlastModeMap` + C4）
- 商店为空：FPSMatch 商店需要地图作者用编辑器填条目，本版只做了信用点结算
- 出生点：使用 `/fpsm` 的队伍出生点配置；未配置时玩家留在原地
- 客户端 HUD 只同步了 gametype，比分板用 FPSMatch 自带面板

## 目录

```
valomode/
├─ build.gradle / settings.gradle   # ForgeGradle 6 + MC 1.20.1 + 本地 fpsmatch.jar
├─ libs/fpsmatch.jar                # 编译期依赖（不打包进 jar）
└─ src/main/java/com/yg/valomode/
   ├─ ValoMode.java                 # @Mod 入口，监听 RegisterFPSMapEvent 注册类型
   ├─ ValorantMap.java              # 回合状态机 + 经济 + 套件
   └─ ValoCommand.java              # /valo 命令
```

重新构建（依赖都在 D 盘，不写 C 盘）：

```powershell
$env:GRADLE_USER_HOME="D:\dsh\cache\gradle-home"
$env:JAVA_HOME="D:\mc\java\java21"
& "D:\dsh\downloads\gradle-8.5\bin\gradle.bat" -p D:\mc\mods\valorant\valomode build
```
