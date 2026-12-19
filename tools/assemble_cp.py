# -*- coding: utf-8 -*-
"""组装 javac 用 classpath：mapped MC/Forge jar + 各 Forge 子模块 + mods 依赖。"""
import os, glob, subprocess, zipfile, shutil

JAVA = r"D:\mc\java\java21\bin\java.exe"
JAVAC = r"D:\mc\java\java21\bin\javac.exe"
ROOT = r"D:\mc\mods\valorant\valomode"
BUILD = os.path.join(ROOT, "build_javac")
CPJ = os.path.join(BUILD, "cpjars")
OUT = os.path.join(BUILD, "classes")

SRC = r"D:\dsh\cache\gradle-home\caches\forge_gradle\forge_patched\net\minecraftforge\forge\1.20.1-47.4.10\forge-1.20.1-47.4.10_mapped_srg_1.20.1.jar"
MAPS = r"D:\dsh\cache\gradle-home\caches\forge_gradle\mcp_repo\versions\1.20.1\6c48521eed01fe2e8ecdadbd5ae348415f3c47da-client_mappings.txt"
SS = r"D:\dsh\cache\tmp\build\SpecialSource.jar"
MAPPED = os.path.join(CPJ, "mc_mapped.jar")

MC_LIBS = r"D:\mc\.minecraft\1.20.1 + fabric\libraries"
FORGE_DEPS = [
    "net/minecraftforge/eventbus/**/*.jar",
    "net/minecraftforge/fmlcore/*1.20.1-47.4.16.jar",
    "net/minecraftforge/fmlloader/*1.20.1-47.4.16.jar",
    "net/minecraftforge/javafmllanguage/*1.20.1-47.4.16.jar",
    "net/minecraftforge/lowcodelanguage/*1.20.1-47.4.16.jar",
    "net/minecraftforge/mclanguage/*1.20.1-47.4.16.jar",
    "net/minecraftforge/forgespi/**/*.jar",
    "net/minecraftforge/coremods/*5.2.4.jar",
    "net/minecraftforge/accesstransformers/**/*.jar",
    "net/minecraftforge/mergetool/*api*.jar",
    "net/minecraftforge/unsafe/**/*.jar",
    "net/minecraftforge/srgutils/**/*.jar",
    "net/minecraftforge/installertools/**/*.jar",
    "net/minecraftforge/jarsplitter/**/*.jar",
    "net/minecraftforge/JarJar/**/*.jar",
]
MODS = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions\tacz val\mods"


def remap():
    if os.path.exists(MAPPED):
        print("mapped jar exists")
        return
    cmd = [JAVA, "-jar", SS, "-i", SRC, "-o", MAPPED, "-m", MAPS, "-q"]
    subprocess.run(cmd, check=True)
    print("remapped ->", MAPPED, os.path.getsize(MAPPED))


def cp_jars():
    jars = [MAPPED]
    for pat in FORGE_DEPS:
        jars += glob.glob(os.path.join(MC_LIBS, pat.replace("/", os.sep)), recursive=True)
    for jar in glob.glob(os.path.join(MODS, "*.jar")):
        jars.append(jar)
    for jar in glob.glob(os.path.join(MC_LIBS, "**", "*.jar"), recursive=True):
        b = os.path.basename(jar)
        if "-natives-" in b or b.startswith(("forge-", "eventbus", "fmlcore", "fmlloader")):
            continue
        jars.append(jar)
    seen, out = set(), []
    for j in jars:
        if j in seen or not os.path.exists(j):
            continue
        seen.add(j)
        out.append(j)
    return out


if __name__ == "__main__":
    remap()
    jars = cp_jars()
    print("classpath jars:", len(jars))
    # 用通配符目录形式缩短命令行：复制到 cpjars/all
    all_dir = os.path.join(CPJ, "all")
    if os.path.isdir(all_dir):
        shutil.rmtree(all_dir)
    os.makedirs(all_dir)
    for i, j in enumerate(jars):
        name = f"{i:04d}_{os.path.basename(j)}"
        shutil.copyfile(j, os.path.join(all_dir, name))
    print("staged into", all_dir)
