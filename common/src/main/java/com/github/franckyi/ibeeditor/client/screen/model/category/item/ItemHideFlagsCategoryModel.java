package com.github.franckyi.ibeeditor.client.screen.model.category.item;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.HideFlagEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.MutableComponent;
import java.util.*;

public class ItemHideFlagsCategoryModel extends ItemEditorCategoryModel {
    private final Set<String> hidden = new LinkedHashSet<>();
    public ItemHideFlagsCategoryModel(ItemEditorModel editor) { super(ModTexts.HIDE_FLAGS, editor); }
    @Override protected void setupEntries() {
        getTag().getCompoundOrEmpty("minecraft:tooltip_display").getListOrEmpty("hidden_components")
                .forEach(tag -> tag.asString().ifPresent(hidden::add));
        Arrays.stream(HideFlag.values()).map(flag -> new HideFlagEntryModel(this, flag, hidden.contains(flag.component), value -> {
            if (value) hidden.add(flag.component); else hidden.remove(flag.component);
        })).forEach(getEntries()::add);
    }
    @Override public void apply() {
        super.apply();
        if (!hidden.isEmpty() || getTag().contains("minecraft:tooltip_display")) {
            var list = new ListTag(); hidden.forEach(id -> list.add(StringTag.valueOf(id)));
            getOrCreateSubTag("minecraft:tooltip_display").put("hidden_components", list);
        }
    }
    public enum HideFlag {
        ENCHANTMENTS("enchantments"), ATTRIBUTE_MODIFIERS("attribute_modifiers"), UNBREAKABLE("unbreakable"),
        CAN_DESTROY("can_break"), CAN_PLACE_ON("can_place_on"), OTHER("potion_contents"), DYED("dyed_color"), ARMOR_TRIMS("trim");
        final String component;
        HideFlag(String component) { this.component = "minecraft:" + component; }
        public MutableComponent getName() { return ModTexts.gui(name().toLowerCase(Locale.ROOT)); }
        public int getValue() { return 1 << ordinal(); }
    }
}
