package com.github.franckyi.ibeeditor.neoforge;

import com.github.franckyi.ibeeditor.client.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "ibeeditor", dist = Dist.CLIENT)
public final class NeoForgeClient {
    public NeoForgeClient(IEventBus modBus, ModContainer container) {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            ClientInit.init();
            ClientInit.setup();
        }));
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(KeyBindings.getEditorKey());
            event.register(KeyBindings.getNBTEditorKey());
            event.register(KeyBindings.getSNBTEditorKey());
            event.register(KeyBindings.getVaultKey());
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().screen == null) ClientEventHandler.onKeyInput();
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.KeyPressed.Pre event) -> {
            if (event.getScreen() instanceof AbstractContainerScreen<?> screen) {
                event.setCanceled(ClientEventHandler.onScreenEvent(screen, event.getKeyCode()));
            }
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> {
            ClientContext.setModInstalledOnServer(false);
            ClientCache.clear();
        });
        container.registerExtensionPoint(IConfigScreenFactory.class, (net.neoforged.fml.ModContainer mod, net.minecraft.client.gui.screens.Screen parent) -> {
            ModScreenHandler.openSettingsScreen();
            return Minecraft.getInstance().screen;
        });
    }
}
