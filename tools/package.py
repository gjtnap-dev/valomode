# -*- coding: utf-8 -*-
"""把编译产物打成 Forge 能认的 jar（正斜杠路径 + STORED 的 META-INF 无关）。"""
import os, zipfile, shutil

ROOT = r"D:\mc\mods\valorant\valomode"
CLASSES = os.path.join(ROOT, "build_javac", "classes")
RES = os.path.join(ROOT, "src", "main", "resources")
OUT = os.path.join(ROOT, "build_javac", "valomode-0.1.0.jar")

# 清理旧资源残留
for junk in ("META-INF", "pack.mcmeta"):
    p = os.path.join(CLASSES, junk)
    if os.path.isdir(p):
        shutil.rmtree(p)
    elif os.path.isfile(p):
        os.remove(p)

if os.path.exists(OUT):
    os.remove(OUT)

entries = []

def add_tree(base, arc_prefix=""):
    for dirpath, _, files in os.walk(base):
        for f in files:
            full = os.path.join(dirpath, f)
            rel = os.path.relpath(full, base).replace(os.sep, "/")  # 关键：正斜杠
            arc = (arc_prefix + "/" + rel) if arc_prefix else rel
            entries.append((arc, full))

add_tree(CLASSES)
add_tree(RES)

with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    for arc, full in entries:
        z.write(full, arc)

print("jar:", OUT, os.path.getsize(OUT))
with zipfile.ZipFile(OUT) as z:
    for n in z.namelist():
        print("   ", n)
