package com.github.franckyi.ibeeditor;

import com.github.franckyi.ibeeditor.client.context.BlockEditorContext;
import com.github.franckyi.ibeeditor.client.context.EditorContext;
import com.github.franckyi.ibeeditor.client.context.EntityEditorContext;
import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.EntityEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.SNBTEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.CategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.block.BlockContainerCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.block.BlockStateCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.entity.EntityGeneralCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.item.*;
import com.github.franckyi.ibeeditor.client.screen.model.entry.*;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.*;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextEditorOutputFormatter;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.guapi.api.GuapiHelper;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.List;

import static com.github.franckyi.guapi.api.GuapiHelper.text;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(EphemeralTestServerProvider.class)
class AllEditorCommandsTest {


    private static MutableComponent guiText(String str, com.github.franckyi.ibeeditor.client.util.texteditor.Formatting... formattings) {
        var formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(str, 0, List.of(formattings));
        return formatter.getText();
    }

    private static MutableComponent guiPlain(String str) {
        return guiText(str);
    }

    private static MutableComponent guiColored(String str, int from, int to, String color) {
        return guiText(str, new com.github.franckyi.ibeeditor.client.util.texteditor.ColorFormatting(from, to, color));
    }

    static class TestItemContext extends ItemEditorContext {
        TestItemContext(ItemStack stack, MinecraftServer server) {
            super(stack, server.registryAccess(), null, false, ignored -> {});
        }
        public String command() { return getCommand(); }
    }

    static class TestEntityContext extends EntityEditorContext {
        TestEntityContext(CompoundTag tag, MinecraftServer server) {
            super(tag, server.registryAccess(), null, false, ignored -> {});
        }
        public String command() { return getCommand(); }
    }

    static class TestBlockContext extends BlockEditorContext {
        TestBlockContext(BlockState state, CompoundTag tag, MinecraftServer server) {
            super(state, tag, server.registryAccess(), null, ignored -> {});
        }
        public String command() { return getCommand(); }
    }

    private ItemEditorModel itemModel(MinecraftServer server, String snbt) throws Exception {
        var stack = EditorData.readItem(TagParser.parseTag(snbt), server.registryAccess());
        var context = new TestItemContext(stack, server);
        var model = new ItemEditorModel(context);
        model.initalize();
        model.getCategories().forEach(category -> category.initalize());
        return model;
    }

    private ItemStack applyItem(MinecraftServer server, ItemEditorModel model) {
        model.apply();
        return EditorData.readItem(model.getContext().getTag(), server.registryAccess());
    }

    private <T extends CategoryModel> T category(ItemEditorModel model, Class<T> type) {
        return model.getCategories().stream().filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }


    private void assertCommandWorks(MinecraftServer server, String command) throws CommandSyntaxException {
        assertTrue(command.length() > 1, "empty command");
        String cmd = command.startsWith("/") ? command.substring(1) : command;
        var src = server.createCommandSourceStack().withPermission(2);
        CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
        var parse = dispatcher.parse(cmd, src);
        assertTrue(parse.getContext().getCommand() != null && parse.getExceptions().isEmpty(),
                () -> "Command did not parse: " + command + " -> " + parse.getExceptions().values().stream().findFirst().map(CommandSyntaxException::getMessage).orElse("incomplete"));
        try {
            dispatcher.execute(parse);
        } catch (CommandSyntaxException e) {
            String msg = e.getRawMessage().getString();
            assertTrue(msg.contains("No player was found"),
                    () -> "Command execution failed: " + command + " -> " + msg);
        }
    }


    @Test
    void generalCountDamageUnbreakable(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var general = category(model, ItemGeneralCategoryModel.class);
        ((IntegerEntryModel) general.getEntries().get(1)).setValue(3);
        ((IntegerEntryModel) general.getEntries().get(2)).setValue(25);
        ((BooleanEntryModel) general.getEntries().get(3)).setValue(true);
        var result = applyItem(server, model);
        assertEquals(3, result.getCount());
        assertEquals(25, result.getDamageValue());
        assertTrue(result.has(DataComponents.UNBREAKABLE));
        assertCommandWorks(server, contextCommand(model));
    }

