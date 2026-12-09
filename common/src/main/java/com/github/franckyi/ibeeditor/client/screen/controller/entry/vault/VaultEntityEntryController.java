package com.github.franckyi.ibeeditor.client.screen.controller.entry.vault;

import com.github.franckyi.ibeeditor.client.ModScreenHandler;
import com.github.franckyi.ibeeditor.client.context.EntityEditorContext;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.EntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultEntityEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.vault.VaultEntityEntryView;
import com.github.franckyi.ibeeditor.common.EditorType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class VaultEntityEntryController extends EntryController<VaultEntityEntryModel, VaultEntityEntryView> {
    public VaultEntityEntryController(VaultEntityEntryModel model, VaultEntityEntryView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        super.bind();
        view.getImageView().setTextureId(getEntityIconTexture());
        view.getLabel().labelProperty().bind(model.entityProperty().map(Entity::getName));
        view.getButtonBox().getChildren().remove(view.getResetButton());
        view.getOpenEditorButton().onAction(() -> openEditor(EditorType.STANDARD));
        view.getOpenNBTEditorButton().onAction(() -> openEditor(EditorType.NBT));
        view.getOpenSNBTEditorButton().onAction(() -> openEditor(EditorType.SNBT));
    }

    private void openEditor(EditorType editorType) {
        ModScreenHandler.openEditor(editorType, new EntityEditorContext(model.getData(),
                null, false, context -> model.setData(context.getTag())));
    }

    private ResourceLocation getEntityIconTexture() {
        if (model.getEntity() == null) return com.github.franckyi.ibeeditor.client.ModTextures.COMPOUND_TAG;
        var id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(model.getEntity().getType());
        String path = switch (id.getPath()) {
            case "armorer" -> "textures/entity_icon/villager/armorer.png";
            case "bat" -> "textures/entity_icon/bat.png";
            case "bee" -> "textures/entity_icon/bee/bee.png";
            case "bee_angry" -> "textures/entity_icon/bee/bee_angry.png";
            case "bee_nectar" -> "textures/entity_icon/bee/bee_nectar.png";
            case "big_sea_turtle" -> "textures/entity_icon/turtle/big_sea_turtle.png";
            case "black" -> "textures/entity_icon/cat/black.png";
            case "blaze" -> "textures/entity_icon/blaze.png";
            case "brown" -> "textures/entity_icon/llama/brown.png";
            case "brown_panda" -> "textures/entity_icon/panda/brown_panda.png";
            case "butcher" -> "textures/entity_icon/villager/butcher.png";
            case "caerbannog" -> "textures/entity_icon/rabbit/caerbannog.png";
            case "calico" -> "textures/entity_icon/cat/calico.png";
            case "cartographer" -> "textures/entity_icon/villager/cartographer.png";
            case "cave_spider" -> "textures/entity_icon/spider/cave_spider.png";
            case "chicken" -> "textures/entity_icon/chicken.png";
            case "cleric" -> "textures/entity_icon/villager/cleric.png";
            case "cod" -> "textures/entity_icon/fish/cod.png";
            case "cow" -> "textures/entity_icon/cow/cow.png";
            case "creamy" -> "textures/entity_icon/llama/creamy.png";
            case "creeper" -> "textures/entity_icon/creeper/creeper.png";
            case "dolphin" -> "textures/entity_icon/dolphin.png";
            case "donkey" -> "textures/entity_icon/horse/donkey.png";
            case "dragon" -> "textures/entity_icon/enderdragon/dragon.png";
            case "drowned" -> "textures/entity_icon/zombie/drowned.png";
            case "enderman" -> "textures/entity_icon/enderman/enderman.png";
            case "endermite" -> "textures/entity_icon/endermite.png";
            case "evoker" -> "textures/entity_icon/illager/evoker.png";
            case "farmer" -> "textures/entity_icon/villager/farmer.png";
            case "fisherman" -> "textures/entity_icon/villager/fisherman.png";
            case "fletcher" -> "textures/entity_icon/villager/fletcher.png";
            case "fox" -> "textures/entity_icon/fox/fox.png";
            case "fox_sleep" -> "textures/entity_icon/fox/fox_sleep.png";
            case "ghast" -> "textures/entity_icon/ghast/ghast.png";
            case "gold" -> "textures/entity_icon/rabbit/gold.png";
            case "gray" -> "textures/entity_icon/llama/gray.png";
            case "guardian" -> "textures/entity_icon/guardian.png";
            case "guardian_elder" -> "textures/entity_icon/guardian_elder.png";
            case "hoglin" -> "textures/entity_icon/hoglin/hoglin.png";
            case "horse_black" -> "textures/entity_icon/horse/horse_black.png";
            case "horse_brown" -> "textures/entity_icon/horse/horse_brown.png";
            case "horse_chestnut" -> "textures/entity_icon/horse/horse_chestnut.png";
            case "horse_cream" -> "textures/entity_icon/horse/horse_cream.png";
            case "horse_creamy" -> "textures/entity_icon/horse/horse_creamy.png";
            case "horse_darkbrown" -> "textures/entity_icon/horse/horse_darkbrown.png";
            case "horse_gray" -> "textures/entity_icon/horse/horse_gray.png";
            case "horse_skeleton" -> "textures/entity_icon/horse/horse_skeleton.png";
            case "horse_white" -> "textures/entity_icon/horse/horse_white.png";
            case "horse_zombie" -> "textures/entity_icon/horse/horse_zombie.png";
            case "husk" -> "textures/entity_icon/zombie/husk.png";
            case "illusionist" -> "textures/entity_icon/illager/illusionist.png";
            case "iron_golem" -> "textures/entity_icon/iron_golem/iron_golem.png";
            case "jelly" -> "textures/entity_icon/cat/jelly.png";
            case "leatherworker" -> "textures/entity_icon/villager/leatherworker.png";
            case "librarian" -> "textures/entity_icon/villager/librarian.png";
            case "magmacube" -> "textures/entity_icon/slime/magmacube.png";
            case "mason" -> "textures/entity_icon/villager/mason.png";
            case "mooshroom" -> "textures/entity_icon/cow/mooshroom.png";
            case "mule" -> "textures/entity_icon/horse/mule.png";
            case "nitwit" -> "textures/entity_icon/villager/nitwit.png";
            case "ocelot" -> "textures/entity_icon/cat/ocelot.png";
            case "panda" -> "textures/entity_icon/panda/panda.png";
            case "parrot_blue" -> "textures/entity_icon/parrot/parrot_blue.png";
            case "parrot_green" -> "textures/entity_icon/parrot/parrot_green.png";
            case "parrot_grey" -> "textures/entity_icon/parrot/parrot_grey.png";
            case "parrot_red_blue" -> "textures/entity_icon/parrot/parrot_red_blue.png";
            case "parrot_yellow_blue" -> "textures/entity_icon/parrot/parrot_yellow_blue.png";
            case "persian" -> "textures/entity_icon/cat/persian.png";
            case "phantom" -> "textures/entity_icon/phantom.png";
            case "pig" -> "textures/entity_icon/pig/pig.png";
            case "piglin" -> "textures/entity_icon/piglin/piglin.png";
            case "piglin_brute" -> "textures/entity_icon/piglin/piglin_brute.png";
            case "pillager" -> "textures/entity_icon/illager/pillager.png";
            case "polarbear" -> "textures/entity_icon/bear/polarbear.png";
            case "priest" -> "textures/entity_icon/villager/priest.png";
            case "pufferfish" -> "textures/entity_icon/fish/pufferfish.png";
            case "ragdoll" -> "textures/entity_icon/cat/ragdoll.png";
            case "ravager" -> "textures/entity_icon/illager/ravager.png";
            case "red" -> "textures/entity_icon/cat/red.png";
            case "red_mooshroom" -> "textures/entity_icon/cow/red_mooshroom.png";
            case "salmon" -> "textures/entity_icon/fish/salmon.png";
            case "salt" -> "textures/entity_icon/rabbit/salt.png";
            case "sheep" -> "textures/entity_icon/sheep/sheep.png";
            case "shepherd" -> "textures/entity_icon/villager/shepherd.png";
            case "shulker" -> "textures/entity_icon/shulker/shulker.png";
            case "siamese" -> "textures/entity_icon/cat/siamese.png";
            case "silverfish" -> "textures/entity_icon/silverfish.png";
            case "skeleton" -> "textures/entity_icon/skeleton/skeleton.png";
            case "slime" -> "textures/entity_icon/slime/slime.png";
            case "smith" -> "textures/entity_icon/villager/smith.png";
            case "snow_fox" -> "textures/entity_icon/fox/snow_fox.png";
            case "snow_fox_sleep" -> "textures/entity_icon/fox/snow_fox_sleep.png";
            case "snowman" -> "textures/entity_icon/snowman.png";
            case "spider" -> "textures/entity_icon/spider/spider.png";
            case "squid" -> "textures/entity_icon/squid.png";
            case "stray" -> "textures/entity_icon/skeleton/stray.png";
            case "strider" -> "textures/entity_icon/strider/strider.png";
            case "strider_cold" -> "textures/entity_icon/strider/strider_cold.png";
            case "tabby" -> "textures/entity_icon/cat/tabby.png";
            case "toast" -> "textures/entity_icon/rabbit/toast.png";
            case "toolsmith" -> "textures/entity_icon/villager/toolsmith.png";
            case "tropical_a" -> "textures/entity_icon/fish/tropical_a.png";
            case "tuxedo" -> "textures/entity_icon/cat/tuxedo.png";
            case "unknown" -> "textures/entity_icon/unknown.png";
            case "vex" -> "textures/entity_icon/illager/vex.png";
            case "villager" -> "textures/entity_icon/villager/villager.png";
            case "vindicator" -> "textures/entity_icon/illager/vindicator.png";
            case "wandering_trader" -> "textures/entity_icon/wandering_trader.png";
            case "weaponsmith" -> "textures/entity_icon/villager/weaponsmith.png";
            case "white" -> "textures/entity_icon/cat/white.png";
            case "white_splotched" -> "textures/entity_icon/rabbit/white_splotched.png";
            case "witch" -> "textures/entity_icon/witch.png";
            case "wither" -> "textures/entity_icon/wither/wither.png";
            case "wither_invulnerable" -> "textures/entity_icon/wither/wither_invulnerable.png";
            case "wither_skeleton" -> "textures/entity_icon/skeleton/wither_skeleton.png";
            case "wolf" -> "textures/entity_icon/wolf/wolf.png";
            case "wolf_angry" -> "textures/entity_icon/wolf/wolf_angry.png";
            case "wolf_tame" -> "textures/entity_icon/wolf/wolf_tame.png";
            case "zoglin" -> "textures/entity_icon/hoglin/zoglin.png";
            case "zombie" -> "textures/entity_icon/zombie/zombie.png";
            case "zombie_armorer" -> "textures/entity_icon/zombie_villager/zombie_armorer.png";
            case "zombie_butcher" -> "textures/entity_icon/zombie_villager/zombie_butcher.png";
            case "zombie_cartographer" -> "textures/entity_icon/zombie_villager/zombie_cartographer.png";
            case "zombie_cleric" -> "textures/entity_icon/zombie_villager/zombie_cleric.png";
            case "zombie_farmer" -> "textures/entity_icon/zombie_villager/zombie_farmer.png";
            case "zombie_fisherman" -> "textures/entity_icon/zombie_villager/zombie_fisherman.png";
            case "zombie_fletcher" -> "textures/entity_icon/zombie_villager/zombie_fletcher.png";
            case "zombie_leatherworker" -> "textures/entity_icon/zombie_villager/zombie_leatherworker.png";
            case "zombie_librarian" -> "textures/entity_icon/zombie_villager/zombie_librarian.png";
            case "zombie_mason" -> "textures/entity_icon/zombie_villager/zombie_mason.png";
            case "zombie_nitwit" -> "textures/entity_icon/zombie_villager/zombie_nitwit.png";
            case "zombie_pigman" -> "textures/entity_icon/zombie_pigman.png";
            case "zombie_priest" -> "textures/entity_icon/zombie_villager/zombie_priest.png";
            case "zombie_shepherd" -> "textures/entity_icon/zombie_villager/zombie_shepherd.png";
            case "zombie_smith" -> "textures/entity_icon/zombie_villager/zombie_smith.png";
            case "zombie_toolsmith" -> "textures/entity_icon/zombie_villager/zombie_toolsmith.png";
            case "zombie_villager" -> "textures/entity_icon/zombie/zombie_villager.png";
            case "zombified_piglin" -> "textures/entity_icon/piglin/zombified_piglin.png";
            default -> null;
        };
        return path == null ? com.github.franckyi.ibeeditor.client.ModTextures.COMPOUND_TAG : ResourceLocation.withDefaultNamespace(path);
    }
}
