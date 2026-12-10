package com.github.franckyi.ibeeditor.client;

import com.github.franckyi.ibeeditor.common.CommonUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class ClientUtil {
    public static void showMessage(Component component) {
        if (Minecraft.getInstance().player != null) CommonUtil.showMessage(Minecraft.getInstance().player, component);
    }

    public static int convertCreativeInventorySlot(int slot) {
        if (slot == 45) {
            slot = 40;
        } else if (slot >= 36) {
            slot %= 36;
        } else if (slot < 9) {
            slot = 36 + 8 - slot;
        }
        return slot;
    }

    public static int findSlot(ItemStack stack) {
        Inventory inv = Minecraft.getInstance().player.getInventory();
        int slot = inv.getFreeSlot();
        if (slot != -1 && slot < 9) {
            slot += 36;
        }
        return slot;
    }

    public static int inventoryToMenuSlot(int slot) {
        if (slot >= 0 && slot < 9) return slot + 36;
        if (slot >= 9 && slot < 36) return slot;
        if (slot >= 36 && slot < 40) return 44 - slot;
        if (slot == 40) return 45;
        throw new IllegalArgumentException("Unsupported player inventory slot: " + slot);
    }
}