    @Test
    void generalItemChange(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:stone',count:5}");
        var general = category(model, ItemGeneralCategoryModel.class);
        ((ItemSelectionEntryModel) general.getEntries().get(0)).setValue("minecraft:netherite_pickaxe");
        var result = applyItem(server, model);
        assertEquals(Items.NETHERITE_PICKAXE, result.getItem());
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void customNamePlainGuiText(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var display = category(model, ItemDisplayCategoryModel.class);
        ((TextEntryModel) display.getEntries().getFirst()).setValue(guiPlain("Меч"));
        var result = applyItem(server, model);
        assertEquals("Меч", result.getHoverName().getString());
        assertTrue(isExplicitlyUpright(result.get(DataComponents.CUSTOM_NAME)));
        assertCommandWorks(server, contextCommand(model));
    }

    @Test
    void customNameColoredGuiText(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var display = category(model, ItemDisplayCategoryModel.class);
        ((TextEntryModel) display.getEntries().getFirst()).setValue(guiColored("RedSword", 0, 3, "#FF0000"));
        var result = applyItem(server, model);
        assertEquals("RedSword", result.getHoverName().getString());
        var red = result.get(DataComponents.CUSTOM_NAME).getSiblings().stream()
                .filter(s -> s.getString().equals("Red")).findFirst().orElseThrow();
        var color = red.getStyle().getColor();
        assertNotNull(color, "styled name must keep its color");
        assertEquals(0xFF0000, color.getValue());
        assertCommandWorks(server, contextCommand(model));
    }

    @Test
    void customNameSpecialCharacters(MinecraftServer server) throws Exception {
        for (String name : new String[]{"it's a 'quoted' name", "日本語の名前", "Стрелка -> и \"кавычки\"", "line\\break"}) {
            var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
            var display = category(model, ItemDisplayCategoryModel.class);
            ((TextEntryModel) display.getEntries().getFirst()).setValue(guiPlain(name));
            var result = applyItem(server, model);
            assertEquals(name, result.getHoverName().getString(), "round-trip for " + name);
            assertCommandWorks(server, contextCommand(model));
        }
    }

    @Test
    void loreEntriesGuiText(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var display = category(model, ItemDisplayCategoryModel.class);
        display.addEntryInList();
        display.addEntryInList();
        var entries = display.getEntries();
        ((TextEntryModel) entries.get(2)).setValue(guiPlain("Первая строка"));
        ((TextEntryModel) entries.get(3)).setValue(guiColored("Gold line", 0, 4, "#FFAA00"));
        var result = applyItem(server, model);
        var lore = result.get(DataComponents.LORE);
        assertNotNull(lore);
        assertEquals(2, lore.lines().size());
        assertEquals("Первая строка", lore.lines().get(0).getString());
        assertEquals("Gold line", lore.lines().get(1).getString());
        assertCommandWorks(server, contextCommand(model));
    }

    @Test
    void displayNameReadFromVanillaItemRoundTrips(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1,components:{'minecraft:custom_name':'{\"text\":\"Old\",\"color\":\"dark_blue\"}','minecraft:lore':['\"line one\"','{\"text\":\"line two\",\"color\":\"gold\"}']}}");
        var display = category(model, ItemDisplayCategoryModel.class);
        assertEquals("Old", ((TextEntryModel) display.getEntries().getFirst()).getValue().getString());
        assertEquals(5, display.getEntries().size());
        ((TextEntryModel) display.getEntries().getFirst()).setValue(guiPlain("New"));
        var result = applyItem(server, model);
        assertEquals("New", result.getHoverName().getString());
        assertEquals(2, result.get(DataComponents.LORE).lines().size());
        assertCommandWorks(server, contextCommand(model));
    }


