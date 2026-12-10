package com.github.franckyi.ibeeditor.smoke;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.ibeeditor.client.*;
import com.github.franckyi.ibeeditor.client.context.ItemEditorContext;
import com.github.franckyi.ibeeditor.client.logic.ClientEditorRequestLogic;
import com.github.franckyi.ibeeditor.client.screen.model.ItemEditorModel;
import com.github.franckyi.ibeeditor.client.screen.mvc.StandardEditorMVC;
import com.github.franckyi.ibeeditor.common.EditorType;
import com.github.franckyi.ibeeditor.common.network.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.nio.file.Files;
import java.nio.file.Path;

import static com.github.franckyi.guapi.api.GuapiHelper.*;

public class FabricClientSmoke implements ClientModInitializer {
    private int ticks, phase, wait, category;
    private ItemEditorContext context;
    private ItemEditorModel model;
    private net.minecraft.core.BlockPos blockPos;
    private volatile int entityId;
    private int selector;
    private final Path results = Path.of("smoke-results.txt");

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static Component guiText(String str) {
        var formatter = new com.github.franckyi.ibeeditor.client.util.texteditor.TextEditorOutputFormatter(text().append(text("")));
        formatter.format(str, 0, java.util.List.of());
        return formatter.getText();
    }

    static class ExposedItemContext extends ItemEditorContext {
        ExposedItemContext(ItemEditorContext copy) { super(copy.getItemStack(), null, false, ignored -> {}); }
        public String commandString() { return getCommand(); }
    }

    private String getCommandProxy() {
        try {
            var c = new ExposedItemContext(context);
            return c.commandString();
        } catch (Exception e) {
            return "err: " + e;
        }
    }

