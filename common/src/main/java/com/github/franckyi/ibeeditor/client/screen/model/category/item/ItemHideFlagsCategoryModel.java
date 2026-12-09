package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.HideFlagEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;
import java.util.Locale;

public class ItemHideFlagsCategoryModel extends ItemEditorCategoryModel {
    public ItemHideFlagsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.HIDE_FLAGS, editor);
    }

    @Override
    protected void setupEntries() {
        Arrays.stream(HideFlag.values())
                .map(flag -> new HideFlagEntryModel(this, flag, isHidden(flag), value -> setHidden(flag, value)))
                .forEach(getEntries()::add);
    }

    private boolean isHidden(HideFlag flag) {
        if (flag == HideFlag.TOOLTIP) {
            return getTag().contains("minecraft:hide_tooltip");
        }
        for (String key : flag.components) {
            Tag tag = getTag().get(key);
            if (tag instanceof CompoundTag compound && compound.contains("show_in_tooltip") && !compound.getBoolean("show_in_tooltip")) {
                return true;
            }
        }
        return false;
    }

    private void setHidden(HideFlag flag, boolean value) {
        if (flag == HideFlag.TOOLTIP) {
            if (value) getTag().put("minecraft:hide_tooltip", new CompoundTag());
            else getTag().remove("minecraft:hide_tooltip");
            return;
        }
        for (String key : flag.components) {
            Tag tag = getTag().get(key);
            if (tag instanceof CompoundTag compound) {
                compound.putBoolean("show_in_tooltip", !value);
            } else if (value && tag instanceof NumericTag numeric) {
                CompoundTag compound = new CompoundTag();
                compound.putInt("rgb", numeric.getAsInt());
                compound.putBoolean("show_in_tooltip", false);
                getTag().put(key, compound);
            }
        }
    }

    public enum HideFlag {
        ENCHANTMENTS("minecraft:enchantments", "minecraft:stored_enchantments"),
        ATTRIBUTE_MODIFIERS("minecraft:attribute_modifiers"),
        UNBREAKABLE("minecraft:unbreakable"),
        CAN_DESTROY("minecraft:can_break"),
        CAN_PLACE_ON("minecraft:can_place_on"),
        DYED("minecraft:dyed_color"),
        ARMOR_TRIMS("minecraft:trim"),
        TOOLTIP("minecraft:hide_tooltip");

        final String[] components;

        HideFlag(String... components) {
            this.components = components;
        }

        public MutableComponent getName() {
            return ModTexts.gui(name().toLowerCase(Locale.ROOT));
        }

        public int getValue() {
            return 1 << ordinal();
        }
    }
}
