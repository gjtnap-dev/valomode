# -*- coding: utf-8 -*-
"""把 MC 1.20.1 的 libraries 补进 ForgeGradle 的 maven_downloader 缓存（用 BMCLAPI 镜像）。

FG 的 DownloadUtils 以 sha1 作为缓存目录；这里按同样布局写入并附带 .md5/.sha1 校验文件。
"""
import json, os, shutil, hashlib, subprocess, sys, time

CACHE = r"D:\dsh\cache\gradle-home\caches\forge_gradle\maven_downloader"
MC_LIBS = r"D:\mc\.minecraft\1.20.1 + fabric\libraries"
MANIFEST = r"D:\dsh\cache\tmp\mcp\1.20.1.json"
TMP = r"D:\dsh\cache\tmp\mcp\libs"
MIRROR = "https://libraries.minecraft.net/{path}"

os.makedirs(TMP, exist_ok=True)


def sha1_of(path, chunk=1 << 20):
    h = hashlib.sha1()
    with open(path, "rb") as f:
        while True:
            b = f.read(chunk)
            if not b:
                break
            h.update(b)
    return h.hexdigest()


def md5_of(path, chunk=1 << 20):
    h = hashlib.md5()
    with open(path, "rb") as f:
        while True:
            b = f.read(chunk)
            if not b:
                break
            h.update(b)
    return h.hexdigest()


def main():
    data = json.load(open(MANIFEST, encoding="utf-8"))
    arts = []
    for lib in data.get("libraries", []):
        art = lib.get("downloads", {}).get("artifact")
        if art and art.get("path") and art.get("sha1"):
            arts.append(art)

    ok = skip = fail = 0
    for art in arts:
        path, sha1, size = art["path"], art["sha1"], art.get("size", 0)
        name = os.path.basename(path)
        dest_dir = os.path.join(CACHE, sha1)
        dest = os.path.join(dest_dir, name)
        if os.path.exists(dest) and os.path.getsize(dest) == size:
            skip += 1
            continue
        # 1) 本地已有（完整校验后复制）
        local = os.path.join(MC_LIBS, path.replace("/", os.sep))
        src = None
        if os.path.exists(local) and sha1_of(local) == sha1:
            src = local
        # 2) 镜像下载
        if src is None:
            tmpf = os.path.join(TMP, name)
            if not (os.path.exists(tmpf) and sha1_of(tmpf) == sha1):
                url = MIRROR.format(path=path)
                r = subprocess.run(["curl.exe", "-sS", "-L", "--retry", "3", "--max-time", "180",
                                    "-o", tmpf, url], capture_output=True, text=True)
                if not os.path.exists(tmpf) or sha1_of(tmpf) != sha1:
                    print("FAIL", name)
                    fail += 1
                    continue
            src = tmpf
        os.makedirs(dest_dir, exist_ok=True)
        shutil.copyfile(src, dest)
        with open(dest + ".sha1", "w") as f:
            f.write(sha1)
        with open(dest + ".md5", "w") as f:
            f.write(md5_of(dest))
        with open(dest + ".sha256", "w") as f:
            h = hashlib.sha256()
            with open(dest, "rb") as fh:
                h.update(fh.read())
            f.write(h.hexdigest())
        with open(dest + ".sha512", "w") as f:
            h = hashlib.sha512()
            with open(dest, "rb") as fh:
                h.update(fh.read())
            f.write(h.hexdigest())
        ok += 1
        print("ok", name)

    print(f"done: copied={ok} skipped={skip} failed={fail} total={len(arts)}")


if __name__ == "__main__":
    main()
