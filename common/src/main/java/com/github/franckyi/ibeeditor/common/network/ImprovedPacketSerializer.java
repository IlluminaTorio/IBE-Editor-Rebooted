package com.github.franckyi.ibeeditor.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;

public interface ImprovedPacketSerializer<T> extends PacketSerializer<T> {
    void read(T obj, RegistryFriendlyByteBuf buf);

    T createInstance();

    @Override
    default T read(RegistryFriendlyByteBuf buf) {
        T obj = createInstance();
        read(obj, buf);
        return obj;
    }
}
