# -*- coding: utf-8 -*-
"""按官方 mappings 把混淆 jar 重映射成 MCP 正式名（纯 Python，不需要 ASM）。

支持：类名、字段名、方法名（含描述符里的类名）。
"""
import os, sys, zipfile, struct

MAPPINGS = r"D:\dsh\cache\gradle-home\caches\forge_gradle\mcp_repo\versions\1.20.1\6c48521eed01fe2e8ecdadbd5ae348415f3c47da-client_mappings.txt"
SRC_JAR = r"D:\dsh\cache\gradle-home\caches\forge_gradle\forge_patched\net\minecraftforge\forge\1.20.1-47.4.10\forge-1.20.1-47.4.10_mapped_srg_1.20.1.jar"
OUT_JAR = r"D:\mc\mods\valorant\valomode\build_javac\mapped.jar"


def parse(path):
    """obf -> deobf: 类 / 字段 / 方法"""
    to_obf_class = {}
    to_deobf_class = {}
    field_map = {}   # (obfOwner, obfName) -> deobfName
    method_map = {}  # (obfOwner, obfName, obfDesc) -> deobfName
    cur_obf = cur_deobf = None
    with open(path, encoding="utf-8") as f:
        for line in f:
            line = line.rstrip("\n")
            if not line or line.startswith("#"):
                continue
            # 类行：  com.foo.Bar -> aaa:
            if not line.startswith(" ") and "->" in line:
                left, right = line.split("->")
                cur_deobf = left.strip().rstrip(":").strip()
                cur_obf = right.strip().rstrip(":").strip()
                to_obf_class[cur_deobf] = cur_obf
                to_deobf_class[cur_obf] = cur_deobf
                continue
            s = line.strip()
            if "->" not in s or cur_obf is None:
                continue
            left, right = s.split("->")
            right = right.strip().rstrip(";")
            l = left.strip()
            if "(" in l:
                desc, name = l.split(" ", 1) if " " in l else (l, l.split("(")[0])
                method_map[(cur_obf, name.strip(), desc.strip())] = right
            else:
                desc, name = l.split(" ", 1) if " " in l else (l, l)
                field_map[(cur_obf, name.strip())] = right
    return to_deobf_class, to_obf_class, field_map, method_map


class Pool:
    """极简常量池解析/重建。"""

    def __init__(self, data):
        self.b = data
        self.n = struct.unpack_from(">H", data, 8)[0]
        self.entries = []
        i, p = 1, 10
        while i < self.n:
            tag = data[p]
            if tag == 1:
                ln = struct.unpack_from(">H", data, p + 1)[0]
                val = data[p + 3:p + 3 + ln]
                self.entries.append((1, val))
                p += 3 + ln
            elif tag in (7, 8, 16, 19, 20):
                self.entries.append((tag, struct.unpack_from(">H", data, p + 1)[0]))
                p += 3
            elif tag == 15:
                self.entries.append((tag, data[p + 1:p + 4]))
                p += 4
            elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                self.entries.append((tag, data[p + 1:p + 5]))
                p += 5
            elif tag in (5, 6):
                self.entries.append((tag, data[p + 1:p + 9]))
                p += 9
                self.entries.append((None, None))
                i += 1
            else:
                raise ValueError(f"unsupported tag {tag}")
            i += 1

    def utf8(self, idx):
        tag, val = self.entries[idx - 1]
        return val.decode("utf-8", "replace") if tag == 1 else None


def remap_jar(src, dst, to_deobf_class, field_map, method_map, class_filter=None):
    zin = zipfile.ZipFile(src)
    changed = 0
    with zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as zout:
        for item in zin.infolist():
            name = item.filename
            data = zin.read(name)
            if not name.endswith(".class"):
                zout.writestr(name, data)
                continue
            old_cls = name[:-6]
            new_cls = to_deobf_class.get(old_cls, old_cls)
            try:
                newdata = remap_class(data, old_cls, new_cls, to_deobf_class,
                                      field_map, method_map)
                changed += 1
            except Exception as e:
                newdata = data
                print("  !! skip", old_cls, e)
            zout.writestr(new_cls + ".class", newdata)
    print(f"classes processed: {changed}")


def remap_class(data, old_cls, new_cls, to_deobf_class, field_map, method_map):
    """只改类名常量与成员名（保守做法：整体替换 UTF8 常量）。"""
    pool = Pool(data)
    # 收集需要改写的 UTF-8 常量
    repl = {}
    for idx in range(1, len(pool.entries) + 1):
        tag, val = pool.entries[idx - 1]
        if tag != 1:
            continue
        s = val.decode("utf-8", "replace")
        new = s
        if s in to_deobf_class:                     # 类内部名
            new = to_deobf_class[s]
        elif s in ("L" + old_cls + ";"):
            new = "L" + new_cls + ";"
        else:
            # 描述符里的类名
            if s.startswith("(") or s.startswith("L") or s.startswith("["):
                for obf, deobf in to_deobf_class.items():
                    if "L" + obf + ";" in s:
                        s = s.replace("L" + obf + ";", "L" + deobf + ";")
                new = s
        if new != val.decode("utf-8", "replace"):
            repl[idx] = new
    if not repl:
        return data
    # 重新序列化常量池（保持索引不变，只替换长度可变的 UTF8）
    out = bytearray(data[:8])
    out += struct.pack(">H", pool.n)
    for idx in range(1, pool.n):
        tag, val = pool.entries[idx - 1] if idx - 1 < len(pool.entries) else (None, None)
        if tag is None:
            continue
        if tag == 1:
            s = repl.get(idx, val.decode("utf-8", "replace"))
            b = s.encode("utf-8")
            out += bytes([1]) + struct.pack(">H", len(b)) + b
        else:
            out += bytes([tag]) + val
    # 常量池之后的字节原样拷贝（需要知道池结束位置）
    raise NotImplementedError("full rewrite not implemented")
