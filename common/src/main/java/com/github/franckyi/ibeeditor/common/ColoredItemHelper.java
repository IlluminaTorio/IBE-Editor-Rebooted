package com.github.franckyi.ibeeditor.common;
import com.github.franckyi.guapi.api.Color;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.alchemy.PotionContents;
import java.util.Optional;
import java.util.List;
public final class ColoredItemHelper {
    public static ItemStack createColoredPotionItem(Identifier potionId, int color) {
        ItemStack result = new ItemStack(Items.POTION);
        result.set(DataComponents.POTION_CONTENTS, new PotionContents(potionId == null ? Optional.empty() : BuiltInRegistries.POTION.get(potionId).map(holder -> (net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion>) holder), color == Color.NONE ? Optional.empty() : Optional.of(color), List.of(), Optional.empty()));
        return result;
    }
    public static ItemStack createColoredArmorItem(ItemStack armorItem, int color) {
        var result = armorItem.copy();
        if (color == Color.NONE) result.remove(DataComponents.DYED_COLOR);
        else result.set(DataComponents.DYED_COLOR, new DyedItemColor(color));
        return result;
    }
}
