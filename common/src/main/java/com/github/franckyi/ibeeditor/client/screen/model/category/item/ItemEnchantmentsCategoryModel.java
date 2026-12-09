package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;

public class ItemEnchantmentsCategoryModel extends ItemEditorCategoryModel {
    private CompoundTag newEnch;
    private boolean hadShowInTooltip;
    private boolean showInTooltip;

    private String componentKey() {
        return "minecraft:enchanted_book".equals(getContext().getTag().getString("id")) ? "minecraft:stored_enchantments" : "minecraft:enchantments";
    }

    public ItemEnchantmentsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ENCHANTMENTS, editor);
    }

    private CompoundTag levels(CompoundTag component) {
        if (component.contains("levels", Tag.TAG_COMPOUND)) {
            return component.getCompound("levels");
        }
        CompoundTag levels = new CompoundTag();
        for (String key : component.getAllKeys()) {
            if (!"show_in_tooltip".equals(key)) {
                levels.put(key, component.get(key));
            }
        }
        return levels;
    }

    @Override
    protected void setupEntries() {
        CompoundTag component = getTag().getCompound(componentKey());
        hadShowInTooltip = component.contains("show_in_tooltip");
        showInTooltip = hadShowInTooltip && component.getBoolean("show_in_tooltip");
        levels(component).getAllKeys().stream()
                .map(id -> createEnchantment(id, ((NumericTag) levels(component).get(id)).getAsInt()))
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.ENCHANTMENTS;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createEnchantment("", 1);
    }

    private EnchantmentEntryModel createEnchantment(String id, int level) {
        return new EnchantmentEntryModel(this, id, level, this::addEnchantment);
    }

    private void addEnchantment(String id, int lvl) {
        newEnch.putInt(net.minecraft.resources.ResourceLocation.parse(id).toString(), lvl);
    }

    @Override
    public void apply() {
        newEnch = new CompoundTag();
        super.apply();
        if (!newEnch.isEmpty()) {
            CompoundTag component = new CompoundTag();
            component.put("levels", newEnch);
            if (hadShowInTooltip) {
                component.putBoolean("show_in_tooltip", showInTooltip);
            }
            getOrCreateTag().put(componentKey(), component);
        } else if (getOrCreateTag().contains(componentKey())) {
            getOrCreateTag().remove(componentKey());
        }
    }
}
