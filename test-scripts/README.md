# 测试脚本说明

这个文件夹存放每次功能修改后的**可执行测试脚本**，按对话主要内容命名。

## 文件命名规则

```
YYYYMMDD-主要改动内容.md
```

例：
- `20261212-护甲图标与HUD重构.md`
- `20261210-Spike爆炸与旁观锁定.md`

## 配套工具

| 文件 | 用途 |
|---|---|
| `analyze_log.py` | 日志分析器，自动判断测试项通过/失败 |

## 使用流程

1. 打开最新的测试脚本 `.md`，按顺序执行
2. 每项都有「操作」「预期」「判定方式」三栏
3. 做完后，把游戏的 `latest.log` 复制到 `logs/` 目录
4. 运行分析器：

```powershell
python "D:\mc\mods\valorant\valomode\test-scripts\analyze_log.py" "D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions\tacz val\logs\latest.log"
```

5. 分析器输出通过/失败清单，把手动观察到的视觉问题一起反馈

## 日志位置

```
D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions\tacz val\logs\latest.log
```

## 判定标记

- `[自动]` 脚本可判定（靠日志）
- `[目视]` 需要你看屏幕确认
- `[手动]` 需要你操作后观察结果
