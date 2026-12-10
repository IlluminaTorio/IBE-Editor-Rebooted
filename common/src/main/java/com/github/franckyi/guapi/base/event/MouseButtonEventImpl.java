package com.github.franckyi.guapi.base.event;

import com.github.franckyi.guapi.api.event.MouseButtonEvent;

public class MouseButtonEventImpl extends MouseEventImpl implements MouseButtonEvent {
    protected final int button;
    private final int modifiers;
    private final boolean doubleClick;

    public MouseButtonEventImpl(double mouseX, double mouseY, int button) {
        this(mouseX, mouseY, button, 0, false);
    }

    public MouseButtonEventImpl(double mouseX, double mouseY, int button, int modifiers, boolean doubleClick) {
        super(mouseX, mouseY);
        this.button = button;
        this.modifiers = modifiers;
        this.doubleClick = doubleClick;
    }

    @Override public int getModifiers() { return modifiers; }
    @Override public boolean isDoubleClick() { return doubleClick; }

    @Override
    public int getButton() {
        return button;
    }
}
