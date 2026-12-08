package com.hotbarmovil.mod;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class HotbarRenderer {
    private static final ResourceLocation HOTBAR_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar");
    private static final ResourceLocation HOTBAR_SELECTION_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_selection");
    private static final ResourceLocation HOTBAR_OFFHAND_LEFT_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar_offhand_left");

    public static int getBoxWidth() {
        return HotbarConfig.INSTANCE.vertical ? 22 : 182;
    }

    public static int getBoxHeight() {
        return HotbarConfig.INSTANCE.vertical ? 182 : 22;
    }

    public static int getRenderX(int screenWidth) {
        int maxW = Math.max(1, screenWidth - getBoxWidth());
        return Math.round(HotbarConfig.INSTANCE.xPercent * maxW);
    }

    public static int getRenderY(int screenHeight) {
        int maxH = Math.max(1, screenHeight - getBoxHeight());
        return Math.round(HotbarConfig.INSTANCE.yPercent * maxH);
    }

    public static void renderCustomHotbar(GuiGraphics guiGraphics, DeltaTracker deltaTracker, boolean isEditorPreview) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) return;

        int screenWidth = guiGraphics.guiWidth();
        int screenHeight = guiGraphics.guiHeight();
        int baseX = getRenderX(screenWidth);
        int baseY = getRenderY(screenHeight);
        boolean vertical = HotbarConfig.INSTANCE.vertical;

        RenderSystem.enableBlend();

        if (!vertical) {
            // Modo horizontal clasico pero en cualquier posicion
            guiGraphics.blitSprite(HOTBAR_SPRITE, baseX, baseY, 182, 22);
            int selected = player.getInventory().selected;
            guiGraphics.blitSprite(HOTBAR_SELECTION_SPRITE, baseX - 1 + selected * 20, baseY - 1, 24, 23);

            // Mano secundaria (Offhand)
            ItemStack offhand = player.getOffhandItem();
            if (HotbarConfig.INSTANCE.showOffhand && (!offhand.isEmpty() || isEditorPreview)) {
                int offX = baseX - 29;
                if (offX < 2) offX = baseX + 184;
                guiGraphics.blitSprite(HOTBAR_OFFHAND_LEFT_SPRITE, offX, baseY - 1, 29, 24);
                if (!offhand.isEmpty()) {
                    renderSlotItem(mc, guiGraphics, deltaTracker, player, offhand, offX + 3, baseY + 3, 1);
                }
            }

            // Items de los 9 slots
            for (int i = 0; i < 9; i++) {
                ItemStack stack = player.getInventory().items.get(i);
                renderSlotItem(mc, guiGraphics, deltaTracker, player, stack, baseX + 3 + i * 20, baseY + 3, i + 2);
            }
        } else {
            // Modo vertical (barra lateral estilo barra de tareas)
            for (int i = 0; i < 9; i++) {
                int slotY = baseY + i * 20;
                // Dibuja cada casilla usando un recorte limpio del sprite de hotbar
                guiGraphics.blitSprite(HOTBAR_SPRITE, 182, 22, 0, 0, baseX, slotY, 21, 22);
                // Borde derecho de cierre de 1px
                guiGraphics.blitSprite(HOTBAR_SPRITE, 182, 22, 181, 0, baseX + 21, slotY, 1, 22);
            }

            int selected = player.getInventory().selected;
            guiGraphics.blitSprite(HOTBAR_SELECTION_SPRITE, baseX - 1, baseY - 1 + selected * 20, 24, 23);

            // Mano secundaria arriba o abajo de la barra vertical
            ItemStack offhand = player.getOffhandItem();
            if (HotbarConfig.INSTANCE.showOffhand && (!offhand.isEmpty() || isEditorPreview)) {
                int offY = baseY - 26;
                if (offY < 2) offY = baseY + 184;
                guiGraphics.blitSprite(HOTBAR_OFFHAND_LEFT_SPRITE, baseX, offY, 22, 24);
                if (!offhand.isEmpty()) {
                    renderSlotItem(mc, guiGraphics, deltaTracker, player, offhand, baseX + 3, offY + 4, 1);
                }
            }

            for (int i = 0; i < 9; i++) {
                ItemStack stack = player.getInventory().items.get(i);
                renderSlotItem(mc, guiGraphics, deltaTracker, player, stack, baseX + 3, baseY + 3 + i * 20, i + 2);
            }
        }

        RenderSystem.disableBlend();
    }

    private static void renderSlotItem(Minecraft mc, GuiGraphics guiGraphics, DeltaTracker deltaTracker, Player player, ItemStack stack, int x, int y, int seed) {
        if (stack.isEmpty()) return;
        float popTime = (float) stack.getPopTime() - deltaTracker.getGameTimeDeltaPartialTick(false);
        if (popTime > 0.0F) {
            float scale = 1.0F + popTime / 5.0F;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate((float) (x + 8), (float) (y + 12), 0.0F);
            guiGraphics.pose().scale(1.0F / scale, (scale + 1.0F) / 2.0F, 1.0F);
            guiGraphics.pose().translate((float) (-(x + 8)), (float) (-(y + 12)), 0.0F);
        }

        guiGraphics.renderItem(player, stack, x, y, seed);
        if (popTime > 0.0F) {
            guiGraphics.pose().popPose();
        }
        guiGraphics.renderItemDecorations(mc.font, stack, x, y);
    }
}
