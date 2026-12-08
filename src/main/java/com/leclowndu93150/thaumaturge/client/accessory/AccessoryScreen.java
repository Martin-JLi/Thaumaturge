package com.leclowndu93150.thaumaturge.client.accessory;

import com.leclowndu93150.thaumaturge.content.accessory.AccessoryMenu;
import com.leclowndu93150.thaumaturge.content.accessory.AccessorySlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Chest-style screen: one row of accessory slots above the player inventory. */
public final class AccessoryScreen extends AbstractContainerScreen<AccessoryMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final int PANEL_COLOR = 0xFFC6C6C6;

    public AccessoryScreen(AccessoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 114 + 18);
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int xo = (this.width - this.imageWidth) / 2;
        int yo = (this.height - this.imageHeight) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, xo, yo, 0.0F, 0.0F, this.imageWidth, 18 + 17, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, xo, yo + 18 + 17, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
        // The chest texture has nine slots per row; cover the ones beyond the accessory slots.
        int firstUnused = AccessoryMenu.SLOT_X - 1 + AccessorySlot.COUNT * 18;
        graphics.fill(xo + firstUnused, yo + AccessoryMenu.SLOT_Y - 1, xo + AccessoryMenu.SLOT_X - 1 + 9 * 18, yo + AccessoryMenu.SLOT_Y + 17, PANEL_COLOR);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (this.hoveredSlot instanceof AccessoryMenu.AccessorySlotView view && !view.hasItem() && this.menu.getCarried().isEmpty()) {
            graphics.setTooltipForNextFrame(view.type().displayName(), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }
}
