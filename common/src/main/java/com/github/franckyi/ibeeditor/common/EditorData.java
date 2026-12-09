package com.github.franckyi.ibeeditor.common;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.nbt.Tag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public final class EditorData {
    private EditorData() {}

    public static CompoundTag writeItem(ItemStack item, HolderLookup.Provider registries) {
        return (CompoundTag) ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), item).getOrThrow();
    }

    public static ItemStack readItem(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("Count") || tag.contains("tag")) tag = upgradeLegacy(tag, net.minecraft.util.datafix.fixes.References.ITEM_STACK);
        return ItemStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
    }

    public static CompoundTag upgradeLegacy(CompoundTag tag, com.mojang.datafixers.DSL.TypeReference type) {
        return (CompoundTag) net.minecraft.util.datafix.DataFixers.getDataFixer().update(type,
                new com.mojang.serialization.Dynamic<>(NbtOps.INSTANCE, tag.copy()), 3700,
                net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
    }

    public static CompoundTag writeEntity(Entity entity) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        var tag = output.buildResult();
        tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
        return tag;
    }

    public static void loadEntity(Entity entity, CompoundTag tag) {
        var uuid = entity.getUUID();
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), tag));
        entity.setUUID(uuid);
    }

    public static MutableComponent readText(Tag tag, HolderLookup.Provider registries) {
        return tag == null ? Component.empty() : ComponentSerialization.CODEC
                .parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow().copy();
    }

    public static Tag writeText(Component text, HolderLookup.Provider registries) {
        return ComponentSerialization.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), text).getOrThrow();
    }
}
