package com.yg.valomode;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 自定义音效注册。
 *
 * <p>announcer.* 全部来自 VALORANT 官方音频（wiki.playvalorant.com / fandom 镜像），
 * 只做了 mp3 → ogg 转码，未做任何合成或变调。
 */
public final class ValoSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ValoMode.MODID);

    /** 安放开始。 */
    public static final RegistryObject<SoundEvent> SPIKE_PLANT = register("spike.plant");
    /** 拆除开始。 */
    public static final RegistryObject<SoundEvent> SPIKE_DEFUSE = register("spike.defuse");
    /** 倒计时蜂鸣。 */
    public static final RegistryObject<SoundEvent> SPIKE_BEEP = register("spike.beep");

    /** 官方播报：Spike planted.（安放完成） */
    public static final RegistryObject<SoundEvent> ANN_SPIKE_PLANTED =
            register("announcer.spike_planted");
    /** 官方播报：Defenders win!（拆除完成的回合结果） */
    public static final RegistryObject<SoundEvent> ANN_SPIKE_DEFUSED =
            register("announcer.spike_defused");
    /** 官方播报：Switching sides. */
    public static final RegistryObject<SoundEvent> ANN_SWITCH_SIDES =
            register("announcer.switch_sides");
    /** 官方播报：Match point. */
    public static final RegistryObject<SoundEvent> ANN_MATCH_POINT =
            register("announcer.match_point");
    /** 官方播报：Attackers win! */
    public static final RegistryObject<SoundEvent> ANN_ATTACKER_WIN =
            register("announcer.attacker_win");
    /** 官方播报：Defenders win! */
    public static final RegistryObject<SoundEvent> ANN_DEFENDER_WIN =
            register("announcer.defender_win");
    /** 官方播报：Last player standing. */
    public static final RegistryObject<SoundEvent> ANN_LAST_PLAYER =
            register("announcer.last_player");
    /** 官方播报：Spike carrier killed. */
    public static final RegistryObject<SoundEvent> ANN_CARRIER_KILLED =
            register("announcer.carrier_killed");

    private ValoSounds() {
    }

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name,
                () -> SoundEvent.createVariableRangeEvent(
                        new ResourceLocation(ValoMode.MODID, name)));
    }
}
