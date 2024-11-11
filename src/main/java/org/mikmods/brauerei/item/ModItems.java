package org.mikmods.brauerei.item;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mikmods.brauerei.Brauerei;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Brauerei.MOD_ID);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
