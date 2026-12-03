/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.asteroids.client.render.tile;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.client.model.VehicleMesh;
import micdoodle8.mods.galacticraft.planets.asteroids.tile.TileEntityShortRangeTelepad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class TileEntityShortRangeTelepadRenderer
    implements BlockEntityRenderer<TileEntityShortRangeTelepad, BlockEntityRenderState>
{
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(TileEntityShortRangeTelepad blockEntity)
    {
        return blockEntity.getRenderBoundingBox();
    }

    private static final RenderType MAIN = RenderTypes.entityCutout(texture("telepad_short"));
    private static final RenderType CONNECTOR = RenderTypes.entityCutout(texture("telepad_short0"));
    private final VehicleMesh top;
    private final VehicleMesh bottom;
    private final VehicleMesh connector;

    private TileEntityShortRangeTelepadRenderer()
    {
        var resources = Minecraft.getInstance().getResourceManager();
        this.top = VehicleMesh.load(resources, "block/telepad_short", "Top");
        this.bottom = VehicleMesh.load(resources, "block/telepad_short", "Bottom");
        this.connector = VehicleMesh.load(resources, "block/telepad_short", "Connector");
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.RegisterRenderers.class, event ->
            event.registerBlockEntityRenderer(GCBlockEntities.SHORT_RANGE_TELEPAD.get(),
                context -> new TileEntityShortRangeTelepadRenderer()));
    }

    private static Identifier texture(String name)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/blocks/" + name + ".png");
    }

    @Override
    public BlockEntityRenderState createRenderState()
    {
        return new BlockEntityRenderState();
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return true;
    }

    @Override
    public void submit(BlockEntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera)
    {
        pose.pushPose();
        pose.translate(0.5F, 0, 0.5F);
        pose.scale(0.745F, 1, 0.745F);
        this.bottom.submit(pose, collector, MAIN, state.lightCoords, -1);
        pose.translate(0, -0.7F, 0);
        this.top.submit(pose, collector, MAIN, state.lightCoords, -1);
        this.connector.submit(pose, collector, CONNECTOR, state.lightCoords, -1);
        pose.popPose();
    }
}
