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
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import java.util.List;

import static com.github.franckyi.guapi.api.GuapiHelper.text;

public final class CommandGameTests {
    private CommandGameTests() {
    }

    private static net.minecraft.network.chat.MutableComponent guiText(String str) {
        var formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(str, 0, List.of());
        return formatter.getText();
    }

    @SuppressWarnings("unchecked")
    static void register(RegisterGameTestsEvent event, net.minecraft.core.Holder<TestEnvironmentDefinition<?>> environment) {
        var entityId = Identifier.parse("ibeeditor_smoketest:entity_editor_summon_command");
        var entityData = new TestData<>(environment, Identifier.parse("ibeeditor_smoketest:empty"), 100, 0, true);
        event.registerTest(entityId, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, entityId), entityData) {
            @Override
            public void run(GameTestHelper helper) {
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
                    var server = level.getServer();
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), cmd);

                    List<net.minecraft.world.entity.npc.villager.Villager> villagers = level.getEntitiesOfClass(
                            net.minecraft.world.entity.npc.villager.Villager.class, new AABB(pos).inflate(3));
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
        });

        var blockId = Identifier.parse("ibeeditor_smoketest:block_editor_setblock_command");
        var blockData = new TestData<>(environment, Identifier.parse("ibeeditor_smoketest:empty"), 100, 0, true);
        event.registerTest(blockId, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, blockId), blockData) {
            @Override
            public void run(GameTestHelper helper) {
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
                    var server = level.getServer();
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), dataCmd);
                    CompoundTag afterMerge = level.getBlockEntity(pos).saveWithFullMetadata(registries);
                    helper.assertTrue("Мой сундук".equals(EditorData.readText(afterMerge.get("CustomName"), registries).getString()),
                            "CustomName not applied by /data merge command: " + afterMerge.get("CustomName"));
                    var lockTag = afterMerge.getCompoundOrEmpty("lock");
                    var lockComponents = lockTag.getCompoundOrEmpty("components");
                    helper.assertTrue(!lockComponents.isEmpty()
                                    && "secret-code".equals(EditorData.readText(lockComponents.get("minecraft:custom_name"), registries).getString()),
                            "Lock not applied by /data merge command: " + lockTag);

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
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER), setblockCmd);

                    BlockState newState = level.getBlockState(pos);
                    helper.assertTrue(newState.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.EAST,
                            "facing not applied: " + newState);
                    CompoundTag afterSet = level.getBlockEntity(pos).saveWithFullMetadata(registries);
                    helper.assertTrue("Мой сундук".equals(EditorData.readText(afterSet.get("CustomName"), registries).getString()),
                            "CustomName lost after /setblock: " + afterSet.get("CustomName"));
                    var lockTag2 = afterSet.getCompoundOrEmpty("lock");
                    var lockComponents2 = lockTag2.getCompoundOrEmpty("components");
                    helper.assertTrue(!lockComponents2.isEmpty()
                                    && "secret-code".equals(EditorData.readText(lockComponents2.get("minecraft:custom_name"), registries).getString()),
                            "Lock lost after /setblock: " + lockTag2);
                    System.out.println("IBE_BLOCK_COMMAND PASS");
                    helper.succeed();
                } catch (Exception error) {
                    throw new RuntimeException(error);
                }
            }
        });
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
