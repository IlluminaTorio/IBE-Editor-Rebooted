package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.NBTTagModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.*;
import com.github.franckyi.ibeeditor.client.screen.model.entry.*;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.*;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.EditorType;
import com.github.franckyi.ibeeditor.common.network.MainHandItemEditorPacket;
import io.netty.buffer.Unpooled;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(EphemeralTestServerProvider.class)
class PortDataTest {
    private ItemEditorModel model(MinecraftServer server, String snbt) throws Exception {
        var stack = EditorData.readItem(TagParser.parseTag(snbt), server.registryAccess());
        var context = new ItemEditorContext(stack, server.registryAccess(), null, false, ignored -> {});
        var model = new ItemEditorModel(context);
        model.initalize();
        model.getCategories().forEach(category -> category.initalize());
        return model;
    }

    private ItemStack apply(MinecraftServer server, ItemEditorModel model) {
        model.apply();
        return EditorData.readItem(model.getContext().getTag(), server.registryAccess());
    }

    private <T> T category(ItemEditorModel model, Class<T> type) {
        return model.getCategories().stream().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    @Test
    void itemNameCountDamageAndUnbreakableUseComponents(MinecraftServer server) throws Exception {
        var model = model(server, "{id:'minecraft:diamond_sword',count:1}");
        var general = category(model, ItemGeneralCategoryModel.class);
        ((IntegerEntryModel) general.getEntries().get(1)).setValue(3);
        ((IntegerEntryModel) general.getEntries().get(2)).setValue(25);
        ((BooleanEntryModel) general.getEntries().get(3)).setValue(true);
        var display = category(model, ItemDisplayCategoryModel.class);
        ((TextEntryModel) display.getEntries().getFirst()).setValue(Component.literal("移植测试"));
        var result = apply(server, model);
        assertEquals(3, result.getCount());
        assertEquals(25, result.getDamageValue());
        assertTrue(result.has(DataComponents.UNBREAKABLE));
        assertEquals("移植测试", result.get(DataComponents.CUSTOM_NAME).getString());
    }

    @Test
    void unrelatedComponentsAndRemovedDefaultsSurviveStandardEditor(MinecraftServer server) throws Exception {
        var model = model(server, """
                {id:'minecraft:diamond_sword',count:1,components:{
                'minecraft:custom_data':{nested:{value:42},text:'keep me'},
                'minecraft:enchantment_glint_override':false,'!minecraft:attribute_modifiers':{}}}
                """);
        var result = apply(server, model);
        assertEquals(42, result.get(DataComponents.CUSTOM_DATA).copyTag().getCompound("nested").getInt("value"));
        assertFalse(result.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE));
        assertFalse(result.has(DataComponents.ATTRIBUTE_MODIFIERS));
    }

    @Test
    void enchantmentsUseDynamicRegistryAndStoredBookComponent(MinecraftServer server) throws Exception {
        for (String id : new String[]{"diamond_sword", "enchanted_book"}) {
            var model = model(server, "{id:'minecraft:" + id + "',count:1}");
            var category = category(model, ItemEnchantmentsCategoryModel.class);
            category.addEntryInList();
            var entry = (EnchantmentEntryModel) category.getEntries().getFirst();
            entry.setValue("minecraft:sharpness");
            entry.setLevel(7);
            var stack = apply(server, model);
            var type = id.equals("enchanted_book") ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
            assertEquals(7, stack.get(type).entrySet().iterator().next().getIntValue());
        }
    }

    @Test
    void attributeModifiersUseSlotAndOperationNames(MinecraftServer server) throws Exception {
        var model = model(server, """
                {id:'minecraft:diamond_sword',count:1,components:{'minecraft:attribute_modifiers':{
                 modifiers:[{type:'minecraft:generic.attack_damage',id:'example:damage',amount:9.0d,operation:'add_value',slot:'hand'}],
                 show_in_tooltip:false}}}
                """);
        var result = apply(server, model).get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().getFirst();
        assertEquals("example:damage", result.modifier().id().toString());
        assertEquals(9.0, result.modifier().amount());
        assertEquals("hand", result.slot().getSerializedName());
        assertFalse(apply(server, model).get(DataComponents.ATTRIBUTE_MODIFIERS).showInTooltip());
    }

