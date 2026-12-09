package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.common.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;

public final class PlatformUtil {
    private static Impl impl;

    private PlatformUtil() {
    }

    public static void init(Impl impl) {
        PlatformUtil.impl = impl;
    }

    public static Path getConfigDir() {
        return impl.getConfigDir();
    }

    public static <P> void sendToServer(NetworkHandler.Server<P> handler, P packet) {
        impl.sendToServer(handler, packet);
    }

    public static <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        impl.sendToClient(player, handler, packet);
    }

    public static <P> void sendToClientUnconditionally(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        impl.sendToClientUnconditionally(player, handler, packet);
    }

    public static <P> void registerServerHandler(NetworkHandler.Server<P> handler) {
        impl.registerServerHandler(handler);
    }

    public static <P> void registerClientHandler(NetworkHandler.Client<P> handler) {
        impl.registerClientHandler(handler);
    }

    public interface Impl {
        Path getConfigDir();

        <P> void sendToServer(NetworkHandler.Server<P> handler, P packet);

        <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet);

        <P> void sendToClientUnconditionally(ServerPlayer player, NetworkHandler.Client<P> handler, P packet);

        <P> void registerServerHandler(NetworkHandler.Server<P> handler);

        <P> void registerClientHandler(NetworkHandler.Client<P> handler);
    }
}
