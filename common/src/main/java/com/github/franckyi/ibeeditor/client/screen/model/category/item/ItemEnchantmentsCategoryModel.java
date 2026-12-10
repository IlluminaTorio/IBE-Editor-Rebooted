package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.EnchantmentEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;

public class ItemEnchantmentsCategoryModel extends ItemEditorCategoryModel {
    private CompoundTag newEnch;
    private String componentKey() { return getContext().getTag().getStringOr("id", "").equals("minecraft:enchanted_book") ? "minecraft:stored_enchantments" : "minecraft:enchantments"; }

    public ItemEnchantmentsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ENCHANTMENTS, editor);
    }

    @Override
    protected void setupEntries() {
        getTag().getCompoundOrEmpty(componentKey()).entrySet().stream()
                .map(entry -> createEnchantment(entry.getKey(), ((net.minecraft.nbt.NumericTag) entry.getValue()).intValue()))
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

    private EnchantmentEntryModel createEnchantment(CompoundTag tag) {
        return createEnchantment(tag.getStringOr("id", ""), tag.getIntOr("lvl", 0));
    }

    private EnchantmentEntryModel createEnchantment(String id, int level) {
        return new EnchantmentEntryModel(this, id, level, this::addEnchantment);
    }

    private void addEnchantment(String id, int lvl) {
        newEnch.putInt(net.minecraft.resources.Identifier.parse(id).toString(), lvl);
    }

    @Override
    public void apply() {
        newEnch = new CompoundTag();
        super.apply();
        if (!newEnch.isEmpty()) {
            getOrCreateTag().put(componentKey(), newEnch);
        } else if (getOrCreateTag().contains(componentKey())) {
            getOrCreateTag().remove(componentKey());
        }
    }
}
