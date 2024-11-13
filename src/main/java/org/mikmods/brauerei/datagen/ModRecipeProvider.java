package org.mikmods.brauerei.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.item.ModItems;
import org.mikmods.brauerei.util.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.YEAST.get(), 2)
                .requires(ModTags.Items.YEAST_INGREDIENTS)
                .requires(Items.SUGAR)
                .unlockedBy("has_yeast_ingredient_item", has(ModTags.Items.YEAST_INGREDIENTS))
                .save(recipeOutput);

    }
}