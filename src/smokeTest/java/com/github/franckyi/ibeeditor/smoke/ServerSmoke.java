package com.github.franckyi.ibeeditor.smoke;

import com.github.franckyi.ibeeditor.common.CommonConfiguration;
import com.github.franckyi.ibeeditor.common.EditorData;
import com.github.franckyi.ibeeditor.common.logic.PermissionLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionSet;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod(value="ibeeditor_smoketest", dist=Dist.DEDICATED_SERVER)
public class ServerSmoke {
    public ServerSmoke(IEventBus bus) { bus.addListener(this::register); }

    private void register(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(Identifier.parse("ibeeditor_smoketest:empty"), new TestEnvironmentDefinition.AllOf());
        CommandGameTests.register(event, environment);
        var id = Identifier.parse("ibeeditor_smoketest:server_round_trip");
        var data = new TestData<>(environment, Identifier.parse("ibeeditor_smoketest:empty"), 100, 0, true);
        event.registerTest(id, new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, id), data) {
            @Override public void run(GameTestHelper helper) {
                try {
                    var registries = helper.getLevel().registryAccess();
                    var stack = EditorData.readItem(TagParser.parseCompoundFully("{id:'minecraft:diamond_sword',count:1,components:{'minecraft:damage':45,'minecraft:custom_data':{retained:1}}}"), registries);
                    var result = EditorData.readItem(EditorData.writeItem(stack, registries), registries);
                    helper.assertTrue(result.getDamageValue()==45 && result.has(DataComponents.CUSTOM_DATA), "Item serialization failed on dedicated server");
                    int previous = CommonConfiguration.INSTANCE.getPermissionLevel();
                    try {
                        CommonConfiguration.INSTANCE.setPermissionLevel(2);
                        helper.assertTrue(!PermissionLogic.hasCommandPermission(PermissionSet.NO_PERMISSIONS), "Non-operator was granted editing permission");
                        helper.assertTrue(PermissionLogic.hasCommandPermission(LevelBasedPermissionSet.GAMEMASTER), "Operator permission mapping failed");
                    } finally { CommonConfiguration.INSTANCE.setPermissionLevel(previous); }
                    System.out.println("IBE_SERVER_SMOKE PASS: dedicated startup, data codecs, permission checks");
                    helper.succeed();
                } catch (Exception error) { throw new RuntimeException(error); }
            }
        });
    }
}
