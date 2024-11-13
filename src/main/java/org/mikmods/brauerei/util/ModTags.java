package org.mikmods.brauerei.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.mikmods.brauerei.Brauerei;

public class ModTags {
    public static class Blocks {

        private static TagKey<Block> createTag(String name) {
            return BlockTags.create(Brauerei.rl(name));
        }
    }

    public static class Items {
        public static final TagKey<Item> YEAST_INGREDIENTS = createTag("yeast_ingredients");

        private static TagKey<Item> createTag(String name) {
            return ItemTags.create(Brauerei.rl(name));
        }
    }
}
