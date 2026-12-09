package com.github.franckyi.ibeeditor.common;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;

public final class EditorData {
    private EditorData() {}

    public static CompoundTag writeItem(ItemStack item, HolderLookup.Provider registries) {
        return (CompoundTag) item.save(registries, new CompoundTag());
    }

    public static ItemStack readItem(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("Count") || tag.contains("tag")) tag = upgradeLegacy(tag, References.ITEM_STACK);
        return ItemStack.parse(registries, tag).orElse(ItemStack.EMPTY);
    }

    public static CompoundTag upgradeLegacy(CompoundTag tag, com.mojang.datafixers.DSL.TypeReference type) {
        return (CompoundTag) net.minecraft.util.datafix.DataFixers.getDataFixer().update(type,
                new com.mojang.serialization.Dynamic<>(NbtOps.INSTANCE, tag.copy()), 3700,
                net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion()).getValue();
    }

    public static CompoundTag writeEntity(Entity entity) {
        CompoundTag tag = new CompoundTag();
        entity.saveWithoutId(tag);
        tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        return tag;
    }

    public static void loadEntity(Entity entity, CompoundTag tag) {
        UUID uuid = entity.getUUID();
        entity.load(tag);
        entity.setUUID(uuid);
    }

    public static MutableComponent readText(Tag tag, HolderLookup.Provider registries) {
        if (tag == null) return Component.empty();
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        if (tag instanceof net.minecraft.nbt.StringTag) {
            return ComponentSerialization.FLAT_CODEC.parse(ops, tag).getOrThrow().copy();
        }
        return ComponentSerialization.CODEC.parse(ops, tag).getOrThrow().copy();
    }

    public static Tag writeText(Component text, HolderLookup.Provider registries) {
        return ComponentSerialization.FLAT_CODEC
                .encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), text).getOrThrow();
    }

    public static MutableComponent readJsonText(Tag tag, HolderLookup.Provider registries) {
        return tag == null ? Component.empty() : Component.Serializer.fromJson(tag.getAsString(), registries);
    }

    public static Tag writeJsonText(Component text, HolderLookup.Provider registries) {
        return net.minecraft.nbt.StringTag.valueOf(Component.Serializer.toJson(text, registries));
    }
}
