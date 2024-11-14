package org.mikmods.brauerei.event;

import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModBlocks;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.event.level.BlockEvent.BlockToolModificationEvent;

@EventBusSubscriber(modid = Brauerei.MOD_ID)
public class ModEventHandler {
	@SubscribeEvent
	public static void onBlockToolModification(BlockToolModificationEvent event) {
		if (event.getItemAbility() == ItemAbilities.HOE_TILL) {
			BlockState state = event.getFinalState();
			if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.DIRT_PATH)) {
				BlockState aboveState = event.getLevel().getBlockState(event.getPos().above());
				if (aboveState.is(ModBlocks.PLANT_GROWTH_SUPPORT.get())) {
					event.setFinalState(Blocks.FARMLAND.defaultBlockState());
				}
			}
		}
	}
}
