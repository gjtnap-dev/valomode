import os, zipfile, hashlib

HOME = r"D:\dsh\cache\gradle-home\caches\forge_gradle"
MC_DL = os.path.join(HOME, "maven_downloader", "net", "minecraft")
USER_REPO = os.path.join(HOME, "minecraft_user_repo")
PATCHED = os.path.join(HOME, "forge_patched")

CLIENT = os.path.join(MC_DL, "client", "1.20.1", "client-1.20.1.jar")
SERVER = os.path.join(MC_DL, "server", "1.20.1", "server-1.20.1.jar")
FORGE_UNIV_410 = os.path.join(os.path.dirname(MC_DL), "minecraftforge", "forge",
                              "1.20.1-47.4.10", "forge-1.20.1-47.4.10-universal.jar")


def merge_jars(dest, jars):
    seen = set()
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with zipfile.ZipFile(dest, "w", zipfile.ZIP_DEFLATED) as out:
        for j in jars:
            if not os.path.exists(j):
                print("  missing:", j)
                continue
            with zipfile.ZipFile(j) as z:
                for n in z.namelist():
                    if n.endswith("/") or n.startswith("META-INF/"):
                        continue
                    key = n.lower()
                    if key in seen:
                        continue
                    seen.add(key)
                    out.writestr(n, z.read(n))
    return dest


def add_meta(path):
    data = open(path, "rb").read()
    for alg in ("md5", "sha1", "sha256", "sha512"):
        with open(f"{path}.{alg}", "w") as f:
            f.write(hashlib.new(alg, data).hexdigest())


joined = os.path.join(USER_REPO, "net", "minecraft", "joined", "1.20.1",
                      "joined-1.20.1-mapped-srg.jar")
merge_jars(joined, [CLIENT, SERVER])
add_meta(joined)
print("joined:", os.path.getsize(joined))

patched = os.path.join(PATCHED, "net", "minecraftforge", "forge", "1.20.1-47.4.10",
                       "forge-1.20.1-47.4.10_mapped_srg_1.20.1.jar")
merge_jars(patched, [joined, FORGE_UNIV_410])
add_meta(patched)
print("patched:", os.path.getsize(patched))

