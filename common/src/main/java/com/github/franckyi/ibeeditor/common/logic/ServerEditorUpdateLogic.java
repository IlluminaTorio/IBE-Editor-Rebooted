package com.github.franckyi.ibeeditor.common.logic;

import com.github.franckyi.ibeeditor.common.CommonUtil;
import com.github.franckyi.ibeeditor.common.ModTexts;
import com.github.franckyi.ibeeditor.common.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;

public final class ServerEditorUpdateLogic {
    public static void onMainHandItemEditorUpdate(ServerPlayer player, MainHandItemEditorPacket.Update response) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, ModTexts.ITEM);
            return;
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, response.getItemStack());
        syncInventory(player);
        CommonUtil.showUpdateSuccess(player, ModTexts.ITEM);
    }

    public static void onPlayerInventoryItemEditorUpdate(ServerPlayer player, PlayerInventoryItemEditorPacket.Update response) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, ModTexts.ITEM);
            return;
        }
        if (!validSlot(player.getInventory(), response.getSlot())) return;
        player.getInventory().setItem(response.getSlot(), response.getItemStack());
        syncInventory(player);
        CommonUtil.showUpdateSuccess(player, ModTexts.ITEM);
    }

    public static void onBlockInventoryItemEditorUpdate(ServerPlayer player, BlockInventoryItemEditorPacket.Update response) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, ModTexts.ITEM);
            return;
        }
        if (player.level().getBlockEntity(response.getBlockPos()) instanceof Container container) {
            if (!validSlot(container, response.getSlot())) return;
            container.setItem(response.getSlot(), response.getItemStack());
            container.setChanged();
            player.containerMenu.broadcastChanges();
            CommonUtil.showUpdateSuccess(player, ModTexts.ITEM);
        } else {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
        }
    }

    public static void onEntityInventoryItemEditorUpdate(ServerPlayer player, EntityInventoryItemEditorPacket.Update response) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, ModTexts.ITEM);
            return;
        }
        if (player.level().getEntity(response.getEntityId()) instanceof Container container) {
            if (!validSlot(container, response.getSlot())) return;
            container.setItem(response.getSlot(), response.getItemStack());
            container.setChanged();
            player.containerMenu.broadcastChanges();
            CommonUtil.showUpdateSuccess(player, ModTexts.ITEM);
        } else {
            CommonUtil.showTargetError(player, ModTexts.ITEM);
        }
    }

    public static void onBlockEditorUpdate(ServerPlayer player, BlockEditorPacket.Update update) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, ModTexts.BLOCK);
            return;
        }
        var level = player.level();
        if (!level.hasChunkAt(update.getBlockPos())) return;
        level.setBlockAndUpdate(update.getBlockPos(), update.getBlockState());
        var blockEntity = level.getBlockEntity(update.getBlockPos());
        if (update.getTag() != null) {
            if (blockEntity == null) {
                CommonUtil.showTargetError(player, ModTexts.BLOCK);
                return;
            }
            blockEntity.loadWithComponents(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), update.getTag()));
            blockEntity.setChanged();
            level.sendBlockUpdated(update.getBlockPos(), update.getBlockState(), update.getBlockState(), 3);
        }
        CommonUtil.showUpdateSuccess(player, ModTexts.BLOCK);
    }

    public static void onEntityEditorUpdate(ServerPlayer player, EntityEditorPacket.Update update) {
        if (!PermissionLogic.hasPermission(player)) {
            CommonUtil.showPermissionError(player, ModTexts.ENTITY);
            return;
        }
        var entity = player.level().getEntity(update.getEntityId());
        if (entity != null && update.getTag() != null) {
            com.github.franckyi.ibeeditor.common.EditorData.loadEntity(entity, update.getTag());
            CommonUtil.showUpdateSuccess(player, ModTexts.ENTITY);
        } else {
            CommonUtil.showTargetError(player, ModTexts.ENTITY);
        }
    }

    static boolean validSlot(Container container, int slot) {
        return slot >= 0 && slot < container.getContainerSize();
    }

    static void syncInventory(ServerPlayer player) {
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();
        if (player.containerMenu != player.inventoryMenu) player.containerMenu.broadcastChanges();
    }

}
