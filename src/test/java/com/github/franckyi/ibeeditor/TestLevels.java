package com.github.franckyi.ibeeditor;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

public final class TestLevels {
    private static boolean loaded;

    public static synchronized ServerLevel overworld(MinecraftServer server) {
        if (!loaded) {
            try {
                server.submit(() -> {
                    try {
                        Method loadLevel = MinecraftServer.class.getDeclaredMethod("loadLevel");
                        loadLevel.setAccessible(true);
                        loadLevel.invoke(server);
                    } catch (ReflectiveOperationException e) {
                        throw new RuntimeException(e);
                    }
                }).get(60, TimeUnit.SECONDS);
                loaded = true;
            } catch (Exception e) {
                throw new IllegalStateException("Failed to load test level", e);
            }
        }
        ServerLevel level = server.overworld();
        if (level == null) throw new IllegalStateException("overworld not loaded");
        return level;
    }

    private TestLevels() {}
}
