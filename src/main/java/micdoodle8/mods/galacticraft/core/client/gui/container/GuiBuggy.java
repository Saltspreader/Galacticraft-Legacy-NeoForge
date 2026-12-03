/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import java.util.List;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.inventory.ContainerBuggy;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class GuiBuggy extends GuiContainerGC<ContainerBuggy>
{
    private final Identifier texture;

    public GuiBuggy(ContainerBuggy menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 145 + menu.getCargoModules() * 36);
        this.texture = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/buggy_" + menu.getCargoModules() * 18 + ".png");
    }

    @Override
    protected void init()
    {
        super.init();
        this.addInfoRegion(71, 6, 36, 40, List.of(GCCoreUtil.translate("gui.fuel_tank.desc.0"),
            GCCoreUtil.translate("gui.fuel_tank.desc.1")));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.leftPos, this.topPos, 0F, 0F,
            this.imageWidth, this.imageHeight, 256, 256);
        int fuel = Mth.clamp(this.menu.getFuelPercent() * 38 / 100, 0, 38);
        if (fuel > 0)
        {
            graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, this.leftPos + 72, this.topPos + 45 - fuel,
                176F, 38F - fuel, 42, fuel, 256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
        int color = 0xFF404040;
        graphics.text(this.font, this.playerInventoryTitle, 8, this.menu.getCargoModules() == 0 ? 50 : 39, color, false);
        graphics.centeredText(this.font, Component.translatable("gui.message.fuel.name").append(":"), 140, 18, color);
        int fuel = this.menu.getFuelPercent();
        int fuelColor = fuel > 80 ? 0xFF55FF55 : fuel > 40 ? 0xFFFFAA00 : 0xFFFF5555;
        graphics.centeredText(this.font, Component.literal(fuel + "% ").append(Component.translatable("gui.message.full.name")),
            140, 28, fuelColor);
    }
}