    @Test
    void adventurePredicatesPreserveStateAndBlockLists(MinecraftServer server) throws Exception {
        var model = model(server, """
                {id:'minecraft:diamond_pickaxe',count:1,components:{'minecraft:can_break':{
                 predicates:[
                  {blocks:'minecraft:oak_log',state:{axis:'y'}},
                  {blocks:['minecraft:stone','minecraft:dirt']}]}}}
                """);
        var original = model.getContext().getItemStack().get(DataComponents.CAN_BREAK);
        var result = apply(server, model);
        assertEquals(original, result.get(DataComponents.CAN_BREAK));
    }

    @Test
    void canPlaceOnWritesSimpleBlockPredicates(MinecraftServer server) throws Exception {
        var model = model(server, "{id:'minecraft:stone',count:1}");
        var canDestroy = model.getCategories().stream()
                .filter(ItemBlockListCategoryModel.class::isInstance)
                .map(ItemBlockListCategoryModel.class::cast)
                .findFirst().orElseThrow();
        canDestroy.addEntryInList();
        var blockEntry = (com.github.franckyi.ibeeditor.client.screen.model.entry.BlockSelectionEntryModel) canDestroy.getEntries().getFirst();
        blockEntry.setValue("minecraft:stone");
        var result = apply(server, model);
        assertNotNull(result.get(DataComponents.CAN_BREAK));
        var componentNbt = EditorData.writeItem(result, server.registryAccess()).getCompound("components");
        assertTrue(componentNbt.get("minecraft:can_break").toString().contains("minecraft:stone"));
    }

    @Test
    void potionAndDyeRemainUsableAfterEditing(MinecraftServer server) throws Exception {
        var potion = model(server, """
                {id:'minecraft:potion',count:1,components:{'minecraft:potion_contents':{
                 potion:'minecraft:healing',custom_color:16711680,
                 custom_effects:[{id:'minecraft:speed',amplifier:2,duration:1200,show_particles:false,show_icon:true}]}}}
                """);
        var result = apply(server, potion).get(DataComponents.POTION_CONTENTS);
        assertEquals(16711680, result.customColor().orElseThrow());
        assertEquals(2, result.customEffects().getFirst().getAmplifier());
        assertFalse(result.customEffects().getFirst().isVisible());
        var armor = model(server, "{id:'minecraft:leather_chestplate',count:1,components:{'minecraft:dyed_color':65280}}");
        assertEquals(65280, apply(server, armor).get(DataComponents.DYED_COLOR).rgb());
    }

    @Test
    void hideFlagsEditPerComponentTooltipVisibility(MinecraftServer server) throws Exception {
        var model = model(server, """
                {id:'minecraft:diamond_sword',count:1,components:{
                 'minecraft:enchantments':{levels:{'minecraft:sharpness':3}},
                 'minecraft:attribute_modifiers':{modifiers:[]}}}
                """);
        var flags = category(model, ItemHideFlagsCategoryModel.class);
        var enchFlag = flags.getEntries().stream()
                .filter(HideFlagEntryModel.class::isInstance)
                .map(HideFlagEntryModel.class::cast)
                .filter(e -> e.getHideFlag() == ItemHideFlagsCategoryModel.HideFlag.ENCHANTMENTS)
                .findFirst().orElseThrow();
        enchFlag.setValue(true);
        var stack = apply(server, model);
        var enchantments = stack.get(DataComponents.ENCHANTMENTS);
        assertNotNull(enchantments);
        assertEquals(3, enchantments.getLevel(enchantments.keySet().iterator().next()));
        var componentNbt = EditorData.writeItem(stack, server.registryAccess()).getCompound("components");
        assertTrue(componentNbt.getCompound("minecraft:enchantments").toString().contains("show_in_tooltip:0b"));
    }

    @Test
    void hideTooltipComponentHidesWholeTooltip(MinecraftServer server) throws Exception {
        var model = model(server, "{id:'minecraft:stone',count:1}");
        var flags = category(model, ItemHideFlagsCategoryModel.class);
        flags.getEntries().stream()
                .filter(HideFlagEntryModel.class::isInstance)
                .map(HideFlagEntryModel.class::cast)
                .filter(e -> e.getHideFlag() == ItemHideFlagsCategoryModel.HideFlag.TOOLTIP)
                .findFirst().orElseThrow()
                .setValue(true);
        assertTrue(apply(server, model).has(DataComponents.HIDE_TOOLTIP));
    }

