/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities.layer;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class LayerOxygenEquipment extends RenderLayer<AvatarRenderState, PlayerModel>
{
    private static final RenderType GEAR_TEXTURE = texture("player");
    private static final RenderType MASK_TEXTURE = texture("oxygen");
    private final ModelPart mask;
    private final ModelPart hoses;
    private final ModelPart parachute;
    private final ModelPart[] tanks;

    private LayerOxygenEquipment(AvatarRenderer<AbstractClientPlayer> renderer)
    {
        super(renderer);
        MeshDefinition maskMesh = new MeshDefinition();
        maskMesh.getRoot().addOrReplaceChild("mask", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-8, -16, -8, 16, 16, 16, new CubeDeformation(1)), PartPose.ZERO);
        this.mask = LayerDefinition.create(maskMesh, 128, 64).bakeRoot();

        MeshDefinition gearMesh = new MeshDefinition();
        var gear = gearMesh.getRoot();
        for (int index = 0; index < 3; index++)
        {
            gear.addOrReplaceChild("tank" + index, CubeListBuilder.create().texOffs(4 + index * 12, 0)
                .addBox(-1.5F, 0, -1.5F, 3, 7, 3), PartPose.ZERO);
        }
        CubeListBuilder tubes = CubeListBuilder.create().texOffs(0, 0);
        for (int side : new int[] {-1, 1})
        {
            for (int segment = 0; segment < 7; segment++)
            {
                float y = 3 - segment;
                float z = segment == 6 ? 4.8F : segment == 0 || segment == 5 ? 5.8F : 6.8F;
                tubes.addBox(side * 2.8F - 0.5F, y - 0.5F, z - 0.5F, 1, 1, 1);
            }
        }
        gear.addOrReplaceChild("hoses", tubes, PartPose.ZERO);
        ModelPart gearRoot = LayerDefinition.create(gearMesh, 128, 64).bakeRoot();
        this.hoses = gearRoot.getChild("hoses");
        this.tanks = new ModelPart[] {gearRoot.getChild("tank0"), gearRoot.getChild("tank1"), gearRoot.getChild("tank2")};
        this.parachute = createParachute();
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.AddLayers.class, event -> {
            for (var type : event.getSkins())
            {
                AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(type);
                if (renderer != null)
                {
                    renderer.addLayer(new LayerOxygenEquipment(renderer));
                }
            }
        });
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch)
    {
        var level = Minecraft.getInstance().level;
        if (state.isInvisible || level == null || !(level.getEntity(state.id) instanceof AbstractClientPlayer player))
        {
            return;
        }

        var gear = ClientProxyCore.getClientGearData(player);
        if (gear == null)
        {
            return;
        }

        PlayerModel model = this.getParentModel();
        model.setupAnim(state);
        if (gear.getMask() != GCPlayerHandler.GEAR_NOT_PRESENT)
        {
            pose.pushPose();
            model.head.translateAndRotate(pose);
            pose.scale(0.525F, 0.525F, 0.525F);
            submitPart(this.mask, pose, collector, MASK_TEXTURE, light, state.outlineColor);
            pose.popPose();
        }

        pose.pushPose();
        model.body.translateAndRotate(pose);
        this.submitTank(gear.getLeftTank(), 0.175F, pose, collector, light, state.outlineColor);
        this.submitTank(gear.getRightTank(), -0.175F, pose, collector, light, state.outlineColor);
        if (gear.getGear() == Constants.GEAR_ID_OXYGEN_GEAR && !state.isCrouching)
        {
            pose.translate(0, 0.11F, 0);
            submitPart(this.hoses, pose, collector, GEAR_TEXTURE, light, state.outlineColor);
        }
        pose.popPose();

        if (gear.getParachute() != null)
        {
            submitPart(this.parachute, pose, collector, RenderTypes.entityCutout(gear.getParachute()), light, state.outlineColor);
        }
    }

    private void submitTank(int id, float x, PoseStack pose, SubmitNodeCollector collector, int light, int outline)
    {
        int tank = switch (id) {
            case Constants.GEAR_ID_OXYGEN_TANK_LIGHT -> 0;
            case Constants.GEAR_ID_OXYGEN_TANK_MEDIUM -> 1;
            case Constants.GEAR_ID_OXYGEN_TANK_HEAVY, Constants.GEAR_ID_OXYGEN_TANK_INFINITE -> 2;
            default -> -1;
        };
        if (tank >= 0)
        {
            pose.pushPose();
            pose.translate(x, 0.23F, 0.23F);
            submitPart(this.tanks[tank], pose, collector, GEAR_TEXTURE, light, outline);
            pose.popPose();
        }
    }

    private static void submitPart(ModelPart part, PoseStack pose, SubmitNodeCollector collector, RenderType texture, int light, int outline)
    {
        collector.submitModelPart(part, pose, texture, light, OverlayTexture.NO_OVERLAY, null, -1, outline);
    }

    private static RenderType texture(String file)
    {
        return RenderTypes.entityCutout(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/model/" + file + ".png"));
    }

    private static ModelPart createParachute()
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        float wingPitch = (float) Math.toRadians(30);
        root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -45, -20, 10, 2, 40),
            PartPose.offsetAndRotation(15, 4, 0, 0, 0, wingPitch));
        root.addOrReplaceChild("canopy", CubeListBuilder.create().texOffs(0, 42).addBox(-20, -45, -20, 40, 2, 40), PartPose.ZERO);
        root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 0).addBox(-20, -45, -20, 10, 2, 40),
            PartPose.offsetAndRotation(11, -11, 0, 0, 0, -wingPitch));
        float cordPitch = (float) Math.toRadians(23);
        float cordRoll = (float) Math.toRadians(155);
        for (int side : new int[] {-1, 1})
        {
            for (int depth : new int[] {-1, 1})
            {
                root.addOrReplaceChild("cord_" + side + "_" + depth,
                    CubeListBuilder.create().texOffs(100, 0).addBox(-0.5F, 0, -0.5F, 1, 40, 1),
                    PartPose.offsetAndRotation(side * 9, -7, 2, depth * cordPitch, 0, -side * cordRoll));
            }
        }
        return LayerDefinition.create(mesh, 256, 256).bakeRoot();
    }
}
