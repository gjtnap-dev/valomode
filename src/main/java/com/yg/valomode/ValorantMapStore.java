package com.yg.valomode;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

/** 存档容器：一组 valorant 地图数据。 */
public record ValorantMapStore(List<ValorantMapData> maps) {
    public static final Codec<ValorantMapStore> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            ValorantMapData.CODEC.listOf().optionalFieldOf("maps", List.of())
                    .forGetter(ValorantMapStore::maps)
    ).apply(inst, ValorantMapStore::new));
}
