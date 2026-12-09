package com.github.franckyi.guapi.base.event;

import com.github.franckyi.guapi.api.event.TypeEvent;

public class TypeEventImpl extends KeyboardEventImpl implements TypeEvent {
    protected final int character;

    public TypeEventImpl(int character, int modifiers) {
        super(modifiers);
        this.character = character;
    }

    @Override
    public char getCharacter() {
        return (char) character;
    }
    @Override public int getCodepoint() { return character; }
}
