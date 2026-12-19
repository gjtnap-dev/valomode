# -*- coding: utf-8 -*-
"""把编译产物（MCP 名）反向重映射为 srg 名，供 Forge 1.20.1 运行时使用。

映射来源：整合包自带的 mcp_config 1.20.1-20230612.114412
   -mappings-merged.txt : srg <-> MCP 名
   -mappings.txt        : obf <-> srg
我们用 merged 文件里的 "a (Desc)Ret m_xxx_" 形式建立 MCP -> srg 表。
"""
import os, re, zipfile, shutil, struct

ROOT = r"D:\mc\mods\valorant\valomode"
JAR_IN = os.path.join(ROOT, "build_javac", "valomode-0.1.0.jar")
JAR_OUT = os.path.join(ROOT, "build_javac", "valomode-0.1.0-srg.jar")
MERGED = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\libraries\de\oceanlabs\mcp\mcp_config\1.20.1-20230612.114412\mcp_config-1.20.1-20230612.114412-mappings-merged.txt"


def load_mcp_to_srg(path):
    """返回 (mcp_simple_name_owner_map, method_map, field_map, class_map)

    merged 文件是 tsrg2 "left right" 格式：
        a com/mojang/math/Axis
        <TAB> a (Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder; m_82127_
    left 是 obf，right 是 MCP 名。
    """
    lines = open(path, encoding="utf-8", errors="replace").read().splitlines()
    cur_obf = None
    class_map = {}      # obf -> mcp   （此处左列是 obf，但我们只要方法映射）
    method_by_desc = {}  # (obf_owner, obf_name, desc) -> mcp_name
    for line in lines:
        if not line or line.startswith("#"):
            continue
        if not line.startswith(("\t", " ")):
            parts = line.split()
            if len(parts) >= 2:
                cur_obf = parts[0]
                class_map[cur_obf] = parts[1]
            continue
        s = line.strip()
        if "(" in s:
            # mcp 名在最后；格式: <obfname> (<desc>)<ret> <mcpname>
            m = re.match(r"^(\S+)\s+(\([^)]*\)\S+)\s+(\S+)$", s)
            if m:
                obf_name, desc, mcp_name = m.groups()
                method_by_desc[(cur_obf, obf_name, desc)] = mcp_name
    return class_map, method_by_desc


def method_table(mcp_to_srg):
    return mcp_to_srg


if __name__ == "__main__":
    class_map, methods = load_mcp_to_srg(MERGED)
    print("classes:", len(class_map), "methods:", len(methods))
    # 找 literal
    for (owner, obfname, desc), mcp in methods.items():
        if desc.startswith("(Ljava/lang/String;)Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;"):
            print("found literal-like:", owner, obfname, desc, "->", mcp)
            break
