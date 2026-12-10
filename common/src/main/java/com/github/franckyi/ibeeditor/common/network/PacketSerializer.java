package com.github.franckyi.ibeeditor.common.network;

import net.minecraft.network.RegistryFriendlyByteBuf;

public interface PacketSerializer<T> {
    void write(T obj, RegistryFriendlyByteBuf buf);

    T read(RegistryFriendlyByteBuf buf);

    static <T> PacketSerializer<T> empty(T instance) {
        return new PacketSerializer<>() {
            @Override
            public void write(T obj, RegistryFriendlyByteBuf buf) {
            }

            @Override
            public T read(RegistryFriendlyByteBuf buf) {
                return instance;
            }
        };
    }
}
