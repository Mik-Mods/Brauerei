package org.mikmods.brauerei.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModBlocks;
import org.mikmods.brauerei.registry.ModItems;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Brauerei.MOD_ID);

    public static final Supplier<CreativeModeTab> BRAUEREI_TAB = CREATIVE_MODE_TAB.register("brauerei_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.HOPS.get()))
                    .title(Component.translatable("creativetab.brauerei.brauerei_tab"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.HOPS.get());
                        output.accept(ModItems.HOPS_SEEDS.get());
                        output.accept(ModItems.YEAST.get());
                        output.accept(ModItems.GRIST.get());
                        output.accept(ModBlocks.PLANT_GROWTH_SUPPORT);
                    }).build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
