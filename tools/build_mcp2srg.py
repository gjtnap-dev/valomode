# -*- coding: utf-8 -*-
"""生成 MCP名 -> srg名 映射表。

关键：两份文件的列方向不同。
  client_mappings(官方)：(obfOwner, MCP名, MCP描述符) -> obf成员名  （左 MCP，右 obf）
  mcp_config merged    ：(obfOwner, obf成员名, obf描述符) -> srg名    （左 obf，右 srg）

于是：合并的键必须是 (obfOwner, obf成员名)，官方的值恰好就是 obf 成员名。
"""
import os, re

ROOT = r"D:\mc\mods\valorant\valomode"
MERGED = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\libraries\de\oceanlabs\mcp\mcp_config\1.20.1-20230612.114412\mcp_config-1.20.1-20230612.114412-mappings-merged.txt"
OFFICIAL = r"D:\dsh\cache\gradle-home\caches\forge_gradle\mcp_repo\versions\1.20.1\6c48521eed01fe2e8ecdadbd5ae348415f3c47da-client_mappings.txt"

PRIM = {"void": "V", "boolean": "Z", "byte": "B", "char": "C", "short": "S",
        "int": "I", "long": "J", "float": "F", "double": "D"}


def type_to_desc(t):
    t = t.strip()
    dims = ""
    while t.endswith("[]"):
        dims += "["
        t = t[:-2].strip()
    return dims + (PRIM[t] if t in PRIM else "L" + t.replace(".", "/") + ";")


def parse_sig(sig):
    m = re.match(r"^(.+?)\s+([\w$<>]+)\(([^)]*)\)$", sig.strip())
    if not m:
        return None, None
    ret, name, args = m.groups()
    arg_desc = "".join(type_to_desc(a) for a in args.split(",") if a.strip())
    return name, "(" + arg_desc + ")" + type_to_desc(ret)


def parse_official(path):
    """返回 {(obfOwner, obfMember): (mcpOwner, mcpName, mcpDesc)}"""
    cls, out = {}, {}
    cur_obf = None
    for line in open(path, encoding="utf-8", errors="replace"):
        line = line.rstrip("\n")
        if not line or line.startswith("#"):
            continue
        if not line.startswith(" "):
            if "->" not in line:
                continue
            left, right = line.split("->")
            cur_obf = right.strip().rstrip(":").strip()
            cls[cur_obf] = left.strip().rstrip(":").strip()
            continue
        if "->" not in line or not cur_obf:
            continue
        left, right = line.strip().split("->")
        obf_member = right.strip().rstrip(";").strip()
        body = re.sub(r"^[\d:]+", "", left.strip()).strip()
        if "(" in body:
            name, desc = parse_sig(body)
            if name and desc:
                out[(cur_obf, obf_member)] = (cls.get(cur_obf, ""), name, desc)
    return cls, out


def parse_merged(path):
    out, owner = {}, None
    for line in open(path, encoding="utf-8", errors="replace"):
        line = line.rstrip("\n")
        if not line or line.startswith("#"):
            continue
        if not line.startswith(("	", " ")):
            p = line.split()
            owner = p[0] if p else None
            continue
        m = re.match(r"^(\S+)\s+(\([^)]*\)\S+)\s+(\S+)$", line.strip())
        if m and owner:
            name, desc, srg = m.groups()
            out[(owner, name)] = (desc, srg)
    return out


def main():
    cls, official = parse_official(OFFICIAL)
    merged = parse_merged(MERGED)

    rows = {}
    for key, (obf_desc, srgName) in merged.items():
        info = official.get(key)
        if not info:
            continue
        mcpOwner, mcpName, mcpDesc = info
        mcpDesc = re.sub(r"L([\w/$]+);",
                         lambda mo: "L" + cls.get(mo.group(1), mo.group(1)) + ";", mcpDesc)
        k = (mcpOwner.replace(".", "/"), mcpName, mcpDesc)
        rows.setdefault(k, srgName)

    print("official entries:", len(official), "merged:", len(merged), "pairs:", len(rows))
    lit = [(k, v) for k, v in rows.items() if k[1] == "literal"]
    print("literal pairs:", lit[:3])

    out = os.path.join(ROOT, "build_javac", "mcp2srg.txt")
    with open(out, "w", encoding="utf-8") as f:
        for (owner, name, desc), srg in rows.items():
            f.write(f"{owner}\t{name}\t{desc}\t{srg}\n")
    print("written:", out)


if __name__ == "__main__":
    main()
