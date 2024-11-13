package org.mikmods.brauerei.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModItems;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Brauerei.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.HOPS.get());
        basicItem(ModItems.HOPS_SEEDS.get());
        basicItem(ModItems.YEAST.get());
        basicItem(ModItems.GRIST.get());
    }

}
