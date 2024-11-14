package org.mikmods.brauerei.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.effect.DrunknessEffect;

public class ModEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, Brauerei.MOD_ID);

    public static final Holder<MobEffect> DRUNKNESS_EFFECT = MOB_EFFECTS.register("drunkness",
            () -> new DrunknessEffect(MobEffectCategory.HARMFUL, 0x9e5f0b));



    public static void register(IEventBus eventBus) {
        MOB_EFFECTS.register(eventBus);
    }
}
