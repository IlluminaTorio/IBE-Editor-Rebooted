package com.github.franckyi.ibeeditor.smoke;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.logic.PermissionLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.TagParser;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@Mod(value = "ibeeditor_smoketest", dist = Dist.DEDICATED_SERVER)
@GameTestHolder("ibeeditor_smoketest")
@PrefixGameTestTemplate(false)
public class ServerSmoke {
    public ServerSmoke(IEventBus bus) {
        bus.addListener(this::register);
    }

    private void register(RegisterGameTestsEvent event) {
        event.register(ServerSmoke.class);
        event.register(CommandGameTests.class);
    }

    @GameTest(template = "empty", setupTicks = 10)
    public static void serverRoundTrip(GameTestHelper helper) {
        try {
            var registries = helper.getLevel().registryAccess();
            var stack = EditorData.readItem(TagParser.parseTag("{id:'minecraft:diamond_sword',count:1,components:{'minecraft:damage':45,'minecraft:custom_data':{retained:1}}}"), registries);
            var result = EditorData.readItem(EditorData.writeItem(stack, registries), registries);
            helper.assertTrue(result.getDamageValue() == 45 && result.has(DataComponents.CUSTOM_DATA), "Item serialization failed on dedicated server");
            int previous = CommonConfiguration.INSTANCE.getPermissionLevel();
            try {
                CommonConfiguration.INSTANCE.setPermissionLevel(2);
                helper.assertTrue(!PermissionLogic.hasCommandPermission(false), "Non-operator was granted editing permission");
                helper.assertTrue(PermissionLogic.hasCommandPermission(true), "Operator permission mapping failed");
            } finally {
                CommonConfiguration.INSTANCE.setPermissionLevel(previous);
            }
            System.out.println("IBE_SERVER_SMOKE PASS: dedicated startup, data codecs, permission checks");
            helper.succeed();
        } catch (Exception error) {
            throw new RuntimeException(error);
        }
    }
}
