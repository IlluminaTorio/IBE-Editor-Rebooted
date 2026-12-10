package com.github.franckyi.ibeeditor.client.screen.model;

import com.github.franckyi.databindings.api.ObservableBooleanValue;
import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.Model;
import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.context.EditorContext;
import com.github.franckyi.ibeeditor.common.EditorType;

public interface EditorModel extends Model {
    EditorContext<?> getContext();

    default boolean isValid() {
        return validProperty().getValue();
    }

    ObservableBooleanValue validProperty();

    default void changeEditor(EditorType type) {
        try {
            apply();
            if (getContext() instanceof com.github.franckyi.ibeeditor.client.context.ItemEditorContext item) item.getItemStack();
            ModScreenHandler.openEditor(type, getContext(), true);
        } catch (RuntimeException error) {
            com.github.franckyi.ibeeditor.client.ClientUtil.showMessage(net.minecraft.network.chat.Component
                    .translatable("ibeeditor.message.invalid_data", error.getMessage()).withStyle(net.minecraft.ChatFormatting.RED));
        }
    }

    void apply();

    default void update() {
        try {
            apply();
            getContext().update();
            Guapi.getScreenHandler().hideScene();
        } catch (IllegalArgumentException | IllegalStateException error) {
            com.github.franckyi.ibeeditor.client.ClientUtil.showMessage(net.minecraft.network.chat.Component
                    .translatable("ibeeditor.message.invalid_data", error.getMessage()).withStyle(net.minecraft.ChatFormatting.RED));
        }
    }
}
