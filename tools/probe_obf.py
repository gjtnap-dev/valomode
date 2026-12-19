# -*- coding: utf-8 -*-
"""在 obf 表里确认 MCP 名 -> 二进制名 是否可解析。"""
import json, os

ROOT = r"D:\mc\mods\valorant\valomode"
t = json.load(open(os.path.join(ROOT, "build_javac", "obf_table.json"), encoding="utf-8"))

probes = [
    "ServerPlayer", "Component", "ChatFormatting", "CommandSourceStack", "Commands",
    "CommandDispatcher", "LiteralArgumentBuilder", "IntegerArgumentType", "EntityArgument",
    "MobEffectInstance", "MobEffects", "ItemStack", "BaseMap", "BaseTeam", "MapTeams",
    "PlayerData", "AreaData", "GiveStartKitsMap", "FPSMCore", "RegisterFPSMapEvent",
    "FPSMatchGameTypeS2CPacket", "ServerLevel",
]
missing = []
for p in probes:
    hits = t.get(p, [])
    status = "OK  " if hits else "MISS"
    if not hits:
        missing.append(p)
    print(f"{status} {p:32s} {hits[:2]}")
print("\nmissing:", missing)
