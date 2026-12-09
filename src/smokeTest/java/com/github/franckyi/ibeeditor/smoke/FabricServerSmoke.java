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
import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.logic.PermissionLogic;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.github.franckyi.guapi.api.GuapiHelper.text;

public class FabricServerSmoke implements ModInitializer {
    private final Path results = Path.of("smoke-results.txt");
    private int ticks;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (!server.isDedicatedServer()) return;
            ServerTickEvents.END_SERVER_TICK.register(server1 -> tick(server1));
        });
    }

    private void tick(MinecraftServer server) {
        if (++ticks == 40) {
            server.execute(() -> {
                try {
                    runChecks(server);
                    record("PASS");
                    System.out.println("IBE_FABRIC_SERVER_SMOKE PASS");
                } catch (Throwable error) {
                    error.printStackTrace();
                    record("FAIL " + error);
                    System.out.println("IBE_FABRIC_SERVER_SMOKE FAIL");
                } finally {
                    server.halt(false);
                    Thread killer = new Thread(() -> {
                        try {
                            Thread.sleep(10000);
                        } catch (InterruptedException ignored) {
                        }
                        Runtime.getRuntime().halt(0);
                    }, "ibe-smoke-killer");
                    killer.setDaemon(true);
                    killer.start();
                }
            });
        }
    }

    private void runChecks(MinecraftServer server) throws Exception {
        var registries = server.registryAccess();
        var stack = EditorData.readItem(TagParser.parseTag("{id:'minecraft:diamond_sword',count:1,components:{'minecraft:damage':45,'minecraft:custom_data':{retained:1}}}"), registries);
        var result = EditorData.readItem(EditorData.writeItem(stack, registries), registries);
        check(result.getDamageValue() == 45 && result.has(DataComponents.CUSTOM_DATA), "Item serialization failed on dedicated server");
        int previous = CommonConfiguration.INSTANCE.getPermissionLevel();
        try {
            CommonConfiguration.INSTANCE.setPermissionLevel(2);
            check(!PermissionLogic.hasCommandPermission(false), "Non-operator was granted editing permission");
            check(PermissionLogic.hasCommandPermission(true), "Operator permission mapping failed");
        } finally {
            CommonConfiguration.INSTANCE.setPermissionLevel(previous);
        }
        record("Dedicated startup, data codecs and permission checks passed");

        var level = server.overworld();
        var tag = new CompoundTag();
        tag.putString("id", "minecraft:villager");
        tag.putFloat("Health", 20.0f);
        var entityContext = new EntityEditorContext(tag, registries, null, false, ignored -> {}) {
            public String exposedCommand() { return getCommand(); }
        };
        var entityModel = new EntityEditorModel(entityContext);
        entityModel.initalize();
        entityModel.getCategories().forEach(c -> c.initalize());
        var general = entityModel.getCategories().stream()
                .filter(EntityGeneralCategoryModel.class::isInstance)
                .map(EntityGeneralCategoryModel.class::cast).findFirst().orElseThrow();
        ((FloatEntryModel) general.getEntries().get(0)).setValue(13.5f);
        ((TextEntryModel) general.getEntries().get(1)).setValue(guiText("Боб"));
        ((BooleanEntryModel) general.getEntries().get(2)).setValue(true);
        ((BooleanEntryModel) general.getEntries().get(3)).setValue(true);
        ((BooleanEntryModel) general.getEntries().get(6)).setValue(true);
        ((IntegerEntryModel) general.getEntries().get(7)).setValue(120);
        entityModel.apply();

        BlockPos pos = level.getSharedSpawnPos().offset(8, 1, 8);
        String entityCmd = entityContext.exposedCommand().replaceFirst("~ ~ ~", pos.getX() + " " + pos.getY() + " " + pos.getZ());
        System.out.println("IBE_ENTITY_COMMAND|" + entityCmd);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(2), entityCmd);
        List<net.minecraft.world.entity.npc.Villager> villagers = level.getEntitiesOfClass(
                net.minecraft.world.entity.npc.Villager.class, new AABB(pos).inflate(3));
        check(villagers.size() == 1, "expected exactly 1 summoned villager, got " + villagers.size());
        var villager = villagers.getFirst();
        check("Боб".equals(villager.getCustomName().getString()), "custom name lost: " + villager.getCustomName().getString());
        check(villager.isCustomNameVisible(), "CustomNameVisible lost");
        check(villager.isInvulnerable(), "Invulnerable lost");
        check(villager.isCurrentlyGlowing(), "Glowing lost");
        check(villager.getHealth() == 13.5f, "Health lost: " + villager.getHealth());
        check(villager.getRemainingFireTicks() == 120, "Fire lost: " + villager.getRemainingFireTicks());
        record("/summon command from the entity editor executed and verified");

        BlockState chest = Blocks.CHEST.defaultBlockState();
        level.setBlockAndUpdate(pos, chest);
        BlockEntity be = level.getBlockEntity(pos);
        check(be != null, "chest block entity missing");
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
        check(dataCmd.startsWith("/data merge block "), "pure NBT edit must use /data merge block, got: " + dataCmd);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(2), dataCmd);
        CompoundTag afterMerge = level.getBlockEntity(pos).saveWithFullMetadata(registries);
        check("Мой сундук".equals(EditorData.readJsonText(afterMerge.get("CustomName"), registries).getString()),
                "CustomName not applied by /data merge command: " + afterMerge.get("CustomName"));
        check("secret-code".equals(afterMerge.getString("Lock")),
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
        check(setblockCmd.startsWith("/setblock "), "state edit must use /setblock, got: " + setblockCmd);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(2), setblockCmd);

        BlockState newState = level.getBlockState(pos);
        check(newState.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.EAST, "facing not applied: " + newState);
        CompoundTag afterSet = level.getBlockEntity(pos).saveWithFullMetadata(registries);
        check("Мой сундук".equals(EditorData.readJsonText(afterSet.get("CustomName"), registries).getString()),
                "CustomName lost after /setblock: " + afterSet.get("CustomName"));
        check("secret-code".equals(afterSet.getString("Lock")), "Lock lost after /setblock: " + afterSet.getString("Lock"));
        record("/data merge block and /setblock commands from the block editor executed and verified");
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

    private static MutableComponent guiText(String str) {
        var formatter = new TextEditorOutputFormatter(text().append(text("")));
        formatter.format(str, 0, List.of());
        return formatter.getText();
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private void record(String text) {
        System.out.println("IBE_SMOKE " + text);
        try {
            Files.writeString(results, text + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
