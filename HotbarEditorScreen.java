package com.hotbarmovil.mod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class HotbarEditorScreen extends Screen {
    private boolean dragging = false;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public HotbarEditorScreen() {
        super(Component.literal("Acomodar Barra de Inventario"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int topY = 14;

        // Boton para alternar Vertical / Horizontal
        this.addRenderableWidget(Button.builder(getOrientationLabel(), btn -> {
            HotbarConfig.INSTANCE.vertical = !HotbarConfig.INSTANCE.vertical;
            btn.setMessage(getOrientationLabel());
        }).bounds(centerX - 155, topY, 100, 20).build());

        // Botones de posicion rapida (Izquierda, Derecha, Abajo, Arriba)
        this.addRenderableWidget(Button.builder(Component.literal("Izquierda"), btn -> {
            HotbarConfig.INSTANCE.vertical = true;
            HotbarConfig.INSTANCE.xPercent = 0.01f;
            HotbarConfig.INSTANCE.yPercent = 0.50f;
            this.rebuildWidgets();
        }).bounds(centerX - 50, topY, 65, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Derecha"), btn -> {
            HotbarConfig.INSTANCE.vertical = true;
            HotbarConfig.INSTANCE.xPercent = 0.99f;
            HotbarConfig.INSTANCE.yPercent = 0.50f;
            this.rebuildWidgets();
        }).bounds(centerX + 20, topY, 65, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Abajo"), btn -> {
            HotbarConfig.INSTANCE.vertical = false;
            HotbarConfig.INSTANCE.xPercent = 0.50f;
            HotbarConfig.INSTANCE.yPercent = 1.00f;
            this.rebuildWidgets();
        }).bounds(centerX + 90, topY, 55, 20).build());

        // Boton Guardar y Cerrar
        this.addRenderableWidget(Button.builder(Component.literal("Guardar y Cerrar"), btn -> {
            HotbarConfig.save();
            this.onClose();
        }).bounds(centerX - 60, this.height - 30, 120, 20).build());
    }

    private Component getOrientationLabel() {
        return Component.literal(HotbarConfig.INSTANCE.vertical ? "Modo: Vertical" : "Modo: Horizontal");
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int bx = HotbarRenderer.getRenderX(this.width);
        int by = HotbarRenderer.getRenderY(this.height);
        int bw = HotbarRenderer.getBoxWidth();
        int bh = HotbarRenderer.getBoxHeight();

        // Resaltar area arrastrable
        guiGraphics.fill(bx - 3, by - 3, bx + bw + 3, by + bh + 3, 0x5533AAFF);
        guiGraphics.renderOutline(bx - 3, by - 3, bw + 6, bh + 6, 0xFF33AAFF);

        // Dibujar vista previa de la hotbar
        HotbarRenderer.renderCustomHotbar(guiGraphics, this.minecraft.getTimer(), true);

        guiGraphics.drawCenteredString(this.font, "Haz clic y arrastra la barra azul hacia donde quieras en la pantalla", this.width / 2, 40, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int bx = HotbarRenderer.getRenderX(this.width);
            int by = HotbarRenderer.getRenderY(this.height);
            int bw = HotbarRenderer.getBoxWidth();
            int bh = HotbarRenderer.getBoxHeight();

            if (mouseX >= bx - 6 && mouseX <= bx + bw + 6 && mouseY >= by - 6 && mouseY <= by + bh + 6) {
                this.dragging = true;
                this.dragOffsetX = (int) mouseX - bx;
                this.dragOffsetY = (int) mouseY - by;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging && button == 0) {
            int bw = HotbarRenderer.getBoxWidth();
            int bh = HotbarRenderer.getBoxHeight();
            int maxW = Math.max(1, this.width - bw);
            int maxH = Math.max(1, this.height - bh);

            int newX = Mth.clamp((int) mouseX - this.dragOffsetX, 0, maxW);
            int newY = Mth.clamp((int) mouseY - this.dragOffsetY, 0, maxH);

            HotbarConfig.INSTANCE.xPercent = (float) newX / (float) maxW;
            HotbarConfig.INSTANCE.yPercent = (float) newY / (float) maxH;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && this.dragging) {
            this.dragging = false;
            HotbarConfig.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        HotbarConfig.save();
        super.onClose();
    }
}
