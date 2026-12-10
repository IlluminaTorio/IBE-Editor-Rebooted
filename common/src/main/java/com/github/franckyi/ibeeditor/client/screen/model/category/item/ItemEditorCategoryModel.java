package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.EditorCategoryModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;

public abstract class ItemEditorCategoryModel extends EditorCategoryModel {
    protected ItemEditorCategoryModel(Component name, ItemEditorModel parent) {
        super(name, parent);
    }

    @Override
    public ItemEditorModel getParent() {
        return (ItemEditorModel) super.getParent();
    }

    protected CompoundTag getData() {
        return getContext().getTag();
    }

    protected CompoundTag getTag() {
        if (!(getData().get("components") instanceof CompoundTag)) getData().put("components", new CompoundTag());
        return getData().getCompoundOrEmpty("components");
    }

    protected CompoundTag getSubTag(String name) {
        return getTag().getCompoundOrEmpty(name);
    }

    protected CompoundTag getOrCreateTag() {
        if (!getData().contains("components")) {
            var tag = new CompoundTag();
            getData().put("components", tag);
            return tag;
        }
        return getTag();
    }

    protected CompoundTag getOrCreateSubTag(String name) {
        if (!getOrCreateTag().contains(name)) {
            var tag = new CompoundTag();
            getTag().put(name, tag);
            return tag;
        }
        return getSubTag(name);
    }
}
