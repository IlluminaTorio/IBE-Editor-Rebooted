package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.ClientData;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.function.Consumer;

public class BlockEditorContext extends EditorContext<BlockEditorContext> {
    private BlockState blockState;
    private final BlockState originalBlockState;
    private final BlockEntity blockEntity;
    private final net.minecraft.core.HolderLookup.Provider registries;

    public BlockEditorContext(BlockState blockState, CompoundTag tag, Component errorTooltip, Consumer<BlockEditorContext> action) {
        this(blockState, tag, ClientData.registries(), errorTooltip, action);
    }

    public BlockEditorContext(BlockState blockState, CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries,
                              Component errorTooltip, Consumer<BlockEditorContext> action) {
        super(tag, errorTooltip, false, action);
        this.blockState = blockState;
        this.originalBlockState = blockState;
        this.registries = registries;
        this.blockEntity = tag == null ? null : BlockEntity.loadStatic(BlockPos.ZERO, blockState, tag, registries);
    }

    @Override
    public net.minecraft.core.HolderLookup.Provider getRegistries() { return registries; }

    public BlockState getBlockState() {
        return blockState;
    }

    public <T extends Comparable<T>> void updateBlockState(Property<T> property, T value) {
        blockState = blockState.setValue(property, value);
    }

    public BlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public MutableComponent getTargetName() {
        return ModTexts.BLOCK;
    }

    @Override
    public String getCommandName() {
        return isStateUnchanged() && getTag() != null ? "/data" : "/setblock";
    }

    private boolean isStateUnchanged() {
        return getBlockState() == originalBlockState;
    }

    @Override
    protected String getCommand() {
        String blockStateStr = getBlockState().toString();
        if (isStateUnchanged() && getTag() != null) {
            return String.format("/data merge block ~ ~ ~ %s", getTag());
        }
        return String.format("/setblock ~ ~ ~ %s%s%s replace", BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock()),
                getBlockState().getProperties().isEmpty() ? "" : blockStateStr.substring(blockStateStr.indexOf("[")), getTag() == null ? "" : getTag());
    }
}
