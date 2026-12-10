package com.github.franckyi.ibeeditor.client.screen.model.category.block;

import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class BlockContainerCategoryModel extends BlockEditorCategoryModel {
    public BlockContainerCategoryModel(BlockEditorModel editor) {
        super(ModTexts.CONTAINER, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new TextEntryModel(this, ModTexts.CUSTOM_NAME, getCustomName(), this::setCustomName),
                new StringEntryModel(this, ModTexts.LOCK_CODE, getLockCode(), this::setLockCode)
        );
    }

    private MutableComponent getCustomName() {
        return EditorData.readText(getData().get("CustomName"), getContext().getRegistries());
    }

    private void setCustomName(MutableComponent value) {
        if (!value.getString().isEmpty()) {
            getData().put("CustomName", EditorData.writeText(value, getContext().getRegistries()));
        } else {
            getData().remove("CustomName");
        }
    }

    private void setLockCode(String value) {
        if (java.util.Objects.equals(value, getLockCode())) return;
        if (value == null || value.isBlank()) {
            getData().remove("lock");
            return;
        }
        net.minecraft.nbt.CompoundTag predicate;
        try {
            if (value.startsWith("{")) predicate = net.minecraft.nbt.TagParser.parseCompoundFully(value);
            else {
                predicate = new net.minecraft.nbt.CompoundTag();
                var components = new net.minecraft.nbt.CompoundTag();
                components.put("minecraft:custom_name", EditorData.writeText(Component.literal(value), getContext().getRegistries()));
                predicate.put("components", components);
            }
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) {
            throw new IllegalArgumentException(error.getMessage(), error);
        }
        net.minecraft.world.LockCode.CODEC.parse(getContext().getRegistries().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), predicate).getOrThrow();
        getData().put("lock", predicate);
    }

    private String getLockCode() {
        var lock = getData().getCompoundOrEmpty("lock");
        if (lock.isEmpty()) return "";
        var components = lock.getCompoundOrEmpty("components");
        if (lock.size() == 1 && components.size() == 1 && components.contains("minecraft:custom_name")) {
            return EditorData.readText(components.get("minecraft:custom_name"), getContext().getRegistries()).getString();
        }
        return lock.toString();
    }
}
