package com.hotbarmovil.mod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

@Mod(value = HotbarMovilMod.MODID, dist = Dist.CLIENT)
public class HotbarMovilMod {
    public static final String MODID = "hotbarmovil";

    public static final KeyMapping OPEN_EDITOR_KEY = new KeyMapping(
            "key.hotbarmovil.open_editor",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.hotbarmovil"
    );

    public HotbarMovilMod(IEventBus modEventBus) {
        HotbarConfig.load();
        modEventBus.addListener(this::registerKeys);
        modEventBus.addListener(this::registerGuiLayers);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_EDITOR_KEY);
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(MODID, "custom_hotbar"),
                (guiGraphics, deltaTracker) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (!mc.options.hideGui && mc.gameMode != null && mc.gameMode.canHurtPlayer() || (mc.player != null && !mc.player.isSpectator() && !mc.options.hideGui)) {
                        if (!(mc.screen instanceof HotbarEditorScreen)) {
                            HotbarRenderer.renderCustomHotbar(guiGraphics, deltaTracker, false);
                        }
                    }
                }
        );
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientEvents {
        // Ocultar la hotbar original de abajo
        @SubscribeEvent
        public static void onRenderVanillaHotbar(RenderGuiLayerEvent.Pre event) {
            if (event.getName().equals(VanillaGuiLayers.HOTBAR)) {
                event.setCanceled(true);
            }
        }

        // Abrir editor al presionar la tecla H
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            while (OPEN_EDITOR_KEY.consumeClick()) {
                Minecraft.getInstance().setScreen(new HotbarEditorScreen());
            }
        }

        // Agregar boton en el menu de pausa (ESC) para facil acceso
        @SubscribeEvent
        public static void onPauseScreenInit(ScreenEvent.Init.Post event) {
            if (event.getScreen() instanceof PauseScreen screen) {
                event.addListener(Button.builder(Component.literal("Mover Barra"), btn -> {
                    Minecraft.getInstance().setScreen(new HotbarEditorScreen());
                }).bounds(screen.width - 105, screen.height - 28, 95, 20).build());
            }
        }
    }
}
