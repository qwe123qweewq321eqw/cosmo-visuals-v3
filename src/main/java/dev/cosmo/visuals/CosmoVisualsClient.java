package dev.cosmo.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cosmo.visuals.core.CombatTracker;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.gui.ClickGui;
import dev.cosmo.visuals.gui.HudRenderer;
import dev.cosmo.visuals.module.ClientModules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;

public class CosmoVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "cosmovisuals";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        KeyMapping.Category category = KeyMapping.Category.register(id("main"));
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cosmovisuals.menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));
        ClientModules.Zoom.key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.cosmovisuals.zoom", InputConstants.Type.KEYSYM, InputConstants.KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                client.gui.setScreen(new ClickGui(client.gui.screen()));
            }
            ModuleManager.tick(client);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide()) {
                CombatTracker.onAttack(entity);
            }
            return InteractionResult.PASS;
        });

        HudRenderer.register();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            ClientModules.Zoom.restoreIfActive();
            ModuleManager.save();
        });
    }
}
