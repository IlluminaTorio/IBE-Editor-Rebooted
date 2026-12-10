package com.github.franckyi.ibeeditor.common;

import com.github.franckyi.ibeeditor.common.network.ModNotificationPacket;
import net.minecraft.server.level.ServerPlayer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class ServerContext {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<UUID> moddedClients = new HashSet<>();

    public static void removeModdedClient(ServerPlayer player) {
        LOGGER.debug("Removing {} from modded clients", player.getGameProfile().name());
        moddedClients.remove(player.getGameProfile().id());
    }

    public static void addModdedClient(ServerPlayer player, ModNotificationPacket.Client packet) {
        LOGGER.debug("Adding {} to modded clients", player.getGameProfile().name());
        moddedClients.add(player.getGameProfile().id());
    }

    public static boolean isClientModded(ServerPlayer player) {
        return moddedClients.contains(player.getGameProfile().id());
    }
}
