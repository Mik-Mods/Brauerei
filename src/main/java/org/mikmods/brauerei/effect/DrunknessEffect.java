package org.mikmods.brauerei.effect;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.mikmods.brauerei.registry.ModEffects;

public class DrunknessEffect extends MobEffect {

    public DrunknessEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity livingEntity, int amplifier) {
        MobEffectInstance effect = livingEntity.getEffect(ModEffects.DRUNKNESS_EFFECT);

        if (effect != null) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.HUNGER, effect.getDuration(), amplifier));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, effect.getDuration(), amplifier));
        }
        return true;
    }
}
