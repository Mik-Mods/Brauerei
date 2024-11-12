package org.mikmods.brauerei.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.block.ModBlocks;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Brauerei.MOD_ID);

    public static final DeferredItem<Item> HOPS_SEED = ITEMS.register("hops_seed",
            () -> new BlockItem(ModBlocks.HOPS_CROP.get(), new Item.Properties()));

    public static final DeferredItem<Item> HOPS = ITEMS.register("hops",
            () -> new Item(new Item.Properties()));


    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
