package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.ibeeditor.common.EditorData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EntitySpawnRequest;
import net.minecraft.world.level.storage.TagValueInput;

public final class ClientData {
    private ClientData() {}
    public static HolderLookup.Provider registries() { return Minecraft.getInstance().level.registryAccess(); }
    public static CompoundTag writeItem(ItemStack item) { return EditorData.writeItem(item, registries()); }
    public static ItemStack readItem(CompoundTag tag) { return EditorData.readItem(tag, registries()); }
    public static MutableComponent readText(Tag tag) { return EditorData.readText(tag, registries()); }
    public static Tag writeText(Component text) { return EditorData.writeText(text, registries()); }
    public static Entity createEntity(CompoundTag tag) {
        return EntityType.create(TagValueInput.create(ProblemReporter.DISCARDING, registries(), tag),
                Minecraft.getInstance().level, new EntitySpawnRequest(EntitySpawnReason.LOAD, false)).orElse(null);
    }
}
