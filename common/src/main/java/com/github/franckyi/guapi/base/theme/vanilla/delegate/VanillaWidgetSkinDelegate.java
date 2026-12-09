package com.github.franckyi.guapi.base.theme.vanilla.delegate;

import com.github.franckyi.guapi.api.EventTarget;
import com.github.franckyi.guapi.api.Renderable;
import com.github.franckyi.guapi.api.event.*;
import com.github.franckyi.guapi.api.node.Labeled;
import com.github.franckyi.guapi.api.node.Node;
import com.github.franckyi.ibeeditor.mixin.AbstractWidgetMixin;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;

public interface VanillaWidgetSkinDelegate extends Renderable, EventTarget, GuiEventListener {
    @Override
    default void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        ((AbstractWidget) this).extractRenderState(graphics, mouseX, mouseY, delta);
    }

    private static net.minecraft.client.input.MouseButtonEvent nativeMouse(MouseButtonEvent event) {
        return new net.minecraft.client.input.MouseButtonEvent(event.getMouseX(), event.getMouseY(), new net.minecraft.client.input.MouseButtonInfo(event.getButton(), event.getModifiers()));
    }

    @Override
    default void mouseClicked(MouseButtonEvent event) {
        mouseClicked(nativeMouse(event), event.isDoubleClick());
    }

    @Override
    default void mouseReleased(MouseButtonEvent event) {
        mouseReleased(nativeMouse(event));
    }

    @Override
    default void mouseDragged(MouseDragEvent event) {
        mouseDragged(nativeMouse(event), event.getDeltaX(), event.getDeltaY());
    }

    @Override
    default void mouseScrolled(MouseScrollEvent event) {
        mouseScrolled(event.getMouseX(), event.getMouseY(), event.getDeltaX(), event.getDeltaY());
    }

    @Override
    default void keyPressed(KeyEvent event) {
        keyPressed(new net.minecraft.client.input.KeyEvent(event.getKeyCode(), event.getScanCode(), event.getModifiers()));
    }

    @Override
    default void keyReleased(KeyEvent event) {
        keyReleased(new net.minecraft.client.input.KeyEvent(event.getKeyCode(), event.getScanCode(), event.getModifiers()));
    }

    @Override
    default void charTyped(TypeEvent event) {
        charTyped(new net.minecraft.client.input.CharacterEvent(event.getCodepoint()));
    }

    @Override
    default void mouseMoved(MouseEvent event) {
        mouseMoved(event.getMouseX(), event.getMouseY());
    }

    default void initNodeWidget(Node node) {
        AbstractWidget widget = (AbstractWidget) this;
        widget.active = !node.isDisabled();
        widget.visible = node.isVisible();
        node.xProperty().addListener(widget::setX);
        node.yProperty().addListener(widget::setY);
        node.widthProperty().addListener(widget::setWidth);
        node.heightProperty().addListener(widget::setHeight);
        node.disabledProperty().addListener(newVal -> widget.active = !newVal);
        node.visibleProperty().addListener(newVal -> widget.visible = newVal);
    }

    default void initLabeledWidget(Labeled node) {
        initNodeWidget(node);
        node.labelProperty().addListener(((AbstractWidget) this)::setMessage);
    }
}
