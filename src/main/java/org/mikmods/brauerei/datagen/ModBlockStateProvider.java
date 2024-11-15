package org.mikmods.brauerei.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.mikmods.brauerei.Brauerei;
import org.mikmods.brauerei.registry.ModBlocks;
import org.mikmods.brauerei.block.ClimbingCropBlock;
import org.mikmods.brauerei.block.PlantGrowthSupportBlock;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Brauerei.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
    	this.plantGrowthSupportBlockWithItem(ModBlocks.PLANT_GROWTH_SUPPORT.get(),
    			ResourceLocation.withDefaultNamespace("block/oak_planks"), Brauerei.rl("block/plant_growth_support_side"));
    	this.climbingCrop(ModBlocks.HOPS_CROP.get());
    }
    
    private void climbingCrop(ClimbingCropBlock block) {
    	MultiPartBlockStateBuilder builder = this.plantGrowthSupportBlock(block,
    			ResourceLocation.withDefaultNamespace("block/oak_planks"),
    			Brauerei.rl("block/plant_growth_support_side"));
    	
    	ResourceLocation baseName = BuiltInRegistries.BLOCK.getKey(block);
    	for (int i = 0; i <= block.getMaxAge(); i++) {
    		ResourceLocation path = ResourceLocation.fromNamespaceAndPath(
    				baseName.getNamespace(), "block/" + baseName.getPath() + "_stage_" + i);
    		ModelFile cropModel = this.models().singleTexture(path.toString(),
        			Brauerei.rl("block/climbing_crop"), path)
        			.texture("particle", path)
        			.renderType("cutout");
        	builder.part().modelFile(cropModel).addModel().condition(block.getAgeProperty(), i);
    	}
    }
    
    private void plantGrowthSupportBlockWithItem(Block block, ResourceLocation postTexture,
    		ResourceLocation sideTexture) {
        String baseName = BuiltInRegistries.BLOCK.getKey(block).toString();
        // Add block model
        this.plantGrowthSupportBlock(block, postTexture, sideTexture);
        // Add item model
        this.itemModels().singleTexture(baseName, Brauerei.rl("block/plant_growth_support_inventory"), "post", postTexture)
        	.texture("side", sideTexture).renderType("cutout");
    }
    
    private MultiPartBlockStateBuilder plantGrowthSupportBlock(Block block, ResourceLocation postTexture,
    		ResourceLocation sideTexture) {
    	String baseName = BuiltInRegistries.BLOCK.getKey(block).toString();
    	return this.fourWayBlock(block,
                models().singleTexture(baseName + "_post", Brauerei.rl("block/growth_support_post"), "post", postTexture)
                	.texture("particle", postTexture),
                models().singleTexture(baseName + "_post_longer", Brauerei.rl("block/growth_support_post_extension"), "post", postTexture)
                	.texture("particle", postTexture),
                models().singleTexture(baseName + "_side", Brauerei.rl("block/growth_support_side"), "side", sideTexture)
                	.texture("particle", sideTexture)
                	.renderType("cutout"));
    }
    
    private MultiPartBlockStateBuilder fourWayBlock(Block block, ModelFile post, ModelFile postExtension, ModelFile side) {
        MultiPartBlockStateBuilder builder = this.getMultipartBuilder(block)
                .part().modelFile(post).addModel().end()
                .part().modelFile(postExtension).addModel().condition(PlantGrowthSupportBlock.ON_FARMLAND, true).end();
        return this.fourWayMultipart(builder, side, false);
    }
    
    private MultiPartBlockStateBuilder fourWayMultipart(MultiPartBlockStateBuilder builder, ModelFile side, boolean uvLock) {
        PlantGrowthSupportBlock.PROPERTY_BY_DIRECTION.forEach((dir, value) -> {
            builder.part().modelFile(side).rotationY((((int) dir.toYRot()) + 180) % 360).uvLock(uvLock).addModel()
            .condition(value, true);
        });
        return builder;
    }

    /*private void blockWithItem(DeferredBlock<?> deferredBlock) {
        simpleBlockWithItem(deferredBlock.get(), cubeAll(deferredBlock.get()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("brauerei:block/" + deferredBlock.getId().getPath()));
    }

    private void blockItem(DeferredBlock<?> deferredBlock, String appendix) {
        simpleBlockItem(deferredBlock.get(), new ModelFile.UncheckedModelFile("brauerei:block/" + deferredBlock.getId().getPath() + appendix));
    }*/
}
