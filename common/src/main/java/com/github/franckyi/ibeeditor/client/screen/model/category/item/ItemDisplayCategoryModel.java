package com.github.franckyi.ibeeditor.client.screen.model.category.item;
import com.github.franckyi.ibeeditor.client.ClientData;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class ItemDisplayCategoryModel extends ItemEditorCategoryModel {
    private ListTag newLore;
    private TextEntryModel nameEntry;
    private boolean nameItalic;

    public ItemDisplayCategoryModel(ItemEditorModel editor) { super(ModTexts.DISPLAY, editor); }

    @Override protected void setupEntries() {
        nameEntry = new TextEntryModel(this, ModTexts.CUSTOM_NAME, readText(getTag().get("minecraft:custom_name")), this::setItemName);
        nameItalic = getTag().get("minecraft:custom_name") != null && isNameItalic(nameEntry.getValue());
        getEntries().add(nameEntry);
        getEntries().add(new BooleanEntryModel(this, ModTexts.ITALIC_NAME, nameItalic, this::setNameItalic));
        (getTag().get("minecraft:lore") instanceof ListTag loreTag ? loreTag : new ListTag()).stream().map(this::readText).map(this::createLoreEntry).forEach(getEntries()::add);
    }

    @Override public int getEntryListStart() { return 2; }

    public static boolean isNameItalic(Component name) {
        Style style = name.getStyle();
        return !style.withItalic(false).equals(style);
    }

    private void setNameItalic(boolean value) {
        nameItalic = value;
        setItemName(nameEntry.getValue());
    }

    private void setItemName(MutableComponent value) {
        if (value == null || value.getString().isEmpty()) getTag().remove("minecraft:custom_name");
        else getTag().put("minecraft:custom_name", writeText(applyNameStyle(value)));
    }

    private MutableComponent applyNameStyle(MutableComponent value) {
        Style style = value.getStyle();
        Style adjusted = nameItalic ? style.withItalic(null) : style.withItalic(false);
        return adjusted.equals(style) ? value : value.setStyle(adjusted);
    }

    @Override public MutableComponent getAddListEntryButtonTooltip() { return ModTexts.LORE_ADD; }
    @Override public EntryModel createNewListEntry() { return createLoreEntry(null); }
    private EntryModel createLoreEntry(MutableComponent value) {
        var entry = new TextEntryModel(this, null, value, text -> newLore.add(writeText(text)));
        entry.listIndexProperty().addListener(index -> entry.setLabel(ModTexts.lore(index + 1)));
        return entry;
    }
    @Override public void apply() {
        newLore = new ListTag();
        super.apply();
        if (newLore.isEmpty()) getTag().remove("minecraft:lore");
        else getTag().put("minecraft:lore", newLore);
    }
    private MutableComponent readText(net.minecraft.nbt.Tag tag) {
        return com.github.franckyi.ibeeditor.common.EditorData.readText(tag, getParent().getContext().getRegistries());
    }
    private net.minecraft.nbt.Tag writeText(net.minecraft.network.chat.Component text) {
        return com.github.franckyi.ibeeditor.common.EditorData.writeText(text, getParent().getContext().getRegistries());
    }
}
