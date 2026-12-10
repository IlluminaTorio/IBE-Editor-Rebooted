package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import net.minecraft.server.level.ServerPlayer;

public class PermissionLogic {
    public static boolean hasCommandPermission(net.minecraft.server.permissions.PermissionSet permissions) {
        int level = CommonConfiguration.INSTANCE.getPermissionLevel();
        return level <= 0 || permissions.hasPermission(new net.minecraft.server.permissions.Permission.HasCommandLevel(net.minecraft.server.permissions.PermissionLevel.byId(level)));
    }
    public static net.minecraft.server.permissions.PermissionCheck commandPermissionCheck() {
        int level = CommonConfiguration.INSTANCE.getPermissionLevel();
        if (level <= 0) {
            return net.minecraft.commands.CommandPermissionLevels.LEVEL_ALL;
        }
        return new net.minecraft.server.permissions.PermissionCheck.Require(new net.minecraft.server.permissions.Permission.HasCommandLevel(net.minecraft.server.permissions.PermissionLevel.byId(level)));
    }
    public static boolean hasPermission(ServerPlayer player) {
        return hasCommandPermission(player.permissions()) && (!CommonConfiguration.INSTANCE.isCreativeOnly() || player.isCreative());
    }
}
