/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.client.gui;
import java.util.function.BooleanSupplier;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntitySlimeling;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class GuiSlimelingFeed extends Screen
{
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(GalacticraftPlanets.ASSET_PREFIX, "textures/gui/slimeling_panel1.png");
    private final EntitySlimeling slimeling;
    private Button grow;
    private Button breed;
    private Button strengthen;
    private Button heal;

    public GuiSlimelingFeed(EntitySlimeling slimeling)
    {
        super(Component.translatable("gui.slimeling.food"));
        this.slimeling = slimeling;
    }

    @Override
    protected void init()
    {
        int x = this.width / 2 - 65;
        int y = (this.height - 51) / 2 - 15;
        this.grow = this.addAction(x, y, "grow", 2, () -> this.slimeling.getAgeScale() < 1.0F);
        this.breed = this.addAction(x + 66, y, "breed", 3, () -> !this.slimeling.isInLove() && !this.slimeling.isChild());
        this.strengthen = this.addAction(x, y + 22, "strengthen", 4, () -> this.slimeling.getAttackDamage() < 1.0F);
        this.heal = this.addAction(x + 66, y + 22, "heal", 5, () -> this.slimeling.getHealth() < this.slimeling.getMaxHealth());
    }

    private Button addAction(int x, int y, String name, int operation, BooleanSupplier available)
    {
        Button button = Button.builder(Component.translatable("gui.message." + name + ".name"), pressed -> {
            GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_UPDATE_SLIMELING_DATA,
                GCCoreUtil.getDimensionID(this.slimeling.level()), new Object[]{this.slimeling.getId(), operation, ""}));
            this.onClose();
        }).bounds(x, y, 64, 20).build();
        button.active = this.slimeling.isOwnedBy(this.minecraft.player) && available.getAsBoolean();
        return this.addRenderableWidget(button);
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
        this.grow.active = owner && this.slimeling.getAgeScale() < 1.0F;
        this.breed.active = owner && !this.slimeling.isInLove() && !this.slimeling.isChild();
        this.strengthen.active = owner && this.slimeling.getAttackDamage() < 1.0F;
        this.heal.active = owner && this.slimeling.getHealth() < this.slimeling.getMaxHealth();
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, (this.width - 138) / 2,
            (this.height - 51) / 2 - 20, 0F, 0F, 138, 51, 256, 256);
    }
}
