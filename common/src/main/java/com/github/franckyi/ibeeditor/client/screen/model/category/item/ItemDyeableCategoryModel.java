package com.github.franckyi.ibeeditor.client.screen.model.category.item;
import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.ArmorColorEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
public class ItemDyeableCategoryModel extends ItemEditorCategoryModel {
    public ItemDyeableCategoryModel(ItemEditorModel editor) { super(ModTexts.ARMOR_COLOR, editor); }
    @Override protected void setupEntries() {
        getEntries().add(new ArmorColorEntryModel(this, getTag().getIntOr("minecraft:dyed_color", Color.NONE), value -> {
            if (value == Color.NONE) getTag().remove("minecraft:dyed_color");
            else getTag().putInt("minecraft:dyed_color", value);
        }));
    }
}
