package insane96mcp.insanelib.data;


import com.google.gson.*;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.reflect.TypeToken;
import insane96mcp.insanelib.base.ConfigOption;
import insane96mcp.insanelib.util.LogHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.fluids.FluidStack;
import org.apache.commons.lang3.NotImplementedException;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

//TODO Maybe finally use generics thanks to Holders
@JsonAdapter(IdTagMatcher.Serializer.class)
public class IdTagMatcher implements StringRepresentable {
    public Type type;
    public ResourceLocation location;
    @Nullable
    public ResourceLocation dimension;

    public IdTagMatcher(Type type, ResourceLocation location, @Nullable ResourceLocation dimension) {
        Objects.requireNonNull(type, "type can't be null");
        Objects.requireNonNull(location, "location can't be null");

        this.type = type;
        this.location = location;
        this.dimension = dimension;
    }

    public IdTagMatcher(Type type, ResourceLocation location) {
        this(type, location, null);
    }

    public IdTagMatcher(Type type, String location, @Nullable String dimension) {
        this(type, ResourceLocation.tryParse(location), dimension == null ? null : ResourceLocation.tryParse(dimension));
    }

    public IdTagMatcher(Type type, String location) {
        this(type, ResourceLocation.tryParse(location), null);
    }

    public static IdTagMatcher newId(String location) {
        return newId(location, null);
    }
    public static IdTagMatcher newId(String location, @Nullable String dimension) {
        return new IdTagMatcher(Type.ID, location, dimension);
    }

    public static IdTagMatcher newTag(String location) {
        return newTag(location, null);
    }
    public static IdTagMatcher newTag(String location, @Nullable String dimension) {
        return new IdTagMatcher(Type.TAG, location, dimension);
    }
    /**
     * Returns null if it can't parse the line
     */
    @Nullable
    public static IdTagMatcher parseLine(String line) {
        String[] split = line.split(",");
        if (split.length < 1 || split.length > 2) {
            LogHelper.warn("Invalid line \"%s\". Format must be modid:entry_or_tag,modid:dimension", line);
            return null;
        }
        ResourceLocation dimension = null;
        if (split.length == 2) {
            dimension = ResourceLocation.tryParse(split[1]);
            if (dimension == null) {
                LogHelper.warn(String.format("Invalid dimension. Ignoring it. '%s'", line));
            }
        }
        if (split[0].startsWith("#")) {
            ResourceLocation tag = ResourceLocation.tryParse(split[0].substring(1));
            if (tag == null) {
                LogHelper.warn("Tag is not valid. '%s'", line);
                return null;
            }
            return new IdTagMatcher(Type.TAG, tag, dimension);
        }
        else {
            ResourceLocation id = ResourceLocation.tryParse(split[0]);
            if (id == null) {
                LogHelper.warn("Id is not valid. '%s'", line);
                return null;
            }
            return new IdTagMatcher(Type.ID, id, dimension);
        }
    }

    public static ArrayList<? extends IdTagMatcher> parseStringList(List<? extends String> list) {
        ArrayList<IdTagMatcher> idTagMatchers = new ArrayList<>();
        for (String line : list) {
            IdTagMatcher idTagMatcher = IdTagMatcher.parseLine(line);
            if (idTagMatcher != null)
                idTagMatchers.add(idTagMatcher);
        }
        return idTagMatchers;
    }

    public boolean matchesDimension(@Nullable ResourceLocation dimensionId) {
        return this.dimension == null || this.dimension.equals(dimensionId);
    }

    public boolean matchesBlock(Block block) {
        return matchesBlock(block, null);
    }

