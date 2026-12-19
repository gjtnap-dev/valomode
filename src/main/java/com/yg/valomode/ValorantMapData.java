package com.yg.valomode;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phasetranscrystal.fpsmatch.core.data.AreaData;
import com.phasetranscrystal.fpsmatch.core.data.SpawnPointData;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.Optional;

/**
 * 一座 valorant 地图的持久化数据。
 *
 * <p>所有可选字段都给了默认值，因此旧存档缺少某个字段时不会导致整份数据读取失败。
 */
public record ValorantMapData(
        String mapName,
        BlockPos pos1,
        BlockPos pos2,
        List<SpawnPointData> attackerSpawns,
        List<SpawnPointData> defenderSpawns,
        List<AreaData> barrierAreas,
        List<AreaData> bombAreas,
        List<BlockPos> orbSpawns,
        Optional<BlockPos> rangeOrigin,
        List<BlockPos> rangeSpawns,
        int rangeArmor
) {

    /** 靶子护甲等级默认值：0 = 无护甲。 */
    public static final int DEFAULT_RANGE_ARMOR = 0;

    public static final Codec<ValorantMapData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.fieldOf("map_name").forGetter(ValorantMapData::mapName),
            BlockPos.CODEC.fieldOf("pos1").forGetter(ValorantMapData::pos1),
            BlockPos.CODEC.fieldOf("pos2").forGetter(ValorantMapData::pos2),
            SpawnPointData.CODEC.listOf()
                    .optionalFieldOf("attacker_spawns", List.of())
                    .forGetter(ValorantMapData::attackerSpawns),
            SpawnPointData.CODEC.listOf()
                    .optionalFieldOf("defender_spawns", List.of())
                    .forGetter(ValorantMapData::defenderSpawns),
            AreaData.CODEC.listOf()
                    .optionalFieldOf("barrier_areas", List.of())
                    .forGetter(ValorantMapData::barrierAreas),
            AreaData.CODEC.listOf()
                    .optionalFieldOf("bomb_areas", List.of())
                    .forGetter(ValorantMapData::bombAreas),
            BlockPos.CODEC.listOf()
                    .optionalFieldOf("orb_spawns", List.of())
                    .forGetter(ValorantMapData::orbSpawns),
            BlockPos.CODEC.optionalFieldOf("range_origin")
                    .forGetter(ValorantMapData::rangeOrigin),
            BlockPos.CODEC.listOf()
                    .optionalFieldOf("range_spawns", List.of())
                    .forGetter(ValorantMapData::rangeSpawns),
            Codec.INT.optionalFieldOf("range_armor", DEFAULT_RANGE_ARMOR)
                    .forGetter(ValorantMapData::rangeArmor)
    ).apply(inst, ValorantMapData::new));
}
