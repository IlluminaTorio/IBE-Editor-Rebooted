package com.github.franckyi.ibeeditor.fabric;

import com.github.franckyi.ibeeditor.PlatformUtil;
import com.github.franckyi.ibeeditor.common.ServerContext;
import com.github.franckyi.ibeeditor.common.network.NetworkHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FabricPlatformUtilImpl implements PlatformUtil.Impl {
    private static final List<NetworkHandler.Client<?>> PENDING_CLIENT_RECEIVERS = new ArrayList<>();

    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public record Payload<P>(NetworkHandler<P> handler, P value) implements CustomPacketPayload {
        @Override
        public Type<Payload<P>> type() {
            return payloadType(handler);
        }
    }

    private static <P> CustomPacketPayload.Type<Payload<P>> payloadType(NetworkHandler<P> handler) {
        return new CustomPacketPayload.Type<>(handler.getLocation());
    }

    private static <P> StreamCodec<RegistryFriendlyByteBuf, Payload<P>> codec(NetworkHandler<P> handler) {
        return StreamCodec.of((buf, payload) -> handler.getSerializer().write(payload.value(), buf),
                buf -> new Payload<>(handler, handler.getSerializer().read(buf)));
    }

    @Override
    public <P> void sendToServer(NetworkHandler.Server<P> handler, P packet) {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new Payload<>(handler, packet));
    }

    @Override
    public <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        if (ServerContext.isClientModded(player)) {
            ServerPlayNetworking.send(player, new Payload<>(handler, packet));
        }
    }

    @Override
    public <P> void sendToClientUnconditionally(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        ServerPlayNetworking.send(player, new Payload<>(handler, packet));
    }

    @Override
    public <P> void registerServerHandler(NetworkHandler.Server<P> handler) {
        PayloadTypeRegistry.serverboundPlay().register(payloadType(handler), codec(handler));
        ServerPlayNetworking.registerGlobalReceiver(payloadType(handler), (payload, context) ->
                context.server().execute(() -> handler.getPacketHandler().handle(context.player(), payload.value())));
    }

    @Override
    public <P> void registerClientHandler(NetworkHandler.Client<P> handler) {
        PayloadTypeRegistry.clientboundPlay().register(payloadType(handler), codec(handler));
        PENDING_CLIENT_RECEIVERS.add(handler);
    }

    public static void registerClientReceivers() {
        for (NetworkHandler.Client<?> handler : PENDING_CLIENT_RECEIVERS) {
            registerClientReceiver(handler);
        }
        PENDING_CLIENT_RECEIVERS.clear();
    }

    private static <P> void registerClientReceiver(NetworkHandler.Client<P> handler) {
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(payloadType(handler),
                (payload, context) -> context.client().execute(() -> handler.getPacketHandler().handle(payload.value())));
    }
}
