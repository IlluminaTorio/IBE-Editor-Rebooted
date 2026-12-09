package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.AttributeModifierEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;

import java.util.List;
import java.util.UUID;

public class ItemAttributeModifiersCategoryModel extends ItemEditorCategoryModel {
    private static final List<String> OPERATIONS = List.of("add_value", "add_multiplied_base", "add_multiplied_total");

    private ListTag newAttributeModifiers;
    private boolean hadShowInTooltip;
    private boolean showInTooltip;

    public ItemAttributeModifiersCategoryModel(ItemEditorModel editor) {
        super(ModTexts.ATTRIBUTE_MODIFIERS, editor);
    }

    private ListTag modifiers(Tag raw) {
        if (raw instanceof ListTag list) return list;
        if (raw instanceof CompoundTag compound) return compound.getList("modifiers", Tag.TAG_COMPOUND);
        return new ListTag();
    }

    @Override
    protected void setupEntries() {
        Tag raw = getTag().get("minecraft:attribute_modifiers");
        if (raw instanceof CompoundTag compound) {
            hadShowInTooltip = compound.contains("show_in_tooltip");
            showInTooltip = hadShowInTooltip && compound.getBoolean("show_in_tooltip");
        }
        modifiers(raw).stream()
                .map(CompoundTag.class::cast)
                .map(this::createModifierEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public int getEntryHeight() {
        return 50;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createModifierEntry(null);
    }

    private EntryModel createModifierEntry(CompoundTag tag) {
        if (tag != null) {
            String attributeName = tag.getString("type");
            String slot = tag.contains("slot") ? tag.getString("slot") : "any";
            int operation = Math.max(0, OPERATIONS.indexOf(tag.getString("operation")));
            double amount = tag.getDouble("amount");
            String uuid = tag.contains("id") ? tag.getString("id") : "ibeeditor:" + UUID.randomUUID();
            return new AttributeModifierEntryModel(this, attributeName, slot, operation, amount, uuid,
                    (name, newSlot, op, value, id) -> {
                        addAttributeModifier(name, newSlot, op, value, id);
                        if (tag.contains("display")) {
                            newAttributeModifiers.getCompound(newAttributeModifiers.size() - 1).put("display", tag.get("display").copy());
                        }
                    });
        }
        return new AttributeModifierEntryModel(this, this::addAttributeModifier);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.MODIFIER;
    }

    @Override
    public void apply() {
        newAttributeModifiers = new ListTag();
        super.apply();
        if (!newAttributeModifiers.isEmpty()) {
            CompoundTag component = new CompoundTag();
            component.put("modifiers", newAttributeModifiers);
            if (hadShowInTooltip) {
                component.putBoolean("show_in_tooltip", showInTooltip);
            }
            getOrCreateTag().put("minecraft:attribute_modifiers", component);
        } else if (getOrCreateTag().contains("minecraft:attribute_modifiers")) {
            getOrCreateTag().remove("minecraft:attribute_modifiers");
        }
    }

    private void addAttributeModifier(String attributeName, String slot, int operation, double amount, String uuid) {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", attributeName);
        if (!"any".equals(slot)) {
            tag.putString("slot", slot);
        }
        tag.putString("operation", OPERATIONS.get(operation));
        tag.putDouble("amount", amount);
        tag.putString("id", uuid);
        newAttributeModifiers.add(tag);
    }
}
