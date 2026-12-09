package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.ItemSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;

public class ItemGeneralCategoryModel extends ItemEditorCategoryModel {
    public ItemGeneralCategoryModel(ItemEditorModel editor) {
        super(ModTexts.GENERAL, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new ItemSelectionEntryModel(this, ModTexts.ITEM_ID, getData().getStringOr("id", ""), value -> getContext().getTag().putString("id", value)),
                new IntegerEntryModel(this, ModTexts.COUNT, getData().getIntOr("count", 0), value -> getContext().getTag().putInt("count", value)),
                new IntegerEntryModel(this, ModTexts.DAMAGE, getTag().getIntOr("minecraft:damage", 0), this::setDamage),
                new BooleanEntryModel(this, ModTexts.UNBREAKABLE, getTag().contains("minecraft:unbreakable"), this::setUnbreakable)
        );
    }

    private void setDamage(int value) {
        if (value == 0) {
            getTag().remove("minecraft:damage");
        } else {
            getTag().putInt("minecraft:damage", value);
        }
    }

    private void setUnbreakable(boolean value) {
        if (value) {
            getTag().put("minecraft:unbreakable", new net.minecraft.nbt.CompoundTag());
        } else {
            getTag().remove("minecraft:unbreakable");
        }
    }
}
