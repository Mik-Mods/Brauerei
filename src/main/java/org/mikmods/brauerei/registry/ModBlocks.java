package org.mikmods.brauerei.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.block.ClimbingCropBlock;
import org.mikmods.brauerei.block.HopsCropBlock;
import org.mikmods.brauerei.block.PlantGrowthSupportBlock;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Brauerei.MOD_ID);


    @SuppressWarnings("deprecation")
	public static final DeferredBlock<ClimbingCropBlock> HOPS_CROP = BLOCKS.register("hops_crop",
            () -> new HopsCropBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .forceSolidOff()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)));
    
    @SuppressWarnings("deprecation")
	public static final DeferredBlock<Block> PLANT_GROWTH_SUPPORT = registerBlockWithItem("plant_growth_support",
    		() -> new PlantGrowthSupportBlock(BlockBehaviour.Properties.of()
                    .forceSolidOff()
                    .sound(SoundType.WOOD)
                    .pushReaction(PushReaction.IGNORE)));



    private static <T extends Block> DeferredBlock<T> registerBlockWithItem(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
