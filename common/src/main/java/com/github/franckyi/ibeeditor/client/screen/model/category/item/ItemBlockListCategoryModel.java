package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BlockSelectionEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ItemBlockListCategoryModel extends ItemEditorCategoryModel {
    private final String tagName;
    private ListTag newBlocks;
    private boolean hadShowInTooltip;
    private boolean showInTooltip;

    public ItemBlockListCategoryModel(Component name, ItemEditorModel editor, String tagName) {
        super(name, editor);
        this.tagName = tagName.equals("CanDestroy") ? "minecraft:can_break" : "minecraft:can_place_on";
    }

    @Override
    protected void setupEntries() {
        CompoundTag component = predicateComponent();
        hadShowInTooltip = component.contains("show_in_tooltip");
        showInTooltip = hadShowInTooltip && component.getBoolean("show_in_tooltip");
        predicates().forEach(tag -> {
            if (tag instanceof CompoundTag compound && compound.get("blocks") instanceof StringTag) {
                getEntries().add(new BlockSelectionEntryModel(this, null, compound.getString("blocks"), id -> {
                    var copy = compound.copy();
                    copy.put("blocks", StringTag.valueOf(id));
                    newBlocks.add(copy);
                }));
            } else {
                getEntries().add(new com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel(
                        this, Component.literal("SNBT"), tag.toString(), value -> {
                            try { newBlocks.add(net.minecraft.nbt.TagParser.parseTag(value)); }
                            catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) { throw new IllegalArgumentException(error.getMessage(), error); }
                        }));
            }
        });
    }

    private CompoundTag predicateComponent() {
        return getTag().getCompound(tagName);
    }

    private ListTag predicates() {
        Tag raw = getTag().get(tagName);
        if (raw instanceof ListTag list) return list;
        if (raw instanceof CompoundTag compound) return compound.getList("predicates", Tag.TAG_COMPOUND);
        return new ListTag();
    }

    @Override
    public int getEntryListStart() {
        return 0;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createBlockEntry("");
    }

    private EntryModel createBlockEntry(String id) {
        return new BlockSelectionEntryModel(this, null, id, this::addBlock);
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.BLOCK;
    }

    @Override
    public void apply() {
        newBlocks = new ListTag();
        super.apply();
        if (!newBlocks.isEmpty()) {
            CompoundTag component = new CompoundTag();
            component.put("predicates", newBlocks);
            if (hadShowInTooltip) {
                component.putBoolean("show_in_tooltip", showInTooltip);
            }
            getTag().put(tagName, component);
        } else if (getOrCreateTag().contains(tagName)) {
            getOrCreateTag().remove(tagName);
        }
    }

    private void addBlock(String id) {
        var predicate = new CompoundTag();
        predicate.put("blocks", StringTag.valueOf(id));
        newBlocks.add(predicate);
    }
}