    private static boolean isExplicitlyUpright(Component name) {
        return !ItemDisplayCategoryModel.isNameItalic(name);
    }

    @Test
    void customNameItalicToggle(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var display = category(model, ItemDisplayCategoryModel.class);
        assertFalse(((BooleanEntryModel) display.getEntries().get(1)).getValue(), "fresh items default to upright");
        ((TextEntryModel) display.getEntries().getFirst()).setValue(guiPlain("Меч"));
        var result = applyItem(server, model);
        assertTrue(isExplicitlyUpright(result.get(DataComponents.CUSTOM_NAME)), "new name must be upright by default");
        assertTrue(contextCommand(model).contains("italic"), "the /give command must carry italic:false");
        assertCommandWorks(server, contextCommand(model));

        var model2 = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var display2 = category(model2, ItemDisplayCategoryModel.class);
        ((BooleanEntryModel) display2.getEntries().get(1)).setValue(true);
        ((TextEntryModel) display2.getEntries().getFirst()).setValue(guiPlain("Косой"));
        var result2 = applyItem(server, model2);
        assertFalse(isExplicitlyUpright(result2.get(DataComponents.CUSTOM_NAME)), "checked italic must render italic");
        assertCommandWorks(server, contextCommand(model2));

        var model3 = itemModel(server, "{id:'minecraft:diamond_sword',count:1,components:{'minecraft:custom_name':'{\"text\":\"Наковальня\",\"italic\":false}'}}");
        var display3 = category(model3, ItemDisplayCategoryModel.class);
        assertFalse(((BooleanEntryModel) display3.getEntries().get(1)).getValue(), "anvil names are upright");
        ((TextEntryModel) display3.getEntries().getFirst()).setValue(guiPlain("Другое имя"));
        var result3 = applyItem(server, model3);
        assertTrue(isExplicitlyUpright(result3.get(DataComponents.CUSTOM_NAME)), "upright names stay upright");
        assertCommandWorks(server, contextCommand(model3));

        var model4 = itemModel(server, "{id:'minecraft:diamond_sword',count:1,components:{'minecraft:custom_name':'{\"text\":\"Наковальня\",\"italic\":false}'}}");
        var display4 = category(model4, ItemDisplayCategoryModel.class);
        ((BooleanEntryModel) display4.getEntries().get(1)).setValue(true);
        ((TextEntryModel) display4.getEntries().getFirst()).setValue(guiPlain("Другое имя"));
        var result4 = applyItem(server, model4);
        assertFalse(isExplicitlyUpright(result4.get(DataComponents.CUSTOM_NAME)), "toggled name must render italic");
        assertCommandWorks(server, contextCommand(model4));

        var model5 = itemModel(server, "{id:'minecraft:diamond_sword',count:1,components:{'minecraft:custom_name':'{\"text\":\"Наклон\",\"italic\":true}'}}");
        var display5 = category(model5, ItemDisplayCategoryModel.class);
        assertTrue(((BooleanEntryModel) display5.getEntries().get(1)).getValue(), "explicit italic reads as italic");
    }


    @Test
    void enchantments(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var ench = category(model, ItemEnchantmentsCategoryModel.class);
        ench.addEntryInList();
        var entry = (EnchantmentEntryModel) ench.getEntries().getFirst();
        entry.setValue("minecraft:sharpness");
        entry.setLevel(7);
        var result = applyItem(server, model);
        var levels = result.get(DataComponents.ENCHANTMENTS);
        assertNotNull(levels);
        assertEquals(7, levels.entrySet().iterator().next().getIntValue());
        assertCommandWorks(server, contextCommand(model));
    }

