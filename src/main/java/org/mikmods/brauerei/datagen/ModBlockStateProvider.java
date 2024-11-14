package org.mikmods.brauerei.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Function;

import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModBlocks;
import org.mikmods.brauerei.block.HopsCropBlock;
import org.mikmods.brauerei.block.PlantGrowthSupportBlock;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Brauerei.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
    	this.makeHopCrop((CropBlock)ModBlocks.HOPS_CROP.get(), "hops_stage_", "hops_stage_");
    	
    	this.plantGrowthSupportBlock(ModBlocks.PLANT_GROWTH_SUPPORT.get(),
    			ResourceLocation.withDefaultNamespace("block/oak_planks"), Brauerei.rl("block/plant_growth_support_side"));
    }
    
    public void plantGrowthSupportBlock(Block block, ResourceLocation postTexture,
    		ResourceLocation sideTexture) {
        String baseName = BuiltInRegistries.BLOCK.getKey(block).toString();
        // Add block model
        this.fourWayBlock(block,
                models().singleTexture(baseName + "_post", Brauerei.rl("block/growth_support_post"), "post", postTexture)
                	.texture("particle", postTexture),
                models().singleTexture(baseName + "_post_longer", Brauerei.rl("block/growth_support_post_extension"), "post", postTexture)
                	.texture("particle", postTexture),
                models().singleTexture(baseName + "_side", Brauerei.rl("block/growth_support_side"), "side", sideTexture)
                	.texture("particle", sideTexture)
                	.renderType("cutout"));
        // Add item model
        this.itemModels().singleTexture(baseName, Brauerei.rl("block/plant_growth_support_inventory"), "post", postTexture)
        	.texture("side", sideTexture).renderType("cutout");
    }
    
    public void fourWayBlock(Block block, ModelFile post, ModelFile postExtension, ModelFile side) {
        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block)
                .part().modelFile(post).addModel().end()
                .part().modelFile(postExtension).addModel().condition(PlantGrowthSupportBlock.ON_FARMLAND, true).end();
        this.fourWayMultipart(builder, side, false);
    }
    
    public void fourWayMultipart(MultiPartBlockStateBuilder builder, ModelFile side, boolean uvLock) {
        PlantGrowthSupportBlock.PROPERTY_BY_DIRECTION.forEach((dir, value) -> {
            builder.part().modelFile(side).rotationY((((int) dir.toYRot()) + 180) % 360).uvLock(uvLock).addModel()
            .condition(value, true);
        });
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
