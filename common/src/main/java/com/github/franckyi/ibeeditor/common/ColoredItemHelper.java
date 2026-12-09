package com.github.franckyi.ibeeditor.common;

import com.github.franckyi.guapi.api.Color;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.DyedItemColor;

import java.util.List;
import java.util.Optional;

public final class ColoredItemHelper {
    private ColoredItemHelper() {}

    public static ItemStack createColoredPotionItem(ResourceLocation potionId, int color) {
        ItemStack result = new ItemStack(Items.POTION);
        Optional<net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>> potion = potionId == null
                ? Optional.empty()
                : BuiltInRegistries.POTION.getHolder(potionId).map(h -> (net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>) h);
        result.set(DataComponents.POTION_CONTENTS, new PotionContents(potion,
                color == Color.NONE ? Optional.empty() : Optional.of(color), List.of()));
        return result;
    }

    public static ItemStack createColoredArmorItem(ItemStack armorItem, int color) {
        var result = armorItem.copy();
        if (color == Color.NONE) result.remove(DataComponents.DYED_COLOR);
        else result.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        return result;
    }
}
