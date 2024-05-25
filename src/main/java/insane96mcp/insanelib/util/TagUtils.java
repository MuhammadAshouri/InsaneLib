package insane96mcp.insanelib.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class TagUtils {
    public static boolean isItemInTag(Item item, ResourceLocation tag) {
        TagKey<Item> tagKey = TagKey.create(Registries.ITEM, tag);
        return item.builtInRegistryHolder().is(tagKey);
    }

    public static boolean isItemInTag(Item item, TagKey<Item> tagKey) {
        return item.builtInRegistryHolder().is(tagKey);
    }

    public static boolean isBlockInTag(Block block, ResourceLocation tag) {
        TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, tag);
        return block.builtInRegistryHolder().is(tagKey);
    }

    public static boolean isBlockInTag(Block block, TagKey<Block> tagKey) {
        return block.builtInRegistryHolder().is(tagKey);
    }

    public static boolean isEntityInTag(Entity entity, ResourceLocation tag) {
        return isEntityTypeInTag(entity.getType(), tag);
    }

    public static boolean isEntityTypeInTag(EntityType<?> entityType, ResourceLocation tag) {
        TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, tag);
        return entityType.builtInRegistryHolder().is(tagKey);
    }

    public static boolean isEntityInTag(Entity entity, TagKey<EntityType<?>> tagKey) {
        return isEntityTypeInTag(entity.getType(), tagKey);
    }

    public static boolean isEntityTypeInTag(EntityType<?> entityType, TagKey<EntityType<?>> tagKey) {
        return entityType.is(tagKey);
    }
}
