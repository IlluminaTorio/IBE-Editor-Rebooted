package com.github.franckyi.ibeeditor.client.screen.model.category.block;

import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.network.chat.MutableComponent;

public class BlockContainerCategoryModel extends BlockEditorCategoryModel {
    public BlockContainerCategoryModel(BlockEditorModel editor) {
        super(ModTexts.CONTAINER, editor);
    }

    @Override
    protected void setupEntries() {
        getEntries().addAll(
                new TextEntryModel(this, ModTexts.CUSTOM_NAME, getCustomName(), this::setCustomName),
                new StringEntryModel(this, ModTexts.LOCK_CODE, getLockCode(), this::setLockCode)
        );
    }

    private MutableComponent getCustomName() {
        return EditorData.readJsonText(getData().get("CustomName"), getContext().getRegistries());
    }

    private void setCustomName(MutableComponent value) {
        if (!value.getString().isEmpty()) {
            getData().put("CustomName", EditorData.writeJsonText(value, getContext().getRegistries()));
        } else {
            getData().remove("CustomName");
        }
    }

    private void setLockCode(String value) {
        if (value == null || value.isBlank()) {
            getData().remove("Lock");
        } else {
            getData().putString("Lock", value);
        }
    }

    private String getLockCode() {
        return getData().getString("Lock");
    }
}
