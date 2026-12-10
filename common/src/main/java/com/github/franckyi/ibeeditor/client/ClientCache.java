package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.*;
import com.github.franckyi.ibeeditor.common.ColoredItemHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ClientCache {
    private static List<String> itemSuggestions;
    private static List<ItemListSelectionElementModel> itemSelectionItems;
    private static List<String> blockSuggestions;
    private static List<ItemListSelectionElementModel> blockSelectionItems;
    private static List<String> enchantmentSuggestions;
    private static List<EnchantmentListSelectionElementModel> enchantmentSelectionItems;
    private static List<String> attributeSuggestions;
    private static List<ListSelectionElementModel> attributeSelectionItems;
    private static List<String> potionSuggestions;
    private static List<ItemListSelectionElementModel> potionSelectionItems;
    private static List<String> effectSuggestions;
    private static List<SpriteListSelectionElementModel> effectSelectionItems;

    public static void clear() {
        itemSuggestions = null; itemSelectionItems = null; blockSuggestions = null; blockSelectionItems = null;
        enchantmentSuggestions = null; enchantmentSelectionItems = null; attributeSuggestions = null; attributeSelectionItems = null;
        potionSuggestions = null; potionSelectionItems = null; effectSuggestions = null; effectSelectionItems = null;
    }

    public static List<String> getItemSuggestions() {
        return itemSuggestions == null ? itemSuggestions = buildSuggestions(BuiltInRegistries.ITEM) : itemSuggestions;
    }

    public static List<ItemListSelectionElementModel> getItemSelectionItems() {
        return itemSelectionItems == null ? itemSelectionItems = buildItemSelectionItems() : itemSelectionItems;
    }

    public static List<String> getBlockSuggestions() {
        return blockSuggestions == null ? blockSuggestions = buildSuggestions(BuiltInRegistries.BLOCK) : blockSuggestions;
    }

    public static List<ItemListSelectionElementModel> getBlockSelectionItems() {
        return blockSelectionItems == null ? blockSelectionItems = buildBlockSelectionItems() : blockSelectionItems;
    }

    public static List<String> getEnchantmentSuggestions() {
        return enchantmentSuggestions == null ? enchantmentSuggestions = buildSuggestions(Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)) : enchantmentSuggestions;
    }

    public static List<SortedEnchantmentListSelectionElementModel> getSortedEnchantmentSelectionItems(ItemStack target) {
        if (enchantmentSelectionItems == null) enchantmentSelectionItems = buildEnchantmentSelectionItems();
        return enchantmentSelectionItems
                .stream()
                .map(item -> new SortedEnchantmentListSelectionElementModel(item, item.getEnchantment().is(net.minecraft.tags.EnchantmentTags.CURSE), item.getEnchantment().value().canEnchant(target)))
                .sorted((o1, o2) -> {
                    if (o1.isCurse()) {
                        if (o2.isCurse()) {
                            return o1.getName().compareTo(o2.getName());
                        } else {
                            return 1;
                        }
                    } else {
                        if (o2.isCurse()) {
                            return -1;
                        } else {
                            if (o1.canApply()) {
                                if (o2.canApply()) {
                                    return o1.getName().compareTo(o2.getName());
                                } else {
                                    return -1;
                                }
                            } else {
                                if (o2.canApply()) {
                                    return 1;
                                } else {
                                    return o1.getName().compareTo(o2.getName());
                                }
                            }
                        }
                    }
                })
                .toList();
    }

    public static List<String> getAttributeSuggestions() {
        return attributeSuggestions == null ? attributeSuggestions = buildSuggestions(BuiltInRegistries.ATTRIBUTE) : attributeSuggestions;
    }

    public static List<ListSelectionElementModel> getAttributeSelectionItems() {
        return attributeSelectionItems == null ? attributeSelectionItems = buildAttributeSelectionItems() : attributeSelectionItems;
    }

    public static List<String> getPotionSuggestions() {
        return potionSuggestions == null ? potionSuggestions = buildSuggestions(BuiltInRegistries.POTION) : potionSuggestions;
    }

    public static List<ItemListSelectionElementModel> getPotionSelectionItems() {
        return potionSelectionItems == null ? potionSelectionItems = buildPotionSelectionItems() : potionSelectionItems;
    }

    public static List<String> getEffectSuggestions() {
        return effectSuggestions == null ? effectSuggestions = buildSuggestions(BuiltInRegistries.MOB_EFFECT) : effectSuggestions;
    }

    public static List<SpriteListSelectionElementModel> getEffectSelectionItems() {
        return effectSelectionItems == null ? effectSelectionItems = buildEffectSelectionItems() : effectSelectionItems;
    }

    private static List<String> buildSuggestions(Registry<?> registry) {
        List<String> suggestions = new ArrayList<>();
        registry.entrySet().stream()
                .map(e -> e.getKey().identifier().toString())
                .forEach(id -> {
                    suggestions.add(id);
                    if (id.startsWith("minecraft:")) {
                        suggestions.add(id.substring(10));
                    }
                })
        ;
        return suggestions;
    }

    private static List<ItemListSelectionElementModel> buildItemSelectionItems() {
        return BuiltInRegistries.ITEM.entrySet().stream()
                .map(e -> new ItemListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().identifier(), new ItemStack(e.getValue())))
                .sorted().toList();
    }

    private static List<ItemListSelectionElementModel> buildBlockSelectionItems() {
        return BuiltInRegistries.BLOCK.entrySet().stream()
                .map(e -> new ItemListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().identifier(), new ItemStack(e.getValue())))
                .sorted().toList();
    }

    private static List<EnchantmentListSelectionElementModel> buildEnchantmentSelectionItems() {
        return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).entrySet().stream()
                .map(e -> new EnchantmentListSelectionElementModel(e.getValue().description().getString(), e.getKey().identifier(), Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(e.getKey()), new ItemStack(getEnchantmentTypeItem(e.getValue()))))
                .sorted().toList();
    }

    private static Item getEnchantmentTypeItem(Enchantment e) {
        return e.definition().supportedItems().stream().findFirst().map(net.minecraft.core.Holder::value).orElse(Items.ENCHANTED_BOOK);
    }

    private static List<ListSelectionElementModel> buildAttributeSelectionItems() {
        return BuiltInRegistries.ATTRIBUTE.entrySet().stream()
                .map(e -> new ListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().identifier()))
                .sorted().toList();
    }

    private static List<ItemListSelectionElementModel> buildPotionSelectionItems() {
        return BuiltInRegistries.POTION.entrySet().stream()
                .map(e -> new ItemListSelectionElementModel(Items.POTION.getDescriptionId() + ".effect." + e.getValue().name(), e.getKey().identifier(), ColoredItemHelper.createColoredPotionItem(e.getKey().identifier(), Color.NONE)))
                .sorted().toList();
    }

    private static List<SpriteListSelectionElementModel> buildEffectSelectionItems() {
        return BuiltInRegistries.MOB_EFFECT.entrySet().stream()
                .map(e -> new SpriteListSelectionElementModel(e.getValue().getDescriptionId(), e.getKey().identifier(), () -> Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.GUI).getSprite(e.getKey().identifier().withPrefix("mob_effect/"))))
                .sorted().toList();
    }

}
