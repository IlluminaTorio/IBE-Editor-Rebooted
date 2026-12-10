package com.github.franckyi.guapi.api.event;

public interface MouseButtonEvent extends MouseEvent {
    int LEFT_BUTTON = 1;
    int RIGHT_BUTTON = 3;
    int MIDDLE_BUTTON = 2;

    int getButton();
    default int getModifiers() { return 0; }
    default boolean isDoubleClick() { return false; }
}
