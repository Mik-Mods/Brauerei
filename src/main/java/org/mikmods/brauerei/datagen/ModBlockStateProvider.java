package org.mikmods.brauerei.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Function;

import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModBlocks;
import org.mikmods.brauerei.block.HopsCropBlock;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Brauerei.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
    	this.makeHopCrop((CropBlock)ModBlocks.HOPS_CROP.get(), "hops_stage_", "hops_stage_");
    	
    	this.simpleBlockWithItem(ModBlocks.PLANT_GROWTH_SUPPORT.get(),
    			this.models().withExistingParent("plant_growth_support", Brauerei.rl("growth_support"))
    			.texture("growth_support", ResourceLocation.withDefaultNamespace("block/oak_planks"))
    			.texture("particle", ResourceLocation.withDefaultNamespace("block/oak_planks")));
    }
    
    private void makeHopCrop(CropBlock block, String modelName, String textureName) {
        Function<BlockState, ConfiguredModel[]> function = state -> hopsStates(state, block, modelName, textureName);
        getVariantBuilder(block).forAllStates(function);
    }

    private ConfiguredModel[] hopsStates(BlockState state, CropBlock block, String modelName, String textureName) {
        ConfiguredModel[] models = new ConfiguredModel[1];
        models[0] = new ConfiguredModel(this.models().crop(modelName + state.getValue(((HopsCropBlock) block).getAgeProperty()),
                Brauerei.rl("block/" + textureName + state.getValue(((HopsCropBlock) block).getAgeProperty()))).renderType("cutout"));

        return models;
    }


    private void blockWithItem(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("brauerei:block/" + deferredBlock.getId().getPath()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock, String appendix) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("brauerei:block/" + deferredBlock.getId().getPath() + appendix));
    }
}
