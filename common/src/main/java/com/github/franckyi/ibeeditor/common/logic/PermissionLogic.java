package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import net.minecraft.server.level.ServerPlayer;

public class PermissionLogic {
    public static boolean hasCommandPermission(boolean hasPermission) {
        return CommonConfiguration.INSTANCE.getPermissionLevel() <= 0 || hasPermission;
    }

    public static boolean hasPermission(ServerPlayer player) {
        return player.hasPermissions(CommonConfiguration.INSTANCE.getPermissionLevel()) && (!CommonConfiguration.INSTANCE.isCreativeOnly() || player.isCreative());
    }
}
