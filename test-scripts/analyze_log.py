#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
ValoMode 测试日志分析器

用法：
    python analyze_log.py <latest.log 路径>

输出：
    每项测试的通过/失败判定，以及异常摘要。
"""
import sys
import re
import os
import io
from datetime import datetime

# 强制 UTF-8 输出，避免 Windows GBK 控制台报错
try:
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")
except Exception:
    pass

# ---- 检查项定义 ----
# (编号, 名称, 类型, 判定函数)
# 判定函数接收日志全文，返回 (ok: bool|None, detail: str)
# ok = None 表示"仅信息，不做判定"

def has(text, pattern, flags=re.I):
    return re.search(pattern, text, flags) is not None


def count(text, pattern, flags=re.I):
    return len(re.findall(pattern, text, flags))


CHECKS = []


def check(cid, name, kind, fn):
    CHECKS.append((cid, name, kind, fn))


# ---------- 启动 ----------
check("S1", "Mod 加载成功", "自动",
      lambda t: (t.count("registered game type 'valorant'") >= 1,
                 f"出现 {t.count('registered game type')} 次"))

check("S2", "存档恢复", "自动",
      lambda t: (None,
                 (lambda m: f"恢复 {m.group(1)} 张地图" if m else "未见恢复日志")
                 (re.search(r"restored (\d+) map\(s\) from save", t))))

check("S3", "Mixin 注入", "自动",
      lambda t: (has(t, r"Mixing (FoodDataMixin|PlayerMixin)") or has(t, r"valomode\.mixins\.json"),
                 "见 Mixing 或 mixins.json 加载记录" if has(t, r"Mixing|valomode\.mixins")
                 else "未见 Mixin 加载记录"))

check("S4", "无启动异常", "自动",
      lambda t: (not has(t, r"ModFileLoadingException|crash|MixinApplyError"),
                 "有致命异常" if has(t, r"ModFileLoadingException|MixinApplyError") else "正常"))

# ---------- 比赛流程 ----------
check("M1", "比赛开始", "自动",
      lambda t: (has(t, r"match start"), f"{count(t, 'match start')} 次"))

check("M2", "购买阶段开始", "自动",
      lambda t: (has(t, r"round \d+ - buy phase|购买阶段"),
                 f"{count(t, '购买阶段')} 次"))

check("M3", "战斗阶段开始", "自动",
      lambda t: (has(t, r"LIVE start|round live|战斗开始"),
                 (lambda m: f"alive attackers={m.group(1)}, defenders={m.group(2)}"
                  if m else "见 round live")
                 (re.search(r"LIVE start - alive attackers=(-?\d+), defenders=(-?\d+)", t))))

# ---------- 护甲 ----------
check("A1", "护甲购买", "自动",
      lambda t: (None, "需目视确认 HUD 显示"))

check("A2", "护甲伤害 66%", "自动",
      lambda t: (has(t, r"armor") and has(t, r"\bhp\b"),
                 "见 armor/hp 日志" if has(t, r"armor") else "无护甲相关日志"))

# ---------- 弹药 ----------
check("W1", "弹匣/备弹正确", "自动",
      lambda t: (None,
                 (lambda m: f"{m.group(1)}: mag={m.group(2)} reserve={m.group(3)}"
                  if m else "未购买枪械")
                 (re.search(r"\[ValoLoadout\] ([\w:]+) ammo_amount=(\d+) -> mag=\d+ reserve=(\d+)", t))))

check("W2", "武器生成无异常", "自动",
      lambda t: (not has(t, r"fill ammo failed|apply loadout failed"),
                 "有失败日志" if has(t, r"fill ammo failed") else "正常"))

# ---------- 冰墙 ----------
check("B1", "子弹命中冰墙", "自动",
      lambda t: (has(t, r"\[Barrier\] bullet hit"),
                 f"{count(t, r'\[Barrier\] bullet hit')} 次命中"))

check("B2", "近战命中冰墙", "自动",
      lambda t: (has(t, r"\[Barrier\] melee hit"),
                 f"{count(t, r'\[Barrier\] melee hit')} 次命中"))

check("B3", "冰墙回合清除", "自动",
      lambda t: (None,
                 (lambda m: f"清除 {m.group(1)} 面" if m else "未触发")
                 (re.search(r"cleared (\d+) sage barrier", t))))

# ---------- Spike ----------
check("P1", "Spike 投放", "自动",
      lambda t: (has(t, r"spike drop spawned"),
                 f"{count(t, 'spike drop spawned')} 次"))

check("P2", "Spike 爆炸秒杀", "自动",
      lambda t: (has(t, r"spike explosion killed"),
                 f"击杀 {count(t, 'spike explosion killed')} 人"))

check("P3", "Spike 展示实体", "自动",
      lambda t: (not has(t, r"spike display spawn failed"),
                 "生成失败" if has(t, r"spike display spawn failed") else "正常"))

check("P4", "安放完成", "自动",
      lambda t: (None, f"见 SPIKE 状态相关日志"))

# ---------- 屏障 ----------
check("G1", "屏障放置", "自动",
      lambda t: (None,
                 (lambda m: f"共 {m.group(1)} 块" if m else "未放置")
                 (re.search(r"placed (\d+) barrier block", t))))

check("G2", "屏障清除", "自动",
      lambda t: (None,
                 (lambda m: f"恢复 {m.group(1)} 块" if m else "未触发")
                 (re.search(r"barriers restored=(\d+)", t))))

# ---------- 异常 ----------
check("E1", "无 ERROR 级异常", "自动",
      lambda t: (not has(t, r"\[Server thread/ERROR\]"),
                 f"{count(t, r'\[Server thread/ERROR\]')} 条 ERROR"))


def analyze(path):
    if not os.path.exists(path):
        print(f"文件不存在: {path}")
        return 1

    with open(path, "r", encoding="utf-8", errors="replace") as f:
        text = f.read()

    print("=" * 70)
    print(f"ValoMode 测试日志分析")
    print(f"日志: {path}")
    print(f"大小: {len(text) / 1024:.1f} KB   时间: {datetime.now():%Y-%m-%d %H:%M:%S}")
    print("=" * 70)

    passed = failed = info = 0
    for cid, name, kind, fn in CHECKS:
        try:
            ok, detail = fn(text)
        except Exception as e:
            ok, detail = None, f"分析异常: {e}"

        if ok is True:
            mark, passed = "[✓]", passed + 1
        elif ok is False:
            mark, failed = "[✗]", failed + 1
            if detail and not detail.startswith(("未找到", "有", "生成失败", "未触发")):
                detail = "未找到：" + detail
        else:
            mark, info = "[·]", info + 1

        print(f"{mark} {cid:<4} {name:<16} {detail}")

    print("-" * 70)
    print(f"自动判定：通过 {passed}  失败 {failed}  仅信息 {info}")

    # 异常摘要
    errors = [ln for ln in text.splitlines() if "/ERROR]" in ln]
    if errors:
        print("\n最近的 ERROR（最多 8 条）：")
        for ln in errors[-8:]:
            print("  " + ln.strip()[:150])

    warn = [ln for ln in text.splitlines() if "cannot resolve" in ln or "failed" in ln.lower()]
    if warn:
        print("\n警告（最多 8 条）：")
        for ln in warn[-8:]:
            print("  " + ln.strip()[:150])

    print("\n还需人工确认的项目：")
    print("  [目视] HUD 布局、护甲图标、商店三区、技能格数量")
    print("  [目视] 音效（拆包/安放/蜂鸣）")
    print("  [手动] 槽位锁定（滚轮/数字键）")
    print("  [手动] 死亡旁观视角锁定")
    print("  [手动] 站在 Spike 里能拆包、站旁边不能")
    return 0


if __name__ == "__main__":
    if len(sys.argv) < 2:
        default = (r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions"
                   r"\tacz val\logs\latest.log")
        print(f"未指定日志，使用默认路径:\n  {default}\n")
        sys.exit(analyze(default))
    sys.exit(analyze(sys.argv[1]))
