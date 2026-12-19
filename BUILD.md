# ValoMode 构建说明

## 结论

本机**不需要** Gradle / ForgeGradle 也能出包。已用 javac 直编成功产出：

```
mods\valomode-0.1.0.jar   13 KB
```

## 为什么不用 Gradle

ForgeGradle 首次构建要把 Minecraft 反编译 + 按 MCP 映射重编译，过程中必须联网访问
`piston-data.mojang.com`，本机该域名不通（连上即超时），所以 `gradle build` 永远卡在
`compileJava` 的下载环节。

## javac 直编流程（已跑通）

```
1) 下载 SpecialSource（走 BMCLAPI 镜像，4.6 MB/s）
   https://bmclapi2.bangbang93.com/maven/net/md-5/SpecialSource/1.11.4/SpecialSource-1.11.4-shaded.jar

2) 用官方 mappings 把 FG 缓存的 srg jar 重映射成 MCP 正式名
   java -jar SpecialSource.jar \
        -i forge_patched/.../forge-1.20.1-47.4.10_mapped_srg_1.20.1.jar \
        -o cpjars/mc_mapped.jar \
        -m mcp_repo/versions/1.20.1/6c481...-client_mappings.txt -q

3) 组装 classpath（mapped MC + Forge 子模块 + tacz + fpsmatch + 库）
   python tools/assemble_cp.py

4) 编译 + 打包
   tools/compile3.bat
   （python tools/package.py 会把资源一起打进 jar）
```

## 目录

```
valomode/
├─ src/main/java/com/yg/valomode/
│  ├─ ValoMode.java      @Mod 入口；监听 RegisterFPSMapEvent 注册 valorant 类型
│  ├─ ValorantMap.java   回合状态机 / 13 分制 / 换边 / 经济 / 套件
│  └─ ValoCommand.java   /valo start|stop|round|info|credits
├─ src/main/resources/META-INF/mods.toml
└─ tools/
   ├─ assemble_cp.py     重映射 + 组装 classpath
   ├─ compile3.bat       实际编译命令
   ├─ seed_libs.py       补 MC 库进 FG 缓存（BMCL/官方库镜像）
   └─ seed_mapped.py     生成 FG 需要的 joined/patched jar 占位
```

## 玩法

```
/fpsm map create valorant ascent from <x1> <y1> <z1> to <x2> <y2> <z2>
/fpsm team join attackers @s
/valo start
/valo info
```

规则常量在 `ValorantMap` 顶部：13 分制、12 回合换边、30s 买枪、100s 战斗、7s 间场、
初始 800 / 击杀 +200 / 胜 +3000 / 负 +1900。

## 已知限制

- 没有 Spike 安放拆除（v0.2 接 FPSMatch 的 BlastModeMap + C4）
- 商店条目需要在 FPSMatch 编辑器里手动填
- 胜负：一方团灭 → 另一方得分；时间到 → 防守方得分
