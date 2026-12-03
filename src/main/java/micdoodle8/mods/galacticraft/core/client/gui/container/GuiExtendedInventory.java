/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.container;
import micdoodle8.mods.galacticraft.api.client.tabs.TabRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.client.gui.screen.InventoryTabGalacticraft;
import micdoodle8.mods.galacticraft.core.inventory.ContainerExtendedInventory;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GuiExtendedInventory extends GuiContainerGC<ContainerExtendedInventory>
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/inventory.png");
    private float previewRotation;

    public GuiExtendedInventory(ContainerExtendedInventory menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    protected void init()
    {
        super.init();
        TabRegistry.addTabs(this, InventoryTabGalacticraft.class, this::addRenderableWidget);
        this.addRenderableWidget(Button.builder(Component.literal("<"), button -> this.previewRotation -= 10F)
            .bounds(this.leftPos + 8, this.topPos + 67, 13, 14).build());
        this.addRenderableWidget(Button.builder(Component.literal(">"), button -> this.previewRotation += 10F)
            .bounds(this.leftPos + 45, this.topPos + 67, 13, 14).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, this.imageWidth, this.imageHeight, 256, 256);
        if (this.minecraft.player != null && this.minecraft.getEntityRenderDispatcher().extractEntity(this.minecraft.player, partialTick)
            instanceof LivingEntityRenderState preview)
        {
            preview.bodyRot = 180F + this.previewRotation;
            preview.yRot = 0F;
            preview.xRot = 0F;
            graphics.entity(preview, 29F, new Vector3f(0F, preview.boundingBoxHeight * 0.5F, 0F),
                new Quaternionf().rotationZ((float) Math.PI), null, x + 8, y + 6, x + 58, y + 64);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
    {
    }
}
