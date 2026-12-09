package com.github.franckyi.ibeeditor;

import net.minecraft.client.KeyMapping;

public final class ClientPlatformUtil {
    public static boolean isKey(KeyMapping keyMapping, int keyCode) {
        return keyMapping.matches(keyCode, 0);
    }
}