    @Test
    void payloadRoundTripRetainsComponents(MinecraftServer server) throws Exception {
        var item = EditorData.readItem(TagParser.parseTag("{id:'minecraft:stone',count:32,components:{'minecraft:custom_name':'网络测试','minecraft:custom_data':{test:1}}}"), server.registryAccess());
        var response = new MainHandItemEditorPacket.Response(new MainHandItemEditorPacket.Request(EditorType.NBT), true, item);
        var update = new MainHandItemEditorPacket.Update(response, item);
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
        try {
            MainHandItemEditorPacket.Update.SERIALIZER.write(update, buffer);
            var result = MainHandItemEditorPacket.Update.SERIALIZER.read(buffer);
            assertTrue(ItemStack.matches(item, result.getItemStack()));
            assertEquals(0, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }

    @Test
    void nbtTreeRoundTripRetainsMixedListsAndArrays() throws Exception {
        var original = TagParser.parseTag("{list:[{x:1},{y:'two'}],bytes:[B;1b,-2b],ints:[I;3,4],longs:[L;5L,6L],name:'中文'}");
        var tree = new NBTTagModel(original);
        assertEquals(original, tree.build());
    }

    @Test
    void invalidComponentDataIsDroppedWithoutReplacingInput(MinecraftServer server) {
        var original = new ItemStack(Items.DIAMOND_SWORD);
        var tag = EditorData.writeItem(original, server.registryAccess());
        var components = new CompoundTag();
        components.putString("minecraft:damage", "not an integer");
        tag.put("components", components);
        var parsed = EditorData.readItem(tag, server.registryAccess());
        assertFalse(parsed.isEmpty());
        assertEquals(0, parsed.getDamageValue());
        assertEquals(0, original.getDamageValue());
    }

    @Test
    void legacy1204VaultItemUpgradesWithoutLosingCustomData(MinecraftServer server) throws Exception {
        var legacy = TagParser.parseTag("""
                {id:'minecraft:diamond_sword',Count:2b,tag:{Damage:17,Unbreakable:1b,
                  Enchantments:[{id:'minecraft:sharpness',lvl:5s}],plugin_data:{keep:42}}}
                """);
        var item = EditorData.readItem(legacy, server.registryAccess());
        assertEquals(2, item.getCount());
        assertEquals(17, item.getDamageValue());
        assertTrue(item.has(DataComponents.UNBREAKABLE));
        assertEquals(5, item.get(DataComponents.ENCHANTMENTS).entrySet().iterator().next().getIntValue());
        assertEquals(42, item.get(DataComponents.CUSTOM_DATA).copyTag().getCompound("plugin_data").getInt("keep"));
        assertTrue(legacy.contains("tag"), "Migration must not mutate the saved source");
    }

    @Test
    void editingAnEmptyPotionAndDefaultEffectFlagsDoesNotInventData(MinecraftServer server) throws Exception {
        var empty = model(server, "{id:'minecraft:potion',count:1}");
        assertTrue(apply(server, empty).get(DataComponents.POTION_CONTENTS).potion().isEmpty());
        var effect = model(server, "{id:'minecraft:potion',count:1,components:{'minecraft:potion_contents':{custom_effects:[{id:'minecraft:speed',duration:1200}]}}}");
        var result = apply(server, effect).get(DataComponents.POTION_CONTENTS).customEffects().getFirst();
        assertTrue(result.isVisible());
        assertTrue(result.showIcon());
    }

    @Test
    void rawItemChangesRefreshTheStandardEditorAndCanRestoreRemovedComponents(MinecraftServer server) throws Exception {
        var model = model(server, "{id:'minecraft:diamond_sword',count:1,components:{'!minecraft:damage':{}}}");
        ((IntegerEntryModel) category(model, ItemGeneralCategoryModel.class).getEntries().get(2)).setValue(18);
        assertEquals(18, apply(server, model).getDamageValue());
        assertFalse(model.getContext().getTag().getCompound("components").contains("!minecraft:damage"));
        model.getContext().setTag(TagParser.parseTag("{id:'minecraft:leather_chestplate',count:1}"));
        assertEquals(Items.LEATHER_CHESTPLATE, model.getContext().getItemStack().getItem());
    }
}