    private void record(String text) {
        System.out.println("IBE_SMOKE " + text);
        try {
            Files.writeString(results, text + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void shot(String name) {
        var mc = Minecraft.getInstance();
        if (mc.screen != Guapi.getScreenHandler().getGuapiScreen()) throw new IllegalStateException("Editor closed unexpectedly: " + name);
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), 1, ignored -> {});
        record("Rendered " + name);
    }

    private void tick(Minecraft mc) {
        try {
            if (++ticks > 12000) throw new IllegalStateException("Client smoke test timed out at phase " + phase);
            if (wait > 0) { wait--; return; }
            switch (phase) {
                case 0 -> {
                    if (mc.getOverlay() != null || ticks < 60) return;
                    record("Client loaded");
                    mc.options.pauseOnLostFocus = false;
                    phase = 1;
                    mc.createWorldOpenFlows().createFreshLevel("ibe-smoke-" + System.currentTimeMillis(),
                        new LevelSettings("IBE smoke test", GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT),
                        new WorldOptions(1L, false, false),
                        registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                        new TitleScreen());
                }
                case 1 -> {
                    if (mc.player == null || mc.getSingleplayerServer() == null || mc.screen != null) return;
                    if (!ClientContext.isModInstalledOnServer()) return;
                    record("Integrated server handshake succeeded");
                    mc.getSingleplayerServer().execute(() -> {
                        ServerPlayer player = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                        var stack = new ItemStack(Items.DIAMOND_SWORD);
                        stack.set(DataComponents.CUSTOM_NAME, Component.literal("IBE 1.21.1 fabric test"));
                        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
                        player.inventoryMenu.broadcastChanges();
                    });
                    phase++; wait = 40;
                }
                case 2 -> {
                    if (!ClientEditorRequestLogic.requestMainHandItemEditor(EditorType.STANDARD)) throw new IllegalStateException("Test item not synchronized");
                    phase++; wait = 40;
                }
                case 3 -> {
                    shot("01-network-item-editor");
                    Guapi.getScreenHandler().hideScene();
                    var stack = mc.player.getMainHandItem().copy();
                    var response = new MainHandItemEditorPacket.Response(new MainHandItemEditorPacket.Request(EditorType.STANDARD), true, stack);
                    context = new ItemEditorContext(stack, null, true, ctx -> NetworkManager.sendToServer(NetworkManager.MAIN_HAND_ITEM_EDITOR_UPDATE, new MainHandItemEditorPacket.Update(response, ctx.getItemStack())));
                    model = new ItemEditorModel(context);
                    Guapi.getScreenHandler().showScene(scene(mvc(StandardEditorMVC.INSTANCE, model), true, true));
                    phase++; wait = 30;
                }
                case 4 -> {
                    if (category < model.getCategories().size()) {
                        model.setSelectedCategory(model.getCategories().get(category++));
                        phase = 5; wait = 15;
                    } else { phase = 6; }
                }
                case 5 -> { shot("02-category-" + category); phase = 4; }
                case 6 -> { Guapi.getScreenHandler().hideScene(); ModScreenHandler.openEditor(EditorType.NBT, context); phase++; wait = 30; }
                case 7 -> { shot("03-nbt-editor"); Guapi.getScreenHandler().hideScene(); ModScreenHandler.openEditor(EditorType.SNBT, context); phase++; wait = 30; }
                case 8 -> {
                    shot("04-snbt-editor"); Guapi.getScreenHandler().hideScene();
                    context.getTag().getCompoundOrEmpty("components").putInt("minecraft:damage", 123);
                    context.update(); phase++; wait = 40;
                }
                case 9 -> {
                    if (mc.player.getMainHandItem().getDamageValue() != 123) throw new IllegalStateException("Updated item did not return from the server");
                    record("Item edit sent to server and synchronized back: damage=123");
                    var stack = mc.player.getMainHandItem().copy();
                    var response = new MainHandItemEditorPacket.Response(new MainHandItemEditorPacket.Request(EditorType.STANDARD), true, stack);
                    context = new ItemEditorContext(stack, null, true, ctx -> NetworkManager.sendToServer(NetworkManager.MAIN_HAND_ITEM_EDITOR_UPDATE, new MainHandItemEditorPacket.Update(response, ctx.getItemStack())));
                    model = new ItemEditorModel(context);
                    Guapi.getScreenHandler().showScene(scene(mvc(StandardEditorMVC.INSTANCE, model), true, true));
                    phase = 91; wait = 30;
                }
                case 91 -> {
                    var display = model.getCategories().stream()
                            .filter(com.github.franckyi.ibeeditor.client.screen.model.category.item.ItemDisplayCategoryModel.class::isInstance)
                            .map(com.github.franckyi.ibeeditor.client.screen.model.category.item.ItemDisplayCategoryModel.class::cast)
                            .findFirst().orElseThrow();
                    model.setSelectedCategory(display);
                    var nameEntry = (com.github.franckyi.ibeeditor.client.screen.model.entry.TextEntryModel) display.getEntries().getFirst();
                    var italicEntry = (com.github.franckyi.ibeeditor.client.screen.model.entry.BooleanEntryModel) display.getEntries().get(1);
                    if (!italicEntry.getValue()) throw new IllegalStateException("Existing italic name must show the italic checkbox as checked");
                    nameEntry.setOnApply(null);
                    nameEntry.setValue((net.minecraft.network.chat.MutableComponent) guiText("Переименованный меч"));
                    italicEntry.setValue(false);
                    shot("02b-rename-editor");
                    Guapi.getScreenHandler().hideScene();
                    model.apply();
                    System.out.println("IBE_SMOKE tag-after-apply|" + context.getTag());
                    context.update(); phase = 92; wait = 40;
                }
                case 92 -> {
                    var name = mc.player.getMainHandItem().getHoverName().getString();
                    if (!name.equals("Переименованный меч")) throw new IllegalStateException("Rename did not reach the server: " + name);
                    var customName = mc.player.getMainHandItem().get(DataComponents.CUSTOM_NAME);
                    if (com.github.franckyi.ibeeditor.client.screen.model.category.item.ItemDisplayCategoryModel.isNameItalic(customName))
                        throw new IllegalStateException("Renamed item is still italic: " + customName);
                    record("Item renamed via standard editor, upright (italic off) and synchronized back");
                    ModScreenHandler.openVault(); phase = 10; wait = 30;
                }
                case 10 -> { shot("05-vault"); Guapi.getScreenHandler().hideScene(); ModScreenHandler.openSettingsScreen(); phase++; wait = 30; }
                case 11 -> {
                    shot("06-settings"); Guapi.getScreenHandler().hideScene();
                    blockPos = mc.player.blockPosition().offset(2, 0, 0);
                    mc.getSingleplayerServer().execute(() -> {
                        var level = mc.getSingleplayerServer().overworld();
                        level.setBlockAndUpdate(blockPos, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
                        var cow = net.minecraft.world.entity.EntityType.COW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                        cow.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ() + 2);
                        level.addFreshEntity(cow);
                        entityId = cow.getId();
                    });
                    phase++; wait = 30;
                }
                case 12 -> { NetworkManager.sendToServer(NetworkManager.BLOCK_EDITOR_REQUEST, new BlockEditorPacket.Request(EditorType.STANDARD, blockPos)); phase++; wait = 30; }
                case 13 -> {
                    shot("07-block-editor"); Guapi.getScreenHandler().hideScene();
                    var tag = mc.getSingleplayerServer().submit(() -> mc.getSingleplayerServer().overworld().getBlockEntity(blockPos).saveWithFullMetadata(mc.getSingleplayerServer().registryAccess())).join();
                    tag.put("CustomName", ClientData.writeText(Component.literal("Fabric ported chest")));
                    var state = mc.level.getBlockState(blockPos);
                    var response = new BlockEditorPacket.Response(new BlockEditorPacket.Request(EditorType.STANDARD, blockPos), true, state, tag);
                    NetworkManager.sendToServer(NetworkManager.BLOCK_EDITOR_UPDATE, new BlockEditorPacket.Update(response, state, tag));
                    phase++; wait = 30;
                }
                case 14 -> {
                    var name = mc.getSingleplayerServer().submit(() -> ((net.minecraft.world.level.block.entity.ChestBlockEntity) mc.getSingleplayerServer().overworld().getBlockEntity(blockPos)).getDisplayName().getString()).join();
                    if (!name.equals("Fabric ported chest")) throw new IllegalStateException("Chest update was not saved: " + name);
                    mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(blockPos), net.minecraft.core.Direction.UP, blockPos, false));
                    phase = 141; wait = 30;
                }
                case 141 -> {
                    if (mc.screen == null || !mc.screen.getTitle().getString().equals("Fabric ported chest")) throw new IllegalStateException("Updated chest title was not delivered");
                    Screenshot.grab(mc.gameDirectory, "07b-renamed-chest.png", mc.getMainRenderTarget(), 1, ignoredText -> {});
                    record("Block entity saved; opened chest with the updated title");
                    mc.player.closeContainer();
                    NetworkManager.sendToServer(NetworkManager.ENTITY_EDITOR_REQUEST, new EntityEditorPacket.Request(EditorType.STANDARD, entityId));
                    phase = 15; wait = 30;
                }
                case 15 -> {
                    shot("08-entity-editor"); Guapi.getScreenHandler().hideScene();
                    var tag = mc.getSingleplayerServer().submit(() -> com.github.franckyi.ibeeditor.common.EditorData.writeEntity(mc.getSingleplayerServer().overworld().getEntity(entityId))).join();
                    tag.putFloat("Health", 7);
                    tag.putBoolean("Glowing", true);
                    tag.put("CustomName", ClientData.writeText(Component.literal("Fabric ported cow")));
                    var response = new EntityEditorPacket.Response(new EntityEditorPacket.Request(EditorType.STANDARD, entityId), true, tag);
                    NetworkManager.sendToServer(NetworkManager.ENTITY_EDITOR_UPDATE, new EntityEditorPacket.Update(response, tag));
                    phase++; wait = 30;
                }
                case 16 -> {
                    var entity = mc.level.getEntity(entityId);
                    if (entity == null || !entity.getName().getString().equals("Fabric ported cow") || !entity.isCurrentlyGlowing()) throw new IllegalStateException("Entity update did not synchronize");
                    var health = mc.getSingleplayerServer().submit(() -> ((net.minecraft.world.entity.LivingEntity) mc.getSingleplayerServer().overworld().getEntity(entityId)).getHealth()).join();
                    if (health != 7) throw new IllegalStateException("Entity health was not saved");
                    record("Entity name, glowing and health saved");
                    Vault.getInstance().saveItem(ClientData.writeItem(mc.player.getMainHandItem()));
                    Vault.getInstance().saveEntity(com.github.franckyi.ibeeditor.common.EditorData.writeEntity(entity));
                    ModScreenHandler.openVault(); phase++; wait = 30;
                }
                case 17 -> { shot("09-vault-with-data"); Guapi.getScreenHandler().hideScene(); phase++; }
                case 18 -> {
                    switch (selector++) {
                        case 0 -> ModScreenHandler.openListSelectionScreen(Component.literal("Enchantments"), "", ClientCache.getSortedEnchantmentSelectionItems(mc.player.getMainHandItem()), value -> {});
                        case 1 -> ModScreenHandler.openListSelectionScreen(Component.literal("Potions"), "", ClientCache.getPotionSelectionItems(), value -> {});
                        case 2 -> ModScreenHandler.openListSelectionScreen(Component.literal("Effects"), "", ClientCache.getEffectSelectionItems(), value -> {});
                        default -> { phase = 20; return; }
                    }
                    phase = 19; wait = 30;
                }
                case 19 -> { shot("10-selection-" + selector); Guapi.getScreenHandler().hideScene(); phase = 18; }
                case 20 -> {
                    var node = textField("12");
                    node.setWidth(100);
                    node.setHeight(20);
                    var widget = new com.github.franckyi.guapi.base.theme.vanilla.delegate.VanillaTextFieldSkinDelegate<>(node);
                    widget.setFocused(true);
                    widget.moveCursorToEnd(true);
                    widget.charTyped(new net.minecraft.client.input.CharacterEvent('4'));
                    widget.charTyped(new net.minecraft.client.input.CharacterEvent('2'));
                    if (!node.getText().equals("42")) throw new IllegalStateException("Text input bridge failed: " + node.getText());
                    record("Text input bridge passed");
                    var inventory = new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.level.enabledFeatures(), false);
                    mc.setScreen(inventory);
                    if (!ClientEventHandler.onScreenEvent(inventory, org.lwjgl.glfw.GLFW.GLFW_KEY_J)) throw new IllegalStateException("Vault key failed in creative inventory");
                    phase++; wait = 30;
                }
                case 21 -> { shot("11-creative-inventory-shortcut"); Guapi.getScreenHandler().hideScene(); record("Creative inventory shortcut passed"); record("PASS"); phase++; wait = 30; }
                case 22 -> { mc.stop(); }
            }
        } catch (Throwable error) {
            error.printStackTrace();
            record("FAIL " + error);
            phase = 99;
            mc.stop();
        }
    }
}
