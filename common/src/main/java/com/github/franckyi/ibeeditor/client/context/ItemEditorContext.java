package com.github.franckyi.ibeeditor.client.context;

import com.github.franckyi.ibeeditor.client.ClientData;
import com.github.franckyi.ibeeditor.client.ClientUtil;
import com.github.franckyi.ibeeditor.client.Vault;
import com.github.franckyi.ibeeditor.common.ModTexts;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

public class ItemEditorContext extends EditorContext<ItemEditorContext> {
    private ItemStack itemStack;
    private final net.minecraft.core.HolderLookup.Provider registries;

    public ItemEditorContext(ItemStack itemStack, Component errorTooltip, boolean canSaveToVault, Consumer<ItemEditorContext> action) {
        this(itemStack, ClientData.registries(), errorTooltip, canSaveToVault, action);
    }

    public ItemEditorContext(ItemStack itemStack, net.minecraft.core.HolderLookup.Provider registries, Component errorTooltip, boolean canSaveToVault, Consumer<ItemEditorContext> action) {
        super(com.github.franckyi.ibeeditor.common.EditorData.writeItem(itemStack, registries), errorTooltip, canSaveToVault, action);
        this.itemStack = itemStack;
        this.registries = registries;
    }

    @Override
    public net.minecraft.core.HolderLookup.Provider getRegistries() { return registries; }

    public ItemStack getItemStack() {
        return com.github.franckyi.ibeeditor.common.EditorData.readItem(getTag(), registries);
    }

    @Override
    public void update() {
        itemStack = com.github.franckyi.ibeeditor.common.EditorData.readItem(getTag(), registries);
        super.update();
    }

    @Override
    public void saveToVault() {
        Vault.getInstance().saveItem(getTag());
        ClientUtil.showMessage(ModTexts.Messages.successSavedVault(ModTexts.ITEM));
    }

    @Override
    public MutableComponent getTargetName() {
        return ModTexts.ITEM;
    }

    @Override
    public String getCommandName() {
        return "/give";
    }

    @Override
    protected String getCommand() {
        var components = getTag().getCompound("components");
        var values = new java.util.ArrayList<String>();
        for (String key : components.getAllKeys()) {
            values.add(key.startsWith("!") ? key : key + "=" + components.get(key));
        }
        return "/give @p " + getItemStack().getItem() + (values.isEmpty() ? "" : "[" + String.join(",", values) + "]") + " " + getItemStack().getCount();
    }
}
