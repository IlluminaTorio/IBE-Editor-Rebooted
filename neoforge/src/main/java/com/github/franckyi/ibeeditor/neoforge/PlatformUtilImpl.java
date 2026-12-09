package com.github.franckyi.ibeeditor.neoforge;

import com.github.franckyi.ibeeditor.PlatformUtil;
import com.github.franckyi.ibeeditor.common.ServerContext;
import com.github.franckyi.ibeeditor.common.network.NetworkHandler;
import com.github.franckyi.ibeeditor.common.network.NetworkManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.nio.file.Path;

public final class PlatformUtilImpl implements PlatformUtil.Impl {
    private static PayloadRegistrar registrar;

    @Override public Path getConfigDir() { return FMLPaths.CONFIGDIR.get(); }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        registrar = event.registrar("4").optional();
        NetworkManager.setup();
        registrar = null;
    }

    public record Payload<P>(NetworkHandler<P> handler, P value) implements CustomPacketPayload {
        @Override public Type<Payload<P>> type() { return payloadType(handler); }
    }

    private static <P> CustomPacketPayload.Type<Payload<P>> payloadType(NetworkHandler<P> handler) {
        return new CustomPacketPayload.Type<>(handler.getLocation());
    }

    private static <P> StreamCodec<RegistryFriendlyByteBuf, Payload<P>> codec(NetworkHandler<P> handler) {
        return StreamCodec.of((buf, payload) -> handler.getSerializer().write(payload.value(), buf),
                buf -> new Payload<>(handler, handler.getSerializer().read(buf)));
    }

    @Override public <P> void sendToServer(NetworkHandler.Server<P> handler, P packet) {
        PacketDistributor.sendToServer(new Payload<>(handler, packet));
    }

    @Override public <P> void sendToClient(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        if (ServerContext.isClientModded(player)) {
            PacketDistributor.sendToPlayer(player, new Payload<>(handler, packet));
        }
    }

    @Override public <P> void sendToClientUnconditionally(ServerPlayer player, NetworkHandler.Client<P> handler, P packet) {
        PacketDistributor.sendToPlayer(player, new Payload<>(handler, packet));
    }

    @Override public <P> void registerServerHandler(NetworkHandler.Server<P> handler) {
        registrar.playToServer(payloadType(handler), codec(handler),
                (payload, context) -> context.enqueueWork(() -> handler.getPacketHandler().handle((ServerPlayer) context.player(), payload.value())));
    }

    @Override public <P> void registerClientHandler(NetworkHandler.Client<P> handler) {
        registrar.playToClient(payloadType(handler), codec(handler),
                (payload, context) -> context.enqueueWork(() -> handler.getPacketHandler().handle(payload.value())));
    }
}
