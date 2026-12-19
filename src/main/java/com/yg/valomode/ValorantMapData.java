package com.yg.valomode;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import net.minecraft.core.BlockPos;

import java.util.List;

/** 一座 valorant 地图的持久化数据。 */
public record ValorantMapData(
        String mapName,
        BlockPos pos1,
        BlockPos pos2,
        List<SpawnPointData> attackerSpawns,
        List<SpawnPointData> defenderSpawns,
        List<AreaData> barrierAreas,
        List<AreaData> bombAreas,
        List<BlockPos> orbSpawns,
        java.util.Optional<BlockPos> lobbyOrigin
) {
    public static final Codec<ValorantMapData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.fieldOf("map_name").forGetter(ValorantMapData::mapName),
            BlockPos.CODEC.fieldOf("pos1").forGetter(ValorantMapData::pos1),
            BlockPos.CODEC.fieldOf("pos2").forGetter(ValorantMapData::pos2),
            SpawnPointData.CODEC.listOf().optionalFieldOf("attacker_spawns", List.of())
                    .forGetter(ValorantMapData::attackerSpawns),
            SpawnPointData.CODEC.listOf().optionalFieldOf("defender_spawns", List.of())
                    .forGetter(ValorantMapData::defenderSpawns),
            AreaData.CODEC.listOf().optionalFieldOf("barrier_areas", List.of())
                    .forGetter(ValorantMapData::barrierAreas),
            AreaData.CODEC.listOf().optionalFieldOf("bomb_areas", List.of())
                    .forGetter(ValorantMapData::bombAreas),
            BlockPos.CODEC.listOf().optionalFieldOf("orb_spawns", List.of())
                    .forGetter(ValorantMapData::orbSpawns),
            BlockPos.CODEC.optionalFieldOf("lobby_origin")
                    .forGetter(ValorantMapData::lobbyOrigin)
    ).apply(inst, ValorantMapData::new));
}
