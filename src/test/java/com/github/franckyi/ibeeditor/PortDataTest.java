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
        var stack = EditorData.readItem(TagParser.parseCompoundFully(snbt), server.registryAccess());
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

    @Test void itemNameCountDamageAndUnbreakableUseComponents(MinecraftServer server) throws Exception {
        var model = model(server, "{id:'minecraft:diamond_sword',count:1}");
        var general = category(model, ItemGeneralCategoryModel.class);
        ((IntegerEntryModel)general.getEntries().get(1)).setValue(3);
        ((IntegerEntryModel)general.getEntries().get(2)).setValue(25);
        ((BooleanEntryModel)general.getEntries().get(3)).setValue(true);
        var display = category(model, ItemDisplayCategoryModel.class);
        ((TextEntryModel)display.getEntries().getFirst()).setValue(Component.literal("移植测试"));
        var result = apply(server, model);
        assertEquals(3, result.getCount());
        assertEquals(25, result.getDamageValue());
        assertTrue(result.has(DataComponents.UNBREAKABLE));
        assertEquals("移植测试", result.get(DataComponents.CUSTOM_NAME).getString());
    }

    @Test void unrelatedComponentsAndRemovedDefaultsSurviveStandardEditor(MinecraftServer server) throws Exception {
        var model = model(server, """
                {id:'minecraft:diamond_sword',count:1,components:{
                'minecraft:custom_data':{nested:{value:42},text:'keep me'},
                'minecraft:enchantment_glint_override':false,'!minecraft:attribute_modifiers':{}}}
                """);
        var result = apply(server, model);
        assertEquals(42, result.get(DataComponents.CUSTOM_DATA).copyTag().getCompoundOrEmpty("nested").getIntOr("value", 0));
        assertFalse(result.get(DataComponents.ENCHANTMENT_GLINT_OVERRIDE));
        assertFalse(result.has(DataComponents.ATTRIBUTE_MODIFIERS));
    }

    @Test void enchantmentsUseDynamicRegistryAndStoredBookComponent(MinecraftServer server) throws Exception {
        for (String id : new String[]{"diamond_sword", "enchanted_book"}) {
            var model = model(server, "{id:'minecraft:" + id + "',count:1}");
            var category = category(model, ItemEnchantmentsCategoryModel.class);
            category.addEntryInList();
            var entry = (EnchantmentEntryModel)category.getEntries().getFirst();
            entry.setValue("minecraft:sharpness"); entry.setLevel(7);
            var stack = apply(server, model);
            var type = id.equals("enchanted_book") ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
            assertEquals(7, stack.get(type).entrySet().iterator().next().getIntValue());
        }
    }

    @Test void attributesKeepIdentifierSlotAndDisplaySettings(MinecraftServer server) throws Exception {
        var model = model(server, """
            {id:'minecraft:diamond_sword',count:1,components:{'minecraft:attribute_modifiers':[
             {type:'minecraft:attack_damage',id:'example:damage',amount:9.0d,operation:'add_value',slot:'hand',display:{type:'hidden'}}]}}
            """);
        var result = apply(server, model).get(DataComponents.ATTRIBUTE_MODIFIERS).modifiers().getFirst();
        assertEquals("example:damage", result.modifier().id().toString());
        assertEquals(9.0, result.modifier().amount());
        assertEquals("hand", result.slot().getSerializedName());
        assertEquals("HIDDEN", result.display().type().name());
    }

    @Test void adventurePredicatesPreserveStateAndBlockLists(MinecraftServer server) throws Exception {
        var model = model(server, """
            {id:'minecraft:diamond_pickaxe',count:1,components:{'minecraft:can_break':[
             {blocks:'minecraft:oak_log',state:{axis:'y'}},
             {blocks:['minecraft:stone','minecraft:dirt']}]}}
            """);
        var original = model.getContext().getItemStack().get(DataComponents.CAN_BREAK);
        var result = apply(server, model);
        assertEquals(original, result.get(DataComponents.CAN_BREAK));
    }

    @Test void potionAndDyeRemainUsableAfterEditing(MinecraftServer server) throws Exception {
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

    @Test void hiddenComponentsAndWholeTooltipFlagArePreserved(MinecraftServer server) throws Exception {
        var model = model(server, """
            {id:'minecraft:stone',count:1,components:{'minecraft:tooltip_display':{
             hide_tooltip:true,hidden_components:['minecraft:enchantments','minecraft:custom_name']}}}
            """);
        var tooltip = apply(server, model).get(DataComponents.TOOLTIP_DISPLAY);
        assertTrue(tooltip.hideTooltip());
        assertTrue(tooltip.hiddenComponents().contains(DataComponents.CUSTOM_NAME));
        assertTrue(tooltip.hiddenComponents().contains(DataComponents.ENCHANTMENTS));
    }

    @Test void payloadRoundTripRetainsComponents(MinecraftServer server) throws Exception {
        var item = EditorData.readItem(TagParser.parseCompoundFully("{id:'minecraft:stone',count:32,components:{'minecraft:custom_name':'网络测试','minecraft:custom_data':{test:1}}}"), server.registryAccess());
        var response = new MainHandItemEditorPacket.Response(new MainHandItemEditorPacket.Request(EditorType.NBT), true, item);
        var update = new MainHandItemEditorPacket.Update(response, item);
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess());
        try {
            MainHandItemEditorPacket.Update.SERIALIZER.write(update, buffer);
            var result = MainHandItemEditorPacket.Update.SERIALIZER.read(buffer);
            assertTrue(ItemStack.matches(item, result.getItemStack()));
            assertEquals(0, buffer.readableBytes());
        } finally { buffer.release(); }
    }

    @Test void nbtTreeRoundTripRetainsMixedListsAndArrays() throws Exception {
        var original = TagParser.parseCompoundFully("{mixed:[1,'text',{x:2}],bytes:[B;1b,-2b],ints:[I;3,4],longs:[L;5L,6L],name:'中文'}");
        var tree = new NBTTagModel(original);
        assertEquals(original, tree.build());
    }

    @Test void invalidComponentDataIsRejectedWithoutReplacingInput(MinecraftServer server) {
        var original = new ItemStack(Items.DIAMOND_SWORD);
        var tag = EditorData.writeItem(original, server.registryAccess());
        var components = new CompoundTag();
        components.putString("minecraft:damage", "not an integer");
        tag.put("components", components);
        assertThrows(IllegalStateException.class, () -> EditorData.readItem(tag, server.registryAccess()));
        assertEquals(0, original.getDamageValue());
    }

    @Test void legacy1204VaultItemUpgradesWithoutLosingCustomData(MinecraftServer server) throws Exception {
        var legacy = TagParser.parseCompoundFully("""
            {id:'minecraft:diamond_sword',Count:2b,tag:{Damage:17,Unbreakable:1b,
              Enchantments:[{id:'minecraft:sharpness',lvl:5s}],plugin_data:{keep:42}}}
            """);
        var item = EditorData.readItem(legacy, server.registryAccess());
        assertEquals(2, item.getCount());
        assertEquals(17, item.getDamageValue());
        assertTrue(item.has(DataComponents.UNBREAKABLE));
        assertEquals(5, item.get(DataComponents.ENCHANTMENTS).entrySet().iterator().next().getIntValue());
        assertEquals(42, item.get(DataComponents.CUSTOM_DATA).copyTag().getCompoundOrEmpty("plugin_data").getIntOr("keep", 0));
        assertTrue(legacy.contains("tag"), "Migration must not mutate the saved source");
    }

    @Test void editingAnEmptyPotionAndDefaultEffectFlagsDoesNotInventData(MinecraftServer server) throws Exception {
        var empty = model(server, "{id:'minecraft:potion',count:1}");
        assertTrue(apply(server, empty).get(DataComponents.POTION_CONTENTS).potion().isEmpty());
        var effect = model(server, "{id:'minecraft:potion',count:1,components:{'minecraft:potion_contents':{custom_effects:[{id:'minecraft:speed',duration:1200}]}}}");
        var result = apply(server, effect).get(DataComponents.POTION_CONTENTS).customEffects().getFirst();
        assertTrue(result.isVisible());
        assertTrue(result.showIcon());
    }

    @Test void rawItemChangesRefreshTheStandardEditorAndCanRestoreRemovedComponents(MinecraftServer server) throws Exception {
        var model = model(server, "{id:'minecraft:diamond_sword',count:1,components:{'!minecraft:damage':{}}}");
        ((IntegerEntryModel)category(model, ItemGeneralCategoryModel.class).getEntries().get(2)).setValue(18);
        assertEquals(18, apply(server, model).getDamageValue());
        assertFalse(model.getContext().getTag().getCompoundOrEmpty("components").contains("!minecraft:damage"));
        model.getContext().setTag(TagParser.parseCompoundFully("{id:'minecraft:leather_chestplate',count:1}"));
        assertEquals(Items.LEATHER_CHESTPLATE, model.getContext().getItemStack().getItem());
    }
}
