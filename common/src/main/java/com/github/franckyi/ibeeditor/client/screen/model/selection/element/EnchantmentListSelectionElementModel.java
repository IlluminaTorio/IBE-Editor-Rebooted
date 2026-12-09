package com.github.franckyi.ibeeditor.client.screen.model.selection.element;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnchantmentListSelectionElementModel extends ItemListSelectionElementModel {
    private final net.minecraft.core.Holder<Enchantment> enchantment;

    public EnchantmentListSelectionElementModel(String name, ResourceLocation id, net.minecraft.core.Holder<Enchantment> enchantment, ItemStack item) {
        super(name, id, item);
        this.enchantment = enchantment;
    }

    public net.minecraft.core.Holder<Enchantment> getEnchantment() {
        return enchantment;
    }
}
