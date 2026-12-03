/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class GuiSlimeling extends Screen
{
    private static final int PANEL_WIDTH = 176;
    private static final int PANEL_HEIGHT = 147;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/slimeling_panel0.png");

    private final EntitySlimeling slimeling;
    private Button stayButton;
    private Button inventoryButton;
    private EditBox nameField;

    public GuiSlimeling(EntitySlimeling slimeling)
    {
        super(Component.translatable("gui.slimeling.name"));
        this.slimeling = slimeling;
    }

    @Override
    protected void init()
    {
        int x = (this.width - PANEL_WIDTH) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;
        this.stayButton = this.addRenderableWidget(Button.builder(this.stayLabel(), button -> this.send(0, ""))
            .bounds(x + 120, y + 122, 50, 20).build());
        this.inventoryButton = this.addRenderableWidget(Button.builder(Component.translatable("container.inventory"), button -> this.send(6, ""))
            .bounds(x + 99, y + 76, 71, 19).build());
        this.nameField = new EditBox(this.font, x + 44, y + 57, 115, 12, Component.translatable("gui.slimeling.name"));
        this.nameField.setBordered(false);
        this.nameField.setMaxLength(30);
        this.nameField.setValue(this.slimeling.getSlimelingName());
        this.nameField.setResponder(name -> {
            this.slimeling.setSlimelingName(name);
            this.send(1, name);
        });
        this.addRenderableWidget(this.nameField);
        this.tick();
    }

    @Override
    public void tick()
    {
        if (this.slimeling.isRemoved())
        {
            this.onClose();
            return;
        }
        boolean owner = this.slimeling.isOwnedBy(this.minecraft.player);
        this.stayButton.active = owner;
        this.inventoryButton.active = owner;
        this.nameField.setEditable(owner);
        this.stayButton.setMessage(this.stayLabel());
    }

    private Component stayLabel()
    {
        return Component.translatable(this.slimeling.isInSittingPose() ? "gui.slimeling.button.follow" : "gui.slimeling.button.sit");
    }

    private void send(int operation, String value)
    {
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_UPDATE_SLIMELING_DATA,
            GCCoreUtil.getDimensionID(this.slimeling.level()), new Object[]{this.slimeling.getId(), operation, value}));
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int x = (this.width - PANEL_WIDTH) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;
        this.extractStat(graphics, "gui.slimeling.name", "", x + 10, y + 59);
        this.extractStat(graphics, "gui.slimeling.owner", this.slimeling.getOwnerUsername(), x + 10, y + 72);
        this.extractStat(graphics, "gui.slimeling.kills", this.slimeling.getKillCount(), x + 10, y + 85);
        this.extractStat(graphics, "gui.slimeling.scale", Math.round(this.slimeling.getSlimelingAge() * 1000.0F / this.slimeling.MAX_AGE) / 10.0F + "%", x + 10, y + 98);
        this.extractStat(graphics, "gui.slimeling.damage", Math.round(this.slimeling.getDamage() * 100) / 100.0F, x + 10, y + 111);
        Component status = Component.translatable(this.slimeling.isInSittingPose() ? "gui.slimeling.sitting" : "gui.slimeling.following");
        graphics.centeredText(this.font, status, x + 145, y + 110, TEXT_COLOR);
        Component food = Component.translatable("gui.slimeling.food").append(": ");
        graphics.text(this.font, food, x + 10, y + 124, TEXT_COLOR, false);
        ItemStack stack = new ItemStack(this.slimeling.getFavoriteFood());
        int foodX = x + 10 + this.font.width(food);
        graphics.item(stack, foodX, y + 121);
        if (mouseX >= foodX && mouseX < foodX + 16 && mouseY >= y + 121 && mouseY < y + 137)
        {
            graphics.setTooltipForNextFrame(this.font, stack, mouseX, mouseY);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        int x = (this.width - PANEL_WIDTH) / 2;
        int y = (this.height - PANEL_HEIGHT) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0F, 0F, PANEL_WIDTH, PANEL_HEIGHT, 256, 256);
        extractPreview(graphics, this.font, this.slimeling, TEXTURE, x, y, mouseX, mouseY);
    }

    private void extractStat(GuiGraphicsExtractor graphics, String label, Object value, int x, int y)
    {
        graphics.text(this.font, Component.translatable(label).append(": ").append(String.valueOf(value)), x, y, TEXT_COLOR, false);
    }

    static void extractPreview(GuiGraphicsExtractor graphics, Font font, EntitySlimeling slimeling,
        Identifier texture, int x, int y, int mouseX, int mouseY)
    {
        InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x + 32, y + 4, x + 130, y + 53, 35, 0,
            mouseX, mouseY, slimeling);
        float[] channels = {slimeling.getColorRed(), slimeling.getColorGreen(), slimeling.getColorBlue()};
        int[] colors = {0xFFFF0000, 0xFF008000, 0xFF0000FF};
        for (int channel = 0; channel < channels.length; channel++)
        {
            int rowY = y + 9 + channel * 13;
            graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x + 161, rowY, 176F + channel * 9, 0F, 9, 9, 256, 256);
            String value = Math.round(channels[channel] * 1000) / 10.0F + "%";
            graphics.text(font, value, x + 158 - font.width(value), rowY + 1, colors[channel], false);
        }
    }
}
