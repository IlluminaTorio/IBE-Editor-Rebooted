package com.github.franckyi.ibeeditor.neoforge;

import com.github.franckyi.ibeeditor.PlatformUtil;
import com.github.franckyi.ibeeditor.common.CommonInit;
import com.github.franckyi.ibeeditor.common.ServerCommandHandler;
import com.github.franckyi.ibeeditor.common.ServerEventHandler;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@Mod("ibeeditor")
public final class ForgeIBEEditorMod {
    public ForgeIBEEditorMod(IEventBus modBus) {
        PlatformUtil.init(new PlatformUtilImpl());
        CommonInit.init();
        modBus.addListener((FMLCommonSetupEvent event) -> CommonInit.setup());
        modBus.addListener(PlatformUtilImpl::registerPayloads);
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> ServerCommandHandler.registerCommand(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> ServerEventHandler.onPlayerJoin((ServerPlayer) event.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> ServerEventHandler.onPlayerLeave((ServerPlayer) event.getEntity()));
    }
}
