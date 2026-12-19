# -*- coding: utf-8 -*-
"""生成 javac 需要的 cp.txt / srcs.txt（避免 Windows 命令行长度限制与 argfile 转义问题）。"""
import os, glob

ROOT = r"D:\mc\mods\valorant\valomode"
OUT = os.path.join(ROOT, "build_javac")
MC_LIBS = r"D:\mc\.minecraft\1.20.1 + fabric\libraries"
MC_CLIENT = r"D:\mc\.minecraft\1.20.1 + fabric\versions\1.20.1\1.20.1.jar"
FPSM = os.path.join(ROOT, "libs", "fpsmatch.jar")
FORGE = os.path.join(MC_LIBS, "net", "minecraftforge", "forge", "1.20.1-47.4.16")
FORGE_JARS = [os.path.join(FORGE, "forge-1.20.1-47.4.16-universal.jar"),
              os.path.join(FORGE, "forge-1.20.1-47.4.16-client.jar")]

os.makedirs(OUT, exist_ok=True)

parts = [MC_CLIENT] + FORGE_JARS + [FPSM]
for jar in glob.glob(os.path.join(MC_LIBS, "**", "*.jar"), recursive=True):
    if "-natives-" in os.path.basename(jar):
        continue
    parts.append(jar)
seen, cp = set(), []
for p in parts:
    if p in seen or not os.path.exists(p):
        continue
    seen.add(p)
    cp.append(p)

with open(os.path.join(OUT, "cp.txt"), "w", encoding="utf-8") as f:
    f.write(";".join(cp))

srcs = []
for dirpath, _, files in os.walk(os.path.join(ROOT, "src", "main", "java")):
    for fn in files:
        if fn.endswith(".java"):
            srcs.append(os.path.join(dirpath, fn))
with open(os.path.join(OUT, "srcs.txt"), "w", encoding="utf-8") as f:
    for s in srcs:
        f.write(s + "\n")

print("cp entries:", len(cp), "| sources:", len(srcs))
