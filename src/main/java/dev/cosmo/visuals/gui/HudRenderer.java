package dev.cosmo.visuals.gui;

import dev.cosmo.visuals.CosmoVisualsClient;
import dev.cosmo.visuals.core.HudCtx;
import dev.cosmo.visuals.core.ModuleManager;
import dev.cosmo.visuals.module.HudModules;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;

/** Hooks the mod into the vanilla HUD. */
public final class HudRenderer {
    private HudRenderer() {}

    public static void register() {
        // our crosshair replaces the vanilla one (the original element is never called)
        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            HudModules.Crosshair.renderElement(new HudCtx(graphics, mc, delta.getGameTimeDeltaPartialTick(false)));
        });

        // everything else is drawn right before the chat
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, CosmoVisualsClient.id("overlay"),
                (graphics, delta) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return;
                    ModuleManager.hud(new HudCtx(graphics, mc, delta.getGameTimeDeltaPartialTick(false)));
                });
    }
}
