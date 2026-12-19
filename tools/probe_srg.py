import os, re, zipfile, hashlib

ROOT = r"D:\mc\mods\valorant\valomode"
MERGED = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\libraries\de\oceanlabs\mcp\mcp_config\1.20.1-20230612.114412\mcp_config-1.20.1-20230612.114412-mappings-merged.txt"
SRG_JAR = r"D:\mc\.minecraft\生存1.19\社长整合包1.19\.minecraft\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar"


def parse_desc(desc):
    """'(Ljava/lang/String;)Lcom/x/Y;' -> (['Ljava/lang/String;'], 'Lcom/x/Y;', ...)"""
    i = 1
    types = []
    while desc[i] != ")":
        if desc[i] == "L":
            j = desc.index(";", i)
            types.append(desc[i:j + 1])
            i = j + 1
        elif desc[i] == "[":
            start = i
            while desc[i] == "[":
                i += 1
            if desc[i] == "L":
                j = desc.index(";", i)
                types.append(desc[start:j + 1])
                i = j + 1
            else:
                types.append(desc[start:i + 1])
                i += 1
        else:
            types.append(desc[i])
            i += 1
    return types, desc[i + 1:]


def build_mcp_to_srg():
    """建立 (mcpOwner, mcpName, mcpDesc) -> srgName 以及 srgOwner 之间的互相转换。

    renamed 文件中一个方法块的典型形态：
        0 <obfname> (<obfdesc>)<obfret> <srgname>
    其中第 1 列是 obf 名，第 3 列是 srg 名；但我们还要拿到 MCP 名，
    所以需要：obf -> srg (mappings.txt) 与 srg -> mcp (merged)。
    简化：merged 里左边的类名/方法名其实已是 srg 形态（a/m_xxx_ 布局），
    因此用 mappings.txt 建立 obf->srg，用 merged 建立 srg->mcp 的反向。
    """
    # 只用 merged：左边是 srg-ish，右边是 mcp/srg
    pass


if __name__ == "__main__":
    z = zipfile.ZipFile(SRG_JAR)
    names = [n for n in z.namelist() if n.endswith(".class")]
    print("srg jar classes:", len(names))
    print("has dt.class:", "dt.class" in names)
    print("has net/minecraft/commands/Commands.class:",
          "net/minecraft/commands/Commands.class" in names)