    @Test
    void storedEnchantmentsOnBook(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:enchanted_book',count:1}");
        var ench = category(model, ItemEnchantmentsCategoryModel.class);
        ench.addEntryInList();
        var entry = (EnchantmentEntryModel) ench.getEntries().getFirst();
        entry.setValue("minecraft:protection");
        entry.setLevel(4);
        var result = applyItem(server, model);
        assertEquals(4, result.get(DataComponents.STORED_ENCHANTMENTS).entrySet().iterator().next().getIntValue());
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void attributeModifiers(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var attr = category(model, ItemAttributeModifiersCategoryModel.class);
        attr.addEntryInList();
        var entry = (AttributeModifierEntryModel) attr.getEntries().getFirst();
        entry.setAttributeName("minecraft:generic.attack_damage");
        entry.setSlot(AttributeModifierEntryModel.Slot.MAINHAND);
        entry.setOperation(AttributeModifierEntryModel.Operation.ADD);
        entry.setAmount(12.5);
        var result = applyItem(server, model);
        var modifiers = result.get(DataComponents.ATTRIBUTE_MODIFIERS);
        assertNotNull(modifiers);
        assertEquals(1, modifiers.modifiers().size());
        assertEquals(12.5, modifiers.modifiers().getFirst().modifier().amount());
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void hideFlags(MinecraftServer server) throws Exception {
        var model = itemModel(server, """
                {id:'minecraft:diamond_sword',count:1,components:{
                 'minecraft:enchantments':{levels:{'minecraft:sharpness':3},show_in_tooltip:true},
                 'minecraft:attribute_modifiers':{modifiers:[],show_in_tooltip:true},
                 'minecraft:unbreakable':{show_in_tooltip:true}}}
                """);
        var flags = category(model, ItemHideFlagsCategoryModel.class);
        for (var entry : flags.getEntries()) {
            if (entry instanceof HideFlagEntryModel hideFlag) {
                hideFlag.setValue(true);
            }
        }
        var result = applyItem(server, model);
        assertTrue(result.has(DataComponents.HIDE_TOOLTIP));
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void canDestroyAndCanPlaceOn(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:stone',count:1}");
        var canDestroy = model.getCategories().stream()
                .filter(ItemBlockListCategoryModel.class::isInstance)
                .map(ItemBlockListCategoryModel.class::cast)
                .findFirst().orElseThrow();
        canDestroy.addEntryInList();
        ((BlockSelectionEntryModel) canDestroy.getEntries().getFirst()).setValue("minecraft:oak_log");
        var canPlaceOn = model.getCategories().stream()
                .filter(ItemBlockListCategoryModel.class::isInstance)
                .map(ItemBlockListCategoryModel.class::cast)
                .skip(1).findFirst().orElseThrow();
        canPlaceOn.addEntryInList();
        ((BlockSelectionEntryModel) canPlaceOn.getEntries().getFirst()).setValue("minecraft:dirt");
        var result = applyItem(server, model);
        assertNotNull(result.get(DataComponents.CAN_BREAK));
        assertNotNull(result.get(DataComponents.CAN_PLACE_ON));
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void potionContents(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:potion',count:1}");
        var potion = category(model, ItemPotionEffectsCategoryModel.class);
        var defaultPotion = (PotionSelectionEntryModel) potion.getEntries().getFirst();
        defaultPotion.setValue("minecraft:healing");
        defaultPotion.setCustomColor(0xFF0000);
        potion.addEntryInList();
        var effect = (PotionEffectEntryModel) potion.getEntries().get(1);
        effect.setValue("minecraft:speed");
        effect.setAmplifier(2);
        effect.setDuration(1200);
        effect.setAmbient(true);
        effect.setShowParticles(false);
        effect.setShowIcon(true);
        var result = applyItem(server, model);
        var contents = result.get(DataComponents.POTION_CONTENTS);
        assertNotNull(contents);
        assertEquals("minecraft:healing", contents.potion().orElseThrow().unwrapKey().orElseThrow().location().toString());
        assertEquals(0xFF0000, contents.customColor().orElseThrow());
        var mobEffect = contents.customEffects().getFirst();
        assertEquals(2, mobEffect.getAmplifier());
        assertEquals(1200, mobEffect.getDuration());
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void dyedArmorColor(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:leather_chestplate',count:1}");
        var dyeable = category(model, ItemDyeableCategoryModel.class);
        ((ArmorColorEntryModel) dyeable.getEntries().getFirst()).setValue(0x00FFAA);
        var result = applyItem(server, model);
        assertEquals(0x00FFAA, result.get(DataComponents.DYED_COLOR).rgb());
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void kitchenSinkItem(MinecraftServer server) throws Exception {
        var model = itemModel(server, "{id:'minecraft:diamond_sword',count:1}");
        var general = category(model, ItemGeneralCategoryModel.class);
        ((IntegerEntryModel) general.getEntries().get(1)).setValue(2);
        ((IntegerEntryModel) general.getEntries().get(2)).setValue(10);
        ((BooleanEntryModel) general.getEntries().get(3)).setValue(true);
        var display = category(model, ItemDisplayCategoryModel.class);
        ((TextEntryModel) display.getEntries().getFirst()).setValue(guiColored("Легендарный меч", 0, 10, "#FFD700"));
        display.addEntryInList();
        ((TextEntryModel) display.getEntries().get(2)).setValue(guiPlain("Наносит урон"));
        var ench = category(model, ItemEnchantmentsCategoryModel.class);
        ench.addEntryInList();
        var enchEntry = (EnchantmentEntryModel) ench.getEntries().getFirst();
        enchEntry.setValue("minecraft:sharpness");
        enchEntry.setLevel(10);
        var attr = category(model, ItemAttributeModifiersCategoryModel.class);
        attr.addEntryInList();
        var attrEntry = (AttributeModifierEntryModel) attr.getEntries().getFirst();
        attrEntry.setAttributeName("minecraft:generic.attack_speed");
        attrEntry.setSlot(AttributeModifierEntryModel.Slot.OFFHAND);
        attrEntry.setOperation(AttributeModifierEntryModel.Operation.MULTIPLY_BASE);
        attrEntry.setAmount(2.0);
        var canDestroy = model.getCategories().stream()
                .filter(ItemBlockListCategoryModel.class::isInstance)
                .map(ItemBlockListCategoryModel.class::cast)
                .findFirst().orElseThrow();
        canDestroy.addEntryInList();
        ((BlockSelectionEntryModel) canDestroy.getEntries().getFirst()).setValue("minecraft:stone");

        var result = applyItem(server, model);
        assertEquals(2, result.getCount());
        assertEquals(10, result.getDamageValue());
        assertTrue(result.has(DataComponents.UNBREAKABLE));
        assertEquals("Легендарный меч", result.getHoverName().getString());
        assertEquals(10, result.get(DataComponents.ENCHANTMENTS).entrySet().iterator().next().getIntValue());
        assertEquals(1, result.get(DataComponents.LORE).lines().size());
        assertNotNull(result.get(DataComponents.ATTRIBUTE_MODIFIERS));
        assertNotNull(result.get(DataComponents.CAN_BREAK));
        assertCommandWorks(server, contextCommand(model));
    }


    @Test
    void snbtEditorEditThenCommand(MinecraftServer server) throws Exception {
        var stack = EditorData.readItem(TagParser.parseTag("{id:'minecraft:diamond_sword',count:1}"), server.registryAccess());
        var context = new TestItemContext(stack, server);
        var model = new SNBTEditorModel(context);
        model.setValue("{id:'minecraft:diamond_sword',count:1,components:{'minecraft:custom_name':'\"Из SNBT\"','minecraft:enchantments':{levels:{'minecraft:unbreaking':3}}}}");
        model.apply();
        var result = EditorData.readItem(context.getTag(), server.registryAccess());
        assertEquals("Из SNBT", result.getHoverName().getString());
        assertEquals(3, result.get(DataComponents.ENCHANTMENTS).entrySet().iterator().next().getIntValue());
        assertCommandWorks(server, context.command());
    }






    private static String contextCommand(ItemEditorModel model) {
        return ((TestItemContext) model.getContext()).command();
    }
}
