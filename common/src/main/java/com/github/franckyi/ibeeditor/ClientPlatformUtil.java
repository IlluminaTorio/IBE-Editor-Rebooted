package com.github.franckyi.ibeeditor;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;

public final class ClientPlatformUtil {
    public static boolean isKey(KeyMapping keyMapping, int keyCode) {
        return keyMapping.matches(new KeyEvent(keyCode, 0, 0, false));
    }
}
