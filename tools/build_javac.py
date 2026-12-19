# -*- coding: utf-8 -*-
"""javac 直编 ValoMode：拿本机现成的 jar 当 classpath，编译 3 个类并打包成 mod jar。

不依赖 ForgeGradle / 反编译 / 混淆映射。
"""
import os, subprocess, sys, zipfile, shutil, glob

ROOT = r"D:\mc\mods\valorant\valomode"
SRC = os.path.join(ROOT, "src", "main", "java")
RES = os.path.join(ROOT, "src", "main", "resources")
OUT = os.path.join(ROOT, "build_javac")
CLASSES = os.path.join(OUT, "classes")
JAR_OUT = os.path.join(OUT, "valomode-0.1.0.jar")

JAVAC = r"D:\mc\java\java21\bin\javac.exe"
JAR_TOOL = r"D:\mc\java\java21\bin\jar.exe"

MC_LIBS = r"D:\mc\.minecraft\1.20.1 + fabric\libraries"
MC_CLIENT = r"D:\mc\.minecraft\1.20.1 + fabric\versions\1.20.1\1.20.1.jar"
FPSM = os.path.join(ROOT, "libs", "fpsmatch.jar")

FORGE_JARS = [
    os.path.join(MC_LIBS, "net", "minecraftforge", "forge", "1.20.1-47.4.16",
                 "forge-1.20.1-47.4.16-universal.jar"),
    os.path.join(MC_LIBS, "net", "minecraftforge", "forge", "1.20.1-47.4.16",
                 "forge-1.20.1-47.4.16-client.jar"),
]


def build_classpath():
    parts = [MC_CLIENT] + FORGE_JARS + [FPSM]
    for jar in glob.glob(os.path.join(MC_LIBS, "**", "*.jar"), recursive=True):
        if "-natives-" in os.path.basename(jar):
            continue
        parts.append(jar)
    seen, out = set(), []
    for p in parts:
        if p in seen or not os.path.exists(p):
            continue
        seen.add(p)
        out.append(p)
    return ";".join(out)


def main():
    if os.path.isdir(OUT):
        shutil.rmtree(OUT)
    os.makedirs(CLASSES)

    sources = []
    for dirpath, _, files in os.walk(SRC):
        for f in files:
            if f.endswith(".java"):
                sources.append(os.path.join(dirpath, f))
    print("sources:", len(sources))

    cp = build_classpath()
    print("classpath entries:", cp.count(";") + 1)

    # Windows 命令行长度上限，改用 @argfile
    argfile = os.path.join(OUT, "javac.args")
    with open(argfile, "w", encoding="utf-8") as f:
        f.write("-encoding UTF-8\n-release 17\n-nowarn\n-proc:none\n")
        f.write('-classpath "' + cp + '"\n')
        f.write('-d "' + CLASSES + '"\n')
    with open(argfile, "a", encoding="utf-8") as f:
        for s in sources:
            f.write('"' + s + '"\n')

    args = [JAVAC, "@" + argfile]
    r = subprocess.run(args, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if r.stdout.strip():
        print(r.stdout)
    if r.returncode != 0:
        print("COMPILE FAILED")
        print(r.stderr)
        sys.exit(1)
    print("compile ok")

    # 复制资源
    for dirpath, _, files in os.walk(RES):
        for f in files:
            src = os.path.join(dirpath, f)
            rel = os.path.relpath(src, RES)
            dst = os.path.join(CLASSES, rel)
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            shutil.copyfile(src, dst)

    # 打包
    with zipfile.ZipFile(JAR_OUT, "w", zipfile.ZIP_DEFLATED) as z:
        for dirpath, _, files in os.walk(CLASSES):
            for f in files:
                full = os.path.join(dirpath, f)
                rel = os.path.relpath(full, CLASSES).replace(os.sep, "/")
                z.write(full, rel)
    print("jar:", JAR_OUT, os.path.getsize(JAR_OUT), "bytes")
    with zipfile.ZipFile(JAR_OUT) as z:
        for n in z.namelist():
            print("   ", n)


if __name__ == "__main__":
    main()
