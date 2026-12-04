package com.newreactors.init;

import com.newreactors.core.NewReactors;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

/** Sons du mod (assets/newreactors/sounds.json, OGG générés par tools/gen_sounds.py). */
public final class ModSounds {
    public static SoundEvent GEIGER_CLICK;
    public static SoundEvent REACTOR_ALARM;
    public static SoundEvent TURBINE_RUN;
    public static SoundEvent CRUSHER_RUN;

    private ModSounds() {}

    public static void register() {
        GEIGER_CLICK = reg("item.geiger.click");
        REACTOR_ALARM = reg("block.reactor.alarm");
        TURBINE_RUN = reg("block.turbine.run");
        CRUSHER_RUN = reg("block.crusher.run");
    }

    private static SoundEvent reg(String name) {
        ResourceLocation rl = new ResourceLocation(NewReactors.MODID, name);
        SoundEvent s = new SoundEvent(rl).setRegistryName(rl);
        GameRegistry.register(s);
        return s;
    }
}
