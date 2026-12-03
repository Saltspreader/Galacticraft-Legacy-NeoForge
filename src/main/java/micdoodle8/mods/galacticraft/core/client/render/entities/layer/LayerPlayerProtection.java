/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities.layer;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerHandler;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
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
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class LayerPlayerProtection extends RenderLayer<AvatarRenderState, PlayerModel>
{
    private static final RenderType TIER_ONE = RenderTypes.entityCutout(texture("thermal_padding_1"));
    private static final RenderType TIER_TWO = RenderTypes.entityCutout(texture("thermal_padding_t2_1"));
    private static final RenderType PADDING_GLOW = RenderTypes.entityTranslucentEmissive(texture("thermal_padding_0"));
    private static final Identifier SHIELD = texture("shield");
    private static final String[] PARTS = {"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"};
    private final ModelPart padding = createShell(0.05F, 0.55F);
    private final ModelPart shield = createShell(1.5F, 1.5F);

    private LayerPlayerProtection(AvatarRenderer<AbstractClientPlayer> renderer)
    {
        super(renderer);
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(EntityRenderersEvent.AddLayers.class, event -> {
            for (var type : event.getSkins())
            {
                AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(type);
                if (renderer != null)
                {
                    renderer.addLayer(new LayerPlayerProtection(renderer));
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

        var body = GalaxyRegistry.getCelestialBodyFromDimensionID(GCCoreUtil.getDimensionID(level));
        float thermal = body == null ? 0 : body.atmosphere.thermalLevel();
        float pulse = (float) Math.sin(state.ageInTicks / 10F) * 0.5F + 0.5F;
        int high = Math.round(255 * pulse);
        int low = Math.round(51 * pulse);
        int tint = ARGB.color(Math.round(102 * pulse), thermal < 0 ? high : low,
            thermal == 0 ? high : low, thermal > 0 ? high : low);

        PlayerModel model = this.getParentModel();
        model.setupAnim(state);
        ModelPart[] bones = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
        int headTier = paddingTier(gear.getThermalPadding(0));
        int chestTier = paddingTier(gear.getThermalPadding(1));
        int legsTier = Math.max(paddingTier(gear.getThermalPadding(2)), paddingTier(gear.getThermalPadding(3)));
        int[] tiers = {headTier, chestTier, chestTier, chestTier, legsTier, legsTier};
        for (int index = 0; index < PARTS.length; index++)
        {
            if (tiers[index] != 0)
            {
                ModelPart part = this.padding.getChild(PARTS[index]);
                submitPart(part, bones[index], pose, collector, tiers[index] == 2 ? TIER_TWO : TIER_ONE,
                    light, -1, state.outlineColor);
                submitPart(part, bones[index], pose, collector, PADDING_GLOW, LightCoordsUtil.FULL_BRIGHT, tint, 0);
            }
        }

        if (gear.getShieldController() != GCPlayerHandler.GEAR_NOT_PRESENT)
        {
            float offset = (float) Math.sin(state.ageInTicks / 20F) * 0.05F;
            RenderType renderType = RenderTypes.energySwirl(SHIELD, 0, offset);
            int brightness = Math.round((1F - (float) Math.sin(state.ageInTicks / 10F)) * 23F);
            int shieldColor = ARGB.color(51, brightness, brightness / 4, brightness);
            for (int index = 0; index < PARTS.length; index++)
            {
                submitPart(this.shield.getChild(PARTS[index]), bones[index], pose, collector, renderType,
                    LightCoordsUtil.FULL_BRIGHT, shieldColor, 0);
            }
        }
    }

    private static int paddingTier(int gearId)
    {
        if (gearId >= Constants.GEAR_ID_THERMAL_PADDING_T2_HELMET && gearId <= Constants.GEAR_ID_THERMAL_PADDING_T2_BOOTS)
        {
            return 2;
        }
        return gearId >= Constants.GEAR_ID_THERMAL_PADDING_T1_HELMET && gearId <= Constants.GEAR_ID_THERMAL_PADDING_T1_BOOTS ? 1 : 0;
    }

    private static void submitPart(ModelPart part, ModelPart bone, PoseStack pose, SubmitNodeCollector collector,
        RenderType type, int light, int color, int outline)
    {
        pose.pushPose();
        bone.translateAndRotate(pose);
        collector.submitModelPart(part, pose, type, light, OverlayTexture.NO_OVERLAY, null, color, outline);
        pose.popPose();
    }

    private static ModelPart createShell(float thickness, float headThickness)
    {
        MeshDefinition mesh = new MeshDefinition();
        var root = mesh.getRoot();
        CubeDeformation shell = new CubeDeformation(thickness);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
            .addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(headThickness)), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16)
            .addBox(-4, 0, -2, 8, 12, 4, shell), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16)
            .addBox(-3, -2, -2, 4, 12, 4, shell), PartPose.ZERO);
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(32, 48)
            .addBox(-1, -2, -2, 4, 12, 4, shell), PartPose.ZERO);
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 16)
            .addBox(-2, 0, -2, 4, 12, 4, shell), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 48)
            .addBox(-2, 0, -2, 4, 12, 4, shell), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    private static Identifier texture(String name)
    {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID_PLANETS, "textures/misc/" + name + ".png");
    }
}
