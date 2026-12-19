import os, glob, subprocess, sys

JAVAC = r"D:\mc\java\java21\bin\javac.exe"
ROOT = r"D:\mc\mods\valorant\valomode"
OUT = os.path.join(ROOT, "build_javac")
CLASSES = os.path.join(OUT, "classes")
MC = r"D:\mc\.minecraft\1.20.1 + fabric"
MC_CLIENT = os.path.join(MC, "versions", "1.20.1", "1.20.1.jar")
TACZ = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\versions\tacz val\mods\[永恒枪械工坊：零] tacz-1.20.1-1.1.8-hotfix.jar"

jars = [MC_CLIENT]
for name in ("universal", "client"):
    p = os.path.join(MC, "libraries", "net", "minecraftforge", "forge",
                     "1.20.1-47.4.16", f"forge-1.20.1-47.4.16-{name}.jar")
    if os.path.exists(p):
        jars.append(p)
jars.append(os.path.join(ROOT, "libs", "fpsmatch.jar"))
if os.path.exists(TACZ):
    jars.append(TACZ)
for j in glob.glob(os.path.join(MC, "libraries", "**", "*.jar"), recursive=True):
    if "-natives-" in os.path.basename(j):
        continue
    jars.append(j)

seen, cp = set(), []
for j in jars:
    if j in seen or not os.path.exists(j):
        continue
    seen.add(j)
    cp.append(j)
classpath = os.pathsep.join(cp)

sources = []
for dirpath, _, files in os.walk(os.path.join(ROOT, "src", "main", "java")):
    for f in files:
        if f.endswith(".java"):
            sources.append(os.path.join(dirpath, f))

if os.path.isdir(CLASSES):
    import shutil
    shutil.rmtree(CLASSES)
os.makedirs(CLASSES)

print(f"classpath: {len(classpath)} chars, {len(cp)} jars")
fail = False
for s in sources:
    cmd = [JAVAC, "-encoding", "UTF-8", "-nowarn", "-proc:none",
           "-classpath", classpath, "-d", CLASSES, s]
    r = subprocess.run(cmd, capture_output=True)
    out = (r.stdout + r.stderr).decode("utf-8", "replace")
    print(f"\n=== {os.path.basename(s)} exit={r.returncode}")
    if out.strip():
        print(out[:4000])
    if r.returncode != 0:
        fail = True

print("\nclasses on disk:")
for root, _, files in os.walk(CLASSES):
    for f in files:
        p = os.path.join(root, f)
        print("   ", os.path.relpath(p, CLASSES), os.path.getsize(p))

sys.exit(1 if fail else 0)
