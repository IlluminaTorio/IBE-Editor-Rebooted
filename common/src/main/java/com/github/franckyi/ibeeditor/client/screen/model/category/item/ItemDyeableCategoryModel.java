package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

public class ItemDyeableCategoryModel extends ItemEditorCategoryModel {
    public ItemDyeableCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ARMOR_COLOR, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().add(new ArmorColorEntryModel(this, getDyedColor(), value -> {
            if (value == Color.NONE) getTag().remove("minecraft:dyed_color");
            else getTag().putInt("minecraft:dyed_color", value);
        }));
    }

    private int getDyedColor() {
        Tag tag = getTag().get("minecraft:dyed_color");
        if (tag instanceof NumericTag numeric) return numeric.getAsInt();
        if (tag instanceof CompoundTag compound) return compound.getInt("rgb");
        return Color.NONE;
    }
}
