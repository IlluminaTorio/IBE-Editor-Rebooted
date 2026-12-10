package com.github.franckyi.ibeeditor.client.screen.model.category.item;

import com.github.franckyi.guapi.api.Color;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionEffectEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.PotionSelectionEntryModel;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffects;

public class ItemPotionEffectsCategoryModel extends ItemEditorCategoryModel {
    private ListTag potionEffectList;

    public ItemPotionEffectsCategoryModel(ItemEditorModel editor) {
        super(ModTexts.POTION_EFFECTS, editor);
    }

    private CompoundTag potionTag() { return getOrCreateSubTag("minecraft:potion_contents"); }

    @Override
    protected void setupEntries() {
        getEntries().add(new PotionSelectionEntryModel(this, ModTexts.DEFAULT_POTION,
                potionTag().getStringOr("potion", ""), getCustomPotionColor(),
                p -> { if (p.isBlank()) potionTag().remove("potion"); else potionTag().putString("potion", p); }, this::setCustomPotionColor));
        potionTag().getListOrEmpty("custom_effects").stream()
                .map(CompoundTag.class::cast)
                .map(this::createPotionEffectEntry)
                .forEach(getEntries()::add);
    }

    @Override
    public int getEntryListStart() {
        return 1;
    }

    @Override
    public EntryModel createNewListEntry() {
        return createPotionEffectEntry(null);
    }

    @Override
    public int getEntryHeight() {
        return 50;
    }

    @Override
    protected MutableComponent getAddListEntryButtonTooltip() {
        return ModTexts.EFFECT;
    }

    private int getCustomPotionColor() {
        return potionTag().contains("custom_color") ? potionTag().getIntOr("custom_color", 0) : Color.NONE;
    }

    private void setCustomPotionColor(int color) {
        if (color != Color.NONE) {
            potionTag().putInt("custom_color", color);
        } else {
            potionTag().remove("custom_color");
        }
    }

    private EntryModel createPotionEffectEntry(CompoundTag tag) {
        if (tag != null) {
            String id = tag.getStringOr("id", "");
            int amplifier = tag.getIntOr("amplifier", 0);
            int duration = tag.getIntOr("duration", 0);
            boolean ambient = tag.getBooleanOr("ambient", false);
            boolean showParticles = !tag.contains("show_particles") || tag.getBooleanOr("show_particles", false);
            boolean showIcon = tag.getBooleanOr("show_icon", showParticles);
            return new PotionEffectEntryModel(this, id, amplifier, duration, ambient, showParticles, showIcon, this::addPotionEffect);
        }
        return new PotionEffectEntryModel(this, "minecraft:speed", 0, 1, false, true, true, this::addPotionEffect);
    }

    @Override
    public void apply() {
        potionEffectList = new ListTag();
        super.apply();
        if (!potionEffectList.isEmpty()) {
            potionTag().put("custom_effects", potionEffectList);
        } else if (potionTag().contains("custom_effects")) {
            potionTag().remove("custom_effects");
        }
    }

    private void addPotionEffect(String id, int amplifier, int duration, boolean ambient, boolean showParticles, boolean showIcon) {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        tag.putInt("amplifier", amplifier);
        tag.putInt("duration", duration);
        tag.putBoolean("ambient", ambient);
        tag.putBoolean("show_particles", showParticles);
        tag.putBoolean("show_icon", showIcon);
        potionEffectList.add(tag);
    }
}
