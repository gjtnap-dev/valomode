# -*- coding: utf-8 -*-
"""javac 直编第一步：把本机所有的混淆版 jar（MC / Forge / 各种 Mod）合并成一张 obf 表，
用于把源码里的 MCP 官方名还原成运行时二进制名。"""
import os, zipfile, json, sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
OUT = os.path.join(ROOT, "build_javac")
os.makedirs(OUT, exist_ok=True)

STAGE = os.path.join(OUT, "cpjars")
TACZ = os.path.join(STAGE, "tacz.jar")
FPSM = os.path.join(STAGE, "fpsmatch.jar")
MCJAR = os.path.join(STAGE, "1.20.1.jar")
FORGE_DIR = os.path.join(STAGE, "libraries", "net", "minecraftforge", "forge", "1.20.1-47.4.16")


def classes_in(jar):
    names = []
    with zipfile.ZipFile(jar) as z:
        for n in z.namelist():
            if n.endswith(".class"):
                names.append(n[:-6].replace("/", "."))
    return names


def collect():
    table = {}   # simple name -> [fqcn, ...]
    jars = [MCJAR]
    if os.path.isdir(FORGE_DIR):
        for f in os.listdir(FORGE_DIR):
            if f.endswith(".jar") and "sources" not in f:
                jars.append(os.path.join(FORGE_DIR, f))
    jars += [FPSM, TACZ]
    for j in jars:
        if not os.path.exists(j):
            print("skip missing", j)
            continue
        for fq in classes_in(j):
            simple = fq.rsplit(".", 1)[-1]
            table.setdefault(simple, []).append(fq)
    return table


if __name__ == "__main__":
    t = collect()
    with open(os.path.join(OUT, "obf_table.json"), "w", encoding="utf-8") as f:
        json.dump(t, f)
    print("simple names:", len(t))
    for probe in ("ServerPlayer", "Component", "FPSMCore", "BaseMap", "GuiGraphics", "CommandSourceStack"):
        print(f"  probe {probe}: {t.get(probe, [])[:2]}")
