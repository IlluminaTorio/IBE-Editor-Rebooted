package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.*;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.*;

public class ItemEditorModel extends StandardEditorModel {
    public ItemEditorModel(ItemEditorContext context) {
        super(context);
    }

    @Override
    public ItemEditorContext getContext() {
        return (ItemEditorContext) super.getContext();
    }

    @Override
    protected void setupCategories() {
        getCategories().addAll(
                new ItemGeneralCategoryModel(this),
                new ItemDisplayCategoryModel(this),
                new ItemEnchantmentsCategoryModel(this),
                new ItemAttributeModifiersCategoryModel(this),
                new ItemHideFlagsCategoryModel(this),
                new ItemBlockListCategoryModel(ModTexts.CAN_DESTROY, this, "CanDestroy")
        );
        Item item = getContext().getItemStack().getItem();
        if (item instanceof PotionItem || item instanceof TippedArrowItem) {
            getCategories().add(new ItemPotionEffectsCategoryModel(this));
        }
        if (getContext().getItemStack().is(net.minecraft.tags.ItemTags.CAULDRON_CAN_REMOVE_DYE) || getContext().getItemStack().has(net.minecraft.core.component.DataComponents.DYED_COLOR)) {
            getCategories().add(new ItemDyeableCategoryModel(this));
        }
        if (item instanceof BlockItem) {
            getCategories().add(new ItemBlockListCategoryModel(ModTexts.CAN_PLACE_ON, this, "CanPlaceOn"));
        }
    }

    @Override
    public void apply() {
        super.apply();
        var tag = getContext().getTag();
        var components = tag.getCompoundOrEmpty("components");
        for (String key : java.util.List.copyOf(components.keySet())) {
            if (key.startsWith("!") && components.contains(key.substring(1))) components.remove(key);
        }
        if (tag.contains("components") && tag.getCompoundOrEmpty("components").isEmpty()) {
            tag.remove("components");
        }
    }

}
