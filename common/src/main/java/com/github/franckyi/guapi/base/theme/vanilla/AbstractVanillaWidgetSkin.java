package com.github.franckyi.guapi.base.theme.vanilla;

import com.github.franckyi.guapi.api.event.*;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.guapi.base.theme.SuppliedSkin;
import com.github.franckyi.guapi.base.theme.vanilla.delegate.VanillaWidgetSkinDelegate;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class AbstractVanillaWidgetSkin<N extends Node, W extends VanillaWidgetSkinDelegate> extends SuppliedSkin<N> {
    private final W widget;

    protected AbstractVanillaWidgetSkin(N node, W widget) {
        super(node);
        this.widget = widget;
    }

    @Override
    public boolean preRender(N node, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        boolean res = super.preRender(node, guiGraphics, mouseX, mouseY, delta);
        res |= widget.preRender(guiGraphics, mouseX, mouseY, delta);
        return res;
    }

    @Override
    public void render(N node, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.render(node, guiGraphics, mouseX, mouseY, delta);
        widget.render(guiGraphics, mouseX, mouseY, delta);
    }

    @Override
    public void postRender(N node, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        super.postRender(node, guiGraphics, mouseX, mouseY, delta);
        widget.postRender(guiGraphics, mouseX, mouseY, delta);
    }

    @Override
    public void mouseClicked(MouseButtonEvent event) {
        widget.mouseClicked(event);
    }

    @Override
    public void mouseReleased(MouseButtonEvent event) {
        widget.mouseReleased(event);
    }

    @Override
    public void mouseDragged(MouseDragEvent event) {
        widget.mouseDragged(event);
    }

    @Override
    public void mouseScrolled(MouseScrollEvent event) {
        widget.mouseScrolled(event);
    }

    @Override
    public void keyPressed(KeyEvent event) {
        widget.keyPressed(event);
    }

    @Override
    public void keyReleased(KeyEvent event) {
        widget.keyReleased(event);
    }

    @Override
    public void charTyped(TypeEvent event) {
        widget.charTyped(event);
    }

    @Override
    public void mouseMoved(MouseEvent event) {
        widget.mouseMoved(event);
    }
}
