package org.mikmods.brauerei.event;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModEffects;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@EventBusSubscriber(modid = Brauerei.MOD_ID)
public class DrunknessEffectEventHandler {

    private static final Minecraft MC = Minecraft.getInstance();
    private static int tickCounter = 0;
    private static final int TICK_INTERVAL = 600;
    private static final float STOP_SPEED = 1.0E-5F;

    private static List<KeyMapping> keyMappings = Arrays.asList(
            MC.options.keyUp,
            MC.options.keyLeft,
            MC.options.keyDown,
            MC.options.keyRight
    );

    @SubscribeEvent
    public static void onClientTick(MovementInputUpdateEvent event) {
        LocalPlayer player = MC.player;
        boolean isDrunk = MC.player != null && MC.player.hasEffect(ModEffects.DRUNKNESS_EFFECT);



        if (isDrunk) {
            if (tickCounter >= TICK_INTERVAL) {
                tickCounter = 0;
                Collections.shuffle(keyMappings);
            }
            tickCounter++;

            float fwdTmp = 0;
            float leftTmp = 0;


            if (keyMappings.get(0).isDown()) {
                leftTmp = 1;
            } else if (keyMappings.get(1).isDown()) {
                leftTmp = -1;
            }

            if (keyMappings.get(2).isDown()) {
                fwdTmp = 1;
            } else if (keyMappings.get(3).isDown()) {
                fwdTmp = -1;
            }

            event.getInput().forwardImpulse = fwdTmp;
            event.getInput().leftImpulse = leftTmp;
        }
    }
}
