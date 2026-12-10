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
    private net.minecraft.core.BlockPos summonPos;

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
                } catch (Throwable error) {
                    fail(server, error);
                }
            });
        } else if (ticks == 80) {
            server.execute(() -> {
                try {
                    verifySummonedEntity(server);
                    runBlockChecks(server);
                    record("PASS");
                    System.out.println("IBE_FABRIC_SERVER_SMOKE PASS");
                } catch (Throwable error) {
                    fail(server, error);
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

    private void fail(MinecraftServer server, Throwable error) {
        error.printStackTrace();
        record("FAIL " + error);
        System.out.println("IBE_FABRIC_SERVER_SMOKE FAIL");
        server.halt(false);
        Thread killer = new Thread(() -> {
            try { Thread.sleep(10000); } catch (InterruptedException ignored) {}
            Runtime.getRuntime().halt(0);
        }, "ibe-smoke-killer");
        killer.setDaemon(true);
        killer.start();
    }

    private void runChecks(MinecraftServer server) throws Exception {
        var registries = server.registryAccess();
        var stack = EditorData.readItem(TagParser.parseCompoundFully("{id:'minecraft:diamond_sword',count:1,components:{'minecraft:damage':45,'minecraft:custom_data':{retained:1}}}"), registries);
        var result = EditorData.readItem(EditorData.writeItem(stack, registries), registries);
        check(result.getDamageValue() == 45 && result.has(DataComponents.CUSTOM_DATA), "Item serialization failed on dedicated server");
        int previous = CommonConfiguration.INSTANCE.getPermissionLevel();
        try {
            CommonConfiguration.INSTANCE.setPermissionLevel(2);
            check(!PermissionLogic.hasCommandPermission(net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS), "Non-operator was granted editing permission");
            check(PermissionLogic.hasCommandPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER), "Operator permission mapping failed");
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

        BlockPos pos = surfacePos(level);
        summonPos = pos.immutable();
        System.out.println("IBE_SMOKE stage1 summon pos: " + summonPos);
        int cx = pos.getX() >> 4, cz = pos.getZ() >> 4;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER),
                String.format("/forceload add %d %d %d %d", cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15));
        String entityCmd = entityContext.exposedCommand().replaceFirst("~ ~ ~", pos.getX() + " " + pos.getY() + " " + pos.getZ());
        System.out.println("IBE_ENTITY_COMMAND|" + entityCmd);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER), entityCmd);
        record("/summon command from the entity editor issued (verified on a later tick)");
    }

    private void verifySummonedEntity(MinecraftServer server) {
        var level = server.overworld();
        var pos = summonPos;
        List<net.minecraft.world.entity.npc.villager.Villager> villagers = level.getEntitiesOfClass(
                net.minecraft.world.entity.npc.villager.Villager.class, new AABB(pos).inflate(3));
        if (villagers.isEmpty()) {
            var any = level.getEntities(null, new AABB(pos).inflate(256));
            System.out.println("IBE_SMOKE entities within 256: " + any.stream().map(e -> e.getType().toShortString() + "@" + e.blockPosition()).toList());
        }
        check(villagers.size() == 1, "expected exactly 1 summoned villager, got " + villagers.size());
        var villager = villagers.getFirst();
        check("Боб".equals(villager.getCustomName().getString()), "custom name lost: " + villager.getCustomName().getString());
        check(villager.isCustomNameVisible(), "CustomNameVisible lost");
        check(villager.isInvulnerable(), "Invulnerable lost");
        check(villager.isCurrentlyGlowing(), "Glowing lost");
        check(villager.getHealth() == 13.5f, "Health lost: " + villager.getHealth());
        check(villager.getRemainingFireTicks() == 120, "Fire lost: " + villager.getRemainingFireTicks());
        record("/summon command from the entity editor executed and verified");
    }

    private void runBlockChecks(MinecraftServer server) {
        var level = server.overworld();
        var registries = level.registryAccess();
        var pos = summonPos;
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
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER), dataCmd);
        CompoundTag afterMerge = level.getBlockEntity(pos).saveWithFullMetadata(registries);
        check("Мой сундук".equals(EditorData.readText(afterMerge.get("CustomName"), registries).getString()),
                "CustomName not applied by /data merge command: " + afterMerge.get("CustomName"));
        var lockTag = afterMerge.getCompoundOrEmpty("lock");
        var lockComponents = lockTag.getCompoundOrEmpty("components");
        check(!lockComponents.isEmpty() && "secret-code".equals(EditorData.readText(lockComponents.get("minecraft:custom_name"), registries).getString()),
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
        check(setblockCmd.startsWith("/setblock "), "state edit must use /setblock, got: " + setblockCmd);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withPermission(net.minecraft.server.permissions.LevelBasedPermissionSet.GAMEMASTER), setblockCmd);

        BlockState newState = level.getBlockState(pos);
        check(newState.getValue(BlockStateProperties.HORIZONTAL_FACING) == Direction.EAST, "facing not applied: " + newState);
        CompoundTag afterSet = level.getBlockEntity(pos).saveWithFullMetadata(registries);
        check("Мой сундук".equals(EditorData.readText(afterSet.get("CustomName"), registries).getString()),
                "CustomName lost after /setblock: " + afterSet.get("CustomName"));
        var lockTag2 = afterSet.getCompoundOrEmpty("lock");
        var lockComponents2 = lockTag2.getCompoundOrEmpty("components");
        check(!lockComponents2.isEmpty() && "secret-code".equals(EditorData.readText(lockComponents2.get("minecraft:custom_name"), registries).getString()),
                "Lock lost after /setblock: " + lockTag2);
        record("/data merge block and /setblock commands from the block editor executed and verified");
    }

    private static net.minecraft.core.BlockPos surfacePos(net.minecraft.server.level.ServerLevel level) {
        var base = level.getRespawnData().pos().offset(8, 0, 8);
        int x = base.getX(), z = base.getZ();
        var chunk = level.getChunk(x >> 4, z >> 4);
        int y = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x & 15, z & 15) + 1;
        if (y < -60) y = level.getRespawnData().pos().getY() + 1;
        var candidate = new net.minecraft.core.BlockPos(x, y, z);
        if (!net.minecraft.world.level.Level.isInSpawnableBounds(candidate)) {
            throw new IllegalStateException("smoke summon position out of bounds: " + candidate);
        }
        return candidate;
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
