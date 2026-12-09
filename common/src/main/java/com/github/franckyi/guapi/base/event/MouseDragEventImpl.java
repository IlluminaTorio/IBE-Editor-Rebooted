package com.github.franckyi.guapi.base.event;

import com.github.franckyi.guapi.api.event.MouseDragEvent;

public class MouseDragEventImpl extends MouseButtonEventImpl implements MouseDragEvent {
    protected final double deltaX, deltaY;

    public MouseDragEventImpl(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        this(mouseX, mouseY, button, deltaX, deltaY, 0);
    }

    public MouseDragEventImpl(double mouseX, double mouseY, int button, double deltaX, double deltaY, int modifiers) {
        super(mouseX, mouseY, button, modifiers, false);
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    @Override
    public double getDeltaX() {
        return deltaX;
    }

    @Override
    public double getDeltaY() {
        return deltaY;
    }
}