    public boolean matchesBlock(Block block, @Nullable ResourceLocation dimensionId) {
        if (this.type == Type.TAG) {
            TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, this.location);
            if (!block.builtInRegistryHolder().is(tagKey))
                return false;
        }
        else {
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
            //noinspection ConstantValue
            if (id == null || !id.equals(this.location))
                return false;
        }
        return this.matchesDimension(dimensionId);
    }

    public boolean matchesBlock(BlockState state) {
        return matchesBlock(state.getBlock(), null);
    }

    public boolean matchesBlock(BlockState state, @Nullable ResourceLocation dimensionId) {
        return matchesBlock(state.getBlock(), dimensionId);
    }

    public boolean matchesItem(Item item) {
        return matchesItem(item, null);
    }

    public boolean matchesItem(Item item, @Nullable ResourceLocation dimensionId) {
        if (this.type == Type.TAG) {
            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, this.location);
            if (!item.builtInRegistryHolder().is(tagKey))
                return false;
        }
        else {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            //noinspection ConstantValue
            if (id == null || !id.equals(this.location))
                return false;
        }
        return this.matchesDimension(dimensionId);
    }

    public boolean matchesItem(ItemStack stack) {
        return matchesItem(stack.getItem(), null);
    }

    public boolean matchesItem(ItemStack stack, @Nullable ResourceLocation dimensionId) {
        return matchesItem(stack.getItem(), dimensionId);
    }

    public boolean matchesFluid(Fluid fluid) {
        return matchesFluid(fluid, null);
    }

    public boolean matchesFluid(Fluid fluid, @Nullable ResourceLocation dimensionId) {
        if (this.type == Type.TAG) {
            TagKey<Fluid> tagKey = TagKey.create(Registries.FLUID, this.location);
            if (!fluid.builtInRegistryHolder().is(tagKey))
                return false;
        }
        else {
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
            //noinspection ConstantValue
            if (id == null || !id.equals(this.location))
                return false;
        }
        return this.matchesDimension(dimensionId);
    }

    public boolean matchesEntity(Entity entity) {
        return matchesEntity(entity.getType(), null);
    }
    public boolean matchesEntity(Entity entity, @Nullable ResourceLocation dimensionId) {
        return matchesEntity(entity.getType(), dimensionId);
    }
    public boolean matchesEntity(EntityType<?> entityType) {
        return matchesEntity(entityType, null);
    }

    public boolean matchesEntity(EntityType<?> entityType, @Nullable ResourceLocation dimensionId) {
        if (this.type == Type.TAG) {
            TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, this.location);
            if (!entityType.builtInRegistryHolder().is(tagKey))
                return false;
        }
        else {
            ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
            //noinspection ConstantValue
            if (id == null || !id.equals(this.location))
                return false;
        }
        return this.matchesDimension(dimensionId);
    }

    public boolean matchesBiome(Holder<Biome> biome) {
        return matchesBiome(biome, null);
    }

    public boolean matchesBiome(Holder<Biome> biome, @Nullable ResourceLocation dimensionId) {
        if (this.type == Type.TAG) {
            TagKey<Biome> tagKey = TagKey.create(Registries.BIOME, this.location);
            if (!biome.is(tagKey))
                return false;
        }
        else {
            if (!biome.is(this.location))
                return false;
        }
        return this.matchesDimension(dimensionId);
    }

    public boolean matchesEnchantment(Enchantment enchantment) {
        return matchesEnchantment(enchantment, null);
    }

    public boolean matchesEnchantment(Enchantment enchantment, @Nullable ResourceLocation dimensionId) {
        ItemStack stack = new ItemStack(Blocks.ACACIA_PLANKS);
        stack.getAllEnchantments();
        /*if (this.type == Type.TAG) {
            TagKey<Enchantment> tagKey = TagKey.create(Registries.ENCHANTMENT, this.location);
            if (!enchantment.builtInRegistryHolder().is(tagKey))
                return false;
        }
        else {
            ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
            if (id == null || !id.equals(this.location))
                return false;
        }
        return this.matchesDimension(dimensionId);*/
        throw new NotImplementedException("matchesEnchantment not yet implemented");
    }

    public List<Block> getAllBlocks() {
        if (this.type == Type.ID) {
            if (!BuiltInRegistries.BLOCK.containsKey(this.location))
                return new ArrayList<>();
            Block block = BuiltInRegistries.BLOCK.get(this.location);
            //noinspection ConstantValue
            if (block != null)
                return new ArrayList<>(List.of(block));
            return new ArrayList<>();
        }
        else {
            TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, this.location);
            Optional<HolderSet.Named<Block>> blockTag = BuiltInRegistries.BLOCK.getTag(tagKey);
            return blockTag.map(holders -> holders.stream().map(Holder::value).toList()).orElse(new ArrayList<>());
        }
    }

    public List<Item> getAllItems() {
        if (this.type == Type.ID) {
            if (!BuiltInRegistries.ITEM.containsKey(this.location))
                return new ArrayList<>();
            Item item = BuiltInRegistries.ITEM.get(this.location);
            //noinspection ConstantValue
            if (item != null)
                return new ArrayList<>(List.of(item));
            return new ArrayList<>();
        }
        else {
            TagKey<Item> tagKey = TagKey.create(Registries.ITEM, this.location);
            Optional<HolderSet.Named<Item>> itemTag = BuiltInRegistries.ITEM.getTag(tagKey);
            return itemTag.map(holders -> holders.stream().map(Holder::value).toList()).orElse(new ArrayList<>());
        }
    }

    public List<ItemStack> getAllItemStacks() {
        List<ItemStack> itemStacks = new ArrayList<>();
        this.getAllItems().forEach(item -> itemStacks.add(new ItemStack(item)));
        return itemStacks;
    }

    public List<Fluid> getAllFluids() {
        if (this.type == Type.ID) {
            if (!BuiltInRegistries.FLUID.containsKey(this.location))
                return new ArrayList<>();
            Fluid fluid = BuiltInRegistries.FLUID.get(this.location);
            //noinspection ConstantValue
            if (fluid != null)
                return new ArrayList<>(List.of(fluid));
            return new ArrayList<>();
        }
        else {
            TagKey<Fluid> tagKey = TagKey.create(Registries.FLUID, this.location);
            Optional<HolderSet.Named<Fluid>> fluidTag = BuiltInRegistries.FLUID.getTag(tagKey);
            return fluidTag.map(holders -> holders.stream().map(Holder::value).toList()).orElse(new ArrayList<>());
        }
    }

    public List<FluidStack> getAllFluidStacks() {
        List<FluidStack> fluidStacks = new ArrayList<>();
        this.getAllFluids().forEach(item -> fluidStacks.add(new FluidStack(item, 1000)));
        return fluidStacks;
    }

    public List<EntityType<?>> getAllEntityTypes() {
        List<EntityType<?>> entityTypes = new ArrayList<>();
        if (this.type == Type.ID) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(this.location))
                return entityTypes;
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(this.location);
            if (entityType != null)
                entityTypes.add(entityType);
        }
        else {
            TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, this.location);
            Optional<HolderSet.Named<EntityType<?>>> entityTypeTag = BuiltInRegistries.ENTITY_TYPE.getTag(tagKey);
            entityTypes.addAll(entityTypeTag.map(holders -> holders.stream().map(Holder::value).toList()).orElse(new ArrayList<>()));
        }
        return entityTypes;
    }

    @Override
    public String getSerializedName() {
        String s = type == Type.TAG ? "#" : "";
        s += this.location.toString();
        if (this.dimension != null)
            s += "," + this.dimension;
        return s;
    }

    @Override
    public String toString() {
        String s = this.location.toString();
        if (this.type == Type.TAG)
            s = "#" + s;
        if (this.dimension != null)
            s += " in " + this.dimension;
        return s;
    }

    public static class Config extends ConfigOption<IdTagMatcher> {

        private final ModConfigSpec.ConfigValue<String> idTagMatcherValue;

        public Config(ModConfigSpec.Builder builder, String name, String description, IdTagMatcher defaultValue) {
            super(builder, name, description);
            idTagMatcherValue = builder.define(name, defaultValue.getSerializedName());
        }

        @Override
        public IdTagMatcher get() {
            return IdTagMatcher.parseLine(idTagMatcherValue.get());
        }

        @Override
        public void set(Object value) {
            this.idTagMatcherValue.set(((IdTagMatcher)value).getSerializedName());
        }

        @Nullable
        @Override
        public List<String> getConfigPath() {
            return idTagMatcherValue.getPath();
        }
    }

    public enum Type {
        ID,
        TAG
    }

    public static final java.lang.reflect.Type LIST_TYPE = new TypeToken<ArrayList<IdTagMatcher>>(){}.getType();

    public static class Serializer implements JsonDeserializer<IdTagMatcher>, JsonSerializer<IdTagMatcher> {
        @Override
        public IdTagMatcher deserialize(JsonElement json, java.lang.reflect.Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (json.isJsonPrimitive()) {
                String s = json.getAsString();
                return new IdTagMatcher(s.startsWith("#") ? Type.TAG : Type.ID, s.replace("#", ""));
            }

            String dimension = GsonHelper.getAsString(json.getAsJsonObject(), "dimension", "");
            ResourceLocation dimensionRL = ResourceLocation.tryParse(dimension);
            if (!dimension.isEmpty() && dimensionRL == null)
                throw new JsonParseException("Invalid dimension for IdTagMatcher: %s".formatted(dimension));

            String id = GsonHelper.getAsString(json.getAsJsonObject(), "id", "");
            String tag = GsonHelper.getAsString(json.getAsJsonObject(), "tag", "");
            if (!id.isEmpty() && !tag.isEmpty())
                throw new JsonParseException("Invalid IdTagMatcher containing both tag (%s) and id (%s)".formatted(tag, id));
            else if (id.isEmpty() && tag.isEmpty())
                throw new JsonParseException("Invalid IdTagMatcher containing both tag and id: %s".formatted(json.getAsString()));

            if (!id.isEmpty()) {
                ResourceLocation idRL = ResourceLocation.tryParse(id);
                if (idRL == null)
                    throw new JsonParseException("Invalid id for IdTagMatcher: %s".formatted(id));
                return new IdTagMatcher(Type.ID, idRL, dimensionRL);
            }
            else {
                ResourceLocation tagRL = ResourceLocation.tryParse(tag);
                if (tagRL == null)
                    throw new JsonParseException("Invalid tag for IdTagMatcher: %s".formatted(tag));
                return new IdTagMatcher(Type.TAG, tagRL, dimensionRL);
            }
        }

        @Override
        public JsonElement serialize(IdTagMatcher src, java.lang.reflect.Type typeOfSrc, JsonSerializationContext context) {
            if (src.dimension == null) {
                String ret = src.location.toString();
                if (src.type == Type.TAG)
                    ret = "#" + ret;
                return new JsonPrimitive(ret);
            }
            JsonObject jsonObject = new JsonObject();
            if (src.type == Type.ID) {
                jsonObject.addProperty("id", src.location.toString());
            }
            else {
                jsonObject.addProperty("tag", src.location.toString());
            }
            jsonObject.addProperty("dimension", src.dimension.toString());
            return jsonObject;
        }
    }
}