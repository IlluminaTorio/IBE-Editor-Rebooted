package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BlockSelectionEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ItemBlockListCategoryModel extends ItemEditorCategoryModel {
    private final String tagName;
    private ListTag newBlocks;

    public ItemBlockListCategoryModel(Component name, ItemEditorModel editor, String tagName) {
        super(name, editor);
        this.tagName = tagName.equals("CanDestroy") ? "minecraft:can_break" : "minecraft:can_place_on";
    }

    @Override
    protected void setupEntries() {
        predicates().compoundStream().forEach(tag -> {
            if (tag.get("blocks") instanceof StringTag) {
                getEntries().add(new BlockSelectionEntryModel(this, null, tag.getStringOr("blocks", ""), id -> {
                    var copy = tag.copy();
                    copy.putString("blocks", id);
                    newBlocks.add(copy);
                }));
            } else {
                getEntries().add(new com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel(
                        this, Component.literal("SNBT"), tag.toString(), value -> {
                    try { newBlocks.add(net.minecraft.nbt.TagParser.parseCompoundFully(value)); }
                    catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) { throw new IllegalArgumentException(error.getMessage(), error); }
                }));
            }
        });
    }

    private ListTag predicates() {
        var raw = getTag().get(tagName);
        if (raw instanceof ListTag list) return list;
        var list = new ListTag();
        if (raw instanceof net.minecraft.nbt.CompoundTag compound) list.add(compound);
        return list;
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
            getTag().put(tagName, newBlocks);
        } else if (getOrCreateTag().contains(tagName)) {
            getOrCreateTag().remove(tagName);
        }
    }

    private void addBlock(String id) {
        var predicate = new net.minecraft.nbt.CompoundTag();
        predicate.putString("blocks", id);
        newBlocks.add(predicate);
    }
}
