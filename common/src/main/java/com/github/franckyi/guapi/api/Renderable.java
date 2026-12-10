package com.github.franckyi.guapi.api;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public interface Renderable {
    default boolean preRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        return false;
    }

    void render(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta);

    default void postRender(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
    }
}
