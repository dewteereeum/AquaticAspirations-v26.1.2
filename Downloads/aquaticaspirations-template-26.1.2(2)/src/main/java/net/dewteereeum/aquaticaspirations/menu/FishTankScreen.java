package net.dewteereeum.aquaticaspirations.menu;

import net.dewteereeum.aquaticaspirations.AquaticAspirations;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class FishTankScreen extends AbstractContainerScreen<FishTankMenu> {

    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(AquaticAspirations.MODID, "textures/gui/fish_tank/fish_tank_gui.png");
    private static final Identifier ARROW_TEXTURE =
            Identifier.fromNamespaceAndPath(AquaticAspirations.MODID, "textures/gui/fish_tank/gui_progress_arrow.png");

    public FishTankScreen(FishTankMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.inventoryLabelX = 8;
        this.titleLabelX = 8;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
        renderProgressArrow(graphics, x, y);


    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y){
        if(menu.isCrafting()) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE, x + 113, y + 56 - menu.getScaledArrowProgress(), 0,
                    32 - menu.getScaledArrowProgress(), 10, menu.getScaledArrowProgress(), 10, 33);
        }
    }
}
