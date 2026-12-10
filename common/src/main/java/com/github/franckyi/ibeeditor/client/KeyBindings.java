package com.github.franckyi.ibeeditor.client;

import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;

public final class KeyBindings {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(net.minecraft.resources.Identifier.parse("ibeeditor:editor"));
    private static final KeyMapping editorKey = new KeyMapping("ibeeditor.key.editor", InputConstants.KEY_I, CATEGORY);
    private static final KeyMapping nbtEditorKey = new KeyMapping("ibeeditor.key.nbt_editor", InputConstants.KEY_N, CATEGORY);
    private static final KeyMapping snbtEditorKey = new KeyMapping("ibeeditor.key.snbt_editor", InputConstants.KEY_R, CATEGORY);
    private static final KeyMapping vaultKey = new KeyMapping("ibeeditor.key.vault", InputConstants.KEY_J, CATEGORY);

    public static KeyMapping getEditorKey() {
        return editorKey;
    }

    public static KeyMapping getNBTEditorKey() {
        return nbtEditorKey;
    }

    public static KeyMapping getSNBTEditorKey() {
        return snbtEditorKey;
    }

    public static KeyMapping getVaultKey() {
        return vaultKey;
    }
}
