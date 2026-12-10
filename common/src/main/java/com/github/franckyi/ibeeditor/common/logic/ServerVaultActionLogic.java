package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.network.GiveVaultItemPacket;
import net.minecraft.server.level.ServerPlayer;

public class ServerVaultActionLogic {
    public static void onGiveVaultItem(ServerPlayer player, GiveVaultItemPacket response) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, com.github.franckyi.ibeeditor.common.ModTexts.ITEM);
            return;
        }
        int slot = response.slot() >= 36 && response.slot() < 45 ? response.slot() - 36 : response.slot();
        if (slot < 0 || slot >= 36) return;
        player.getInventory().setItem(slot, response.itemStack());
        ServerEditorUpdateLogic.syncInventory(player);
        CommonUtil.showVaultItemGiveSuccess(player);
    }
}
