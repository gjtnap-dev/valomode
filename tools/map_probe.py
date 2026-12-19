# -*- coding: utf-8 -*-
"""直接把 MCP 名重命名为 srg 名（本次只需要修 ValoCommand/ValoMode/ValorantMap 三个类）。

思路：用 merged mappings 里 "(desc)Ret m_xxx_" 的行，按 (简单类名, 方法名, 描述符)
建立 MCP -> SRG 表，然后对 class 常量池做 UTF8 替换。
"""
import os, re, zipfile, struct, sys

ROOT = r"D:\mc\mods\valorant\valomode"
CLASSES = os.path.join(ROOT, "build_javac", "classes")
OUT_JAR = os.path.join(ROOT, "build_javac", "valomode-0.1.0.jar")
MERGED = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\libraries\de\oceanlabs\mcp\mcp_config\1.20.1-20230612.114412\mcp_config-1.20.1-20230612.114412-mappings-merged.txt"
RES = os.path.join(ROOT, "src", "main", "resources")

# desc 里出现过的类名 -> MCP 官方名（用于把 obf-owner 换成可读信息）
OBF_TO_MCP = {}


def load():
    """merged 文件：顶格行 "<obfClass> <mcpClass>"，缩进行 "<obfMember> (<desc>)<ret> <srgName>"。"""
    owner = None
    # srg 名 -> mcp 名 的方法表需要另一份映射；这里改用 mappings.txt（obf<->srg）
    # 再借 merged 得到 "srg 名"，最终用 javap 式描述符去匹配。
    method_by_owner_desc = {}   # (obfOwner, obfName, obfDesc) -> srgName
    cls = {}
    with open(MERGED, encoding="utf-8", errors="replace") as f:
        for line in f:
            line = line.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            if not line.startswith(("\t", " ")):
                p = line.split()
                if len(p) >= 2:
                    owner = p[0]
                    cls[p[0]] = p[1]
                continue
            s = line.strip()
            m = re.match(r"^(\S+)\s+(\([^)]*\)\S+)\s+(\S+)$", s)
            if m and owner:
                obf_name, desc, srg = m.groups()
                method_by_owner_desc[(owner, obf_name, desc)] = srg
    return cls, method_by_owner_desc


def build_mcp_map(cls_map, methods):
    """obf desc -> 用 MCP 类名表示的 desc；同时建 mcp 方法名表。"""
    def to_mcp_desc(desc):
        def repl(mo):
            inner = mo.group(1)
            return "L" + cls_map.get(inner, inner) + ";"
        return re.sub(r"L([\w/$]+);", repl, desc)

    # srgName 无法直接得 MCP 名，改为：MCP 名 = javap 中看到的名字（即我们源码里的名字）
    # 因此这里改走另一条路：直接从 srg jar + 官方 client_mappings 反查。
    return to_mcp_desc


if __name__ == "__main__":
    cls_map, methods = load()
    print("classes:", len(cls_map), "methods:", len(methods))
    # 找出 literal 的 srg 名与 owner
    for (owner, name, desc), srg in methods.items():
        if desc == "(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;":
            print("owner:", owner, "->", cls_map.get(owner), "| srg:", srg)
            break
