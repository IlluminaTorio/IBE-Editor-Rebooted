package com.github.franckyi.ibeeditor.fabric;

import com.github.franckyi.ibeeditor.common.CommonInit;
import com.github.franckyi.ibeeditor.common.ServerCommandHandler;
import com.github.franckyi.ibeeditor.common.ServerEventHandler;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.server.level.ServerPlayer;

public class FabricIBEEditorMod implements ModInitializer {
    @Override
    public void onInitialize() {
        com.github.franckyi.ibeeditor.PlatformUtil.init(new FabricPlatformUtilImpl());
        CommonInit.init();
        CommonInit.setup();
        NetworkManager.setup();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                ServerCommandHandler.registerCommand(dispatcher));
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
                ServerEventHandler.onPlayerJoin(handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, sender) ->
                ServerEventHandler.onPlayerLeave(handler.getPlayer()));
    }
}
