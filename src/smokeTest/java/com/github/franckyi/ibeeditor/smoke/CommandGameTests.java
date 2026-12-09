package com.github.franckyi.ibeeditor.smoke;

import com.github.franckyi.ibeeditor.client.context.BlockEditorContext;
import com.github.franckyi.ibeeditor.client.context.EntityEditorContext;
import com.github.franckyi.ibeeditor.client.screen.model.BlockEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.EntityEditorModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.block.BlockContainerCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.block.BlockStateCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.category.entity.EntityGeneralCategoryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.EnumEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.FloatEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.IntegerEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.StringEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel;
import com.github.franckyi.ibeeditor.client.util.texteditor.TextEditorOutputFormatter;
import com.github.franckyi.ibeeditor.common.EditorData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import java.util.List;

import static com.github.franckyi.guapi.api.GuapiHelper.text;

@net.neoforged.neoforge.gametest.GameTestHolder("ibeeditor_smoketest")
@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
public final class CommandGameTests {
    private CommandGameTests() {}

    private static net.minecraft.network.chat.MutableComponent guiText(String str) {
        var formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(str, 0, List.of());
        return formatter.getText();
    }

    @GameTest(template = "empty", setupTicks = 10)
    public static void entityEditorSummonCommandWorks(GameTestHelper helper) {
        try {
            var level = helper.getLevel();
            var registries = level.registryAccess();
            var tag = new CompoundTag();
            tag.putString("id", "minecraft:villager");
            tag.putFloat("Health", 20.0f);
            var context = new EntityEditorContext(tag, registries, null, false, ignored -> {}) {
                public String exposedCommand() { return getCommand(); }
            };
            var model = new EntityEditorModel(context);
            model.initalize();
            model.getCategories().forEach(c -> c.initalize());
            var general = model.getCategories().stream()
                    .filter(EntityGeneralCategoryModel.class::isInstance)
                    .map(EntityGeneralCategoryModel.class::cast).findFirst().orElseThrow();
            ((FloatEntryModel) general.getEntries().get(0)).setValue(13.5f);
            ((TextEntryModel) general.getEntries().get(1)).setValue(guiText("Боб"));
            ((BooleanEntryModel) general.getEntries().get(2)).setValue(true);
            ((BooleanEntryModel) general.getEntries().get(3)).setValue(true);
            ((BooleanEntryModel) general.getEntries().get(6)).setValue(true);
            ((IntegerEntryModel) general.getEntries().get(7)).setValue(120);
            model.apply();

            BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
            String cmd = context.exposedCommand().replaceFirst("~ ~ ~", pos.getX() + " " + pos.getY() + " " + pos.getZ());
            System.out.println("IBE_ENTITY_COMMAND|" + cmd);
            MinecraftServer server = level.getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(2), cmd);

            List<net.minecraft.world.entity.npc.Villager> villagers = level.getEntitiesOfClass(
                    net.minecraft.world.entity.npc.Villager.class, new AABB(pos).inflate(3));
            helper.assertTrue(villagers.size() == 1, "expected exactly 1 summoned villager, got " + villagers.size());
            var villager = villagers.getFirst();
            helper.assertTrue("Боб".equals(villager.getCustomName().getString()),
                    "custom name lost: " + villager.getCustomName().getString());
            helper.assertTrue(villager.isCustomNameVisible(), "CustomNameVisible lost");
            helper.assertTrue(villager.isInvulnerable(), "Invulnerable lost");
            helper.assertTrue(villager.isCurrentlyGlowing(), "Glowing lost");
            helper.assertTrue(villager.getHealth() == 13.5f, "Health lost: " + villager.getHealth());
            helper.assertTrue(villager.getRemainingFireTicks() == 120, "Fire lost: " + villager.getRemainingFireTicks());
            System.out.println("IBE_ENTITY_COMMAND PASS");
            helper.succeed();
        } catch (Exception error) {
            throw new RuntimeException(error);
        }
    }

    @GameTest(template = "empty", setupTicks = 10)
    public static void blockEditorSetblockCommandWorks(GameTestHelper helper) {
        try {
            var level = helper.getLevel();
            var registries = level.registryAccess();
            BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
            BlockState chest = Blocks.CHEST.defaultBlockState();
            level.setBlockAndUpdate(pos, chest);
            BlockEntity be = level.getBlockEntity(pos);
            helper.assertTrue(be != null, "chest block entity missing");
            CompoundTag savedTag = be.saveWithFullMetadata(registries);
            BlockState savedState = level.getBlockState(pos);

            var nbtContext = new BlockEditorContext(savedState, savedTag, registries, null, ignored -> {}) {
                public String exposedCommand() { return getCommand(); }
            };
            var nbtModel = new BlockEditorModel(nbtContext);
            nbtModel.initalize();
            nbtModel.getCategories().forEach(c -> c.initalize());
            var container = nbtModel.getCategories().stream()
                    .filter(BlockContainerCategoryModel.class::isInstance)
                    .map(BlockContainerCategoryModel.class::cast).findFirst().orElseThrow();
            ((TextEntryModel) container.getEntries().get(0)).setValue(guiText("Мой сундук"));
            ((StringEntryModel) container.getEntries().get(1)).setValue("secret-code");
            nbtModel.apply();
            String dataCmd = nbtContext.exposedCommand().replaceFirst("~ ~ ~", pos.getX() + " " + pos.getY() + " " + pos.getZ());
            System.out.println("IBE_BLOCK_COMMAND|" + dataCmd);
            helper.assertTrue(dataCmd.startsWith("/data merge block "), "pure NBT edit must use /data merge block, got: " + dataCmd);
            MinecraftServer server = level.getServer();
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(2), dataCmd);
            CompoundTag afterMerge = level.getBlockEntity(pos).saveWithFullMetadata(registries);
            helper.assertTrue("Мой сундук".equals(EditorData.readJsonText(afterMerge.get("CustomName"), registries).getString()),
                    "CustomName not applied by /data merge command: " + afterMerge.get("CustomName"));
            helper.assertTrue("secret-code".equals(afterMerge.getString("Lock")),
                    "Lock not applied by /data merge command: " + afterMerge.getString("Lock"));

            var stateContext = new BlockEditorContext(level.getBlockState(pos), afterMerge, registries, null, ignored -> {}) {
                public String exposedCommand() { return getCommand(); }
            };
            var stateModel = new BlockEditorModel(stateContext);
            stateModel.initalize();
            stateModel.getCategories().forEach(c -> c.initalize());
            var stateCategory = stateModel.getCategories().stream()
                    .filter(BlockStateCategoryModel.class::isInstance)
                    .map(BlockStateCategoryModel.class::cast).findFirst().orElseThrow();
            for (var entry : stateCategory.getEntries()) {
                if (entry instanceof EnumEntryModel<?> enumEntry) {
                    if ("facing".equals(enumEntry.getLabel().getString().toLowerCase())) {
                        setEnum(enumEntry, "east");
                    }
                }
            }
            stateModel.apply();
            String setblockCmd = stateContext.exposedCommand().replaceFirst("~ ~ ~", pos.getX() + " " + pos.getY() + " " + pos.getZ());
            System.out.println("IBE_BLOCK_COMMAND|" + setblockCmd);
            helper.assertTrue(setblockCmd.startsWith("/setblock "), "state edit must use /setblock, got: " + setblockCmd);
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(2), setblockCmd);

            BlockState newState = level.getBlockState(pos);
            helper.assertTrue(newState.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.EAST,
                    "facing not applied: " + newState);
            CompoundTag afterSet = level.getBlockEntity(pos).saveWithFullMetadata(registries);
            helper.assertTrue("Мой сундук".equals(EditorData.readJsonText(afterSet.get("CustomName"), registries).getString()),
                    "CustomName lost after /setblock: " + afterSet.get("CustomName"));
            helper.assertTrue("secret-code".equals(afterSet.getString("Lock")),
                    "Lock lost after /setblock: " + afterSet.getString("Lock"));
            System.out.println("IBE_BLOCK_COMMAND PASS");
            helper.succeed();
        } catch (Exception error) {
            throw new RuntimeException(error);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setEnum(EnumEntryModel entry, String value) {
        for (Object v : entry.getValues()) {
            if (String.valueOf(v).equalsIgnoreCase(value)) {
                entry.setValue(v);
                return;
            }
        }
        throw new IllegalArgumentException("No enum value " + value);
    }
}
