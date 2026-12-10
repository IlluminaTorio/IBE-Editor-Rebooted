package com.github.franckyi.ibeeditor.fabric;

import com.github.franckyi.ibeeditor.client.ClientCache;
import com.github.franckyi.ibeeditor.client.ClientContext;
import com.github.franckyi.ibeeditor.client.ClientEventHandler;
import com.github.franckyi.ibeeditor.client.ClientInit;
import com.github.franckyi.ibeeditor.client.KeyBindings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class FabricIBEEditorModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricPlatformUtilImpl.registerClientReceivers();
        ClientInit.init();
        ClientInit.setup();
        KeyMappingHelper.registerKeyMapping(KeyBindings.getEditorKey());
        KeyMappingHelper.registerKeyMapping(KeyBindings.getNBTEditorKey());
        KeyMappingHelper.registerKeyMapping(KeyBindings.getSNBTEditorKey());
        KeyMappingHelper.registerKeyMapping(KeyBindings.getVaultKey());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.gui.screen() == null) {
                ClientEventHandler.onKeyInput();
            }
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ClientContext.setModInstalledOnServer(false);
            ClientCache.clear();
        });
    }
}
