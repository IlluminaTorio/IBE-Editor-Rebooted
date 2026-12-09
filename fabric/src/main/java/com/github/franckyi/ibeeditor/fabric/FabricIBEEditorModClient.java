package com.github.franckyi.ibeeditor.fabric;

import com.github.franckyi.ibeeditor.client.ClientCache;
import com.github.franckyi.ibeeditor.client.ClientContext;
import com.github.franckyi.ibeeditor.client.ClientEventHandler;
import com.github.franckyi.ibeeditor.client.ClientInit;
import com.github.franckyi.ibeeditor.client.KeyBindings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class FabricIBEEditorModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricPlatformUtilImpl.registerClientReceivers();
        ClientInit.init();
        ClientInit.setup();
        KeyBindingHelper.registerKeyBinding(KeyBindings.getEditorKey());
        KeyBindingHelper.registerKeyBinding(KeyBindings.getNBTEditorKey());
        KeyBindingHelper.registerKeyBinding(KeyBindings.getSNBTEditorKey());
        KeyBindingHelper.registerKeyBinding(KeyBindings.getVaultKey());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.screen == null) {
                ClientEventHandler.onKeyInput();
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ClientContext.setModInstalledOnServer(false);
            ClientCache.clear();
        });
    }
}
