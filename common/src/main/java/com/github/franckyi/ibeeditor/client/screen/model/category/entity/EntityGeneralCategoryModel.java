package com.github.franckyi.ibeeditor.client.screen.model.category.entity;

import com.github.franckyi.ibeeditor.client.screen.model.EntityEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.FloatEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

public class EntityGeneralCategoryModel extends EntityCategoryModel {
    public EntityGeneralCategoryModel(EntityEditorModel model) {
        super(ModTexts.GENERAL, model);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new FloatEntryModel(this, ModTexts.HEALTH, getData().getFloatOr("Health", 0F), f -> getData().putFloat("Health", f)),
                new TextEntryModel(this, ModTexts.CUSTOM_NAME, getCustomName(), this::setCustomName),
                new BooleanEntryModel(this, ModTexts.ALWAYS_SHOW_NAME, getData().getBooleanOr("CustomNameVisible", false), b -> putBooleanOrRemove("CustomNameVisible", b)),
                new BooleanEntryModel(this, ModTexts.INVULNERABLE, getData().getBooleanOr("Invulnerable", false), b -> getData().putBoolean("Invulnerable", b)),
                new BooleanEntryModel(this, ModTexts.SILENT, getData().getBooleanOr("Silent", false), b -> putBooleanOrRemove("Silent", b)),
                new BooleanEntryModel(this, ModTexts.NO_GRAVITY, getData().getBooleanOr("NoGravity", false), b -> putBooleanOrRemove("NoGravity", b)),
                new BooleanEntryModel(this, ModTexts.GLOWING, getData().getBooleanOr("Glowing", false), b -> putBooleanOrRemove("Glowing", b)),
                new IntegerEntryModel(this, ModTexts.FIRE, getData().getShortOr("Fire", (short) 0), s -> getData().putShort("Fire", s.shortValue()))
        );
    }

    private MutableComponent getCustomName() {
        return EditorData.readText(getData().get("CustomName"), getContext().getRegistries());
    }

    private void setCustomName(MutableComponent value) {
        if (!value.getString().isEmpty()) {
            getData().put("CustomName", EditorData.writeText(value, getContext().getRegistries()));
        } else {
            getData().remove("CustomName");
        }
    }

    private void putBooleanOrRemove(String tagName, boolean value) {
        if (value) {
            getData().putBoolean(tagName, true);
        } else {
            getData().remove(tagName);
        }
    }
}
