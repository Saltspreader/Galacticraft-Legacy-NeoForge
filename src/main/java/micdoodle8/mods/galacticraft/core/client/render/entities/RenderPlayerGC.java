/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.render.entities;

import net.neoforged.neoforge.common.NeoForge;

import com.mojang.math.Axis;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.bus.api.EventPriority;

public final class RenderPlayerGC
{
    private RenderPlayerGC()
    {
    }

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RenderPlayerEvent.Pre.class, RenderPlayerGC::applyGalacticraftPose);
    }

    private static void applyGalacticraftPose(RenderPlayerEvent.Pre<?> event)
    {
        Minecraft minecraft = Minecraft.getInstance();
        AvatarRenderState state = event.getRenderState();
        if (minecraft.level == null || !(minecraft.level.getEntity(state.id) instanceof AbstractClientPlayer player))
        {
            return;
        }

        Entity vehicle = player.getVehicle();
        if (vehicle instanceof EntitySpaceshipBase)
        {
            state.showCape = false;
        }
        else
        {
            var cape = ClientProxyCore.capeMap.get(player.getUUID().toString().replace("-", ""));
            if (cape != null && (ConfigManagerCore.overrideCapes || state.skin.cape() == null))
            {
                PlayerSkin skin = state.skin;
                state.skin = new PlayerSkin(skin.body(), new ClientAsset.ResourceTexture(cape, cape),
                    skin.elytra(), skin.model(), skin.secure());
            }
        }

        if (player.isAlive() && player.isSleeping())
        {
            RotatePlayerEvent rotation = new RotatePlayerEvent(player);
            NeoForge.EVENT_BUS.post(rotation);
            if (rotation.vanillaOverride && Boolean.TRUE.equals(rotation.shouldRotate))
            {
                var bedDirection = state.bedOrientation;
                state.pose = Pose.STANDING;
                state.yRot = 0;
                state.bodyRot = 180;
                event.getPoseStack().translate(0, 0.3F, 0);
                if (bedDirection != null)
                {
                    event.getPoseStack().rotateDegrees(Axis.YP, 180 - bedDirection.toYRot());
                }
            }
            return;
        }

        if (vehicle instanceof ICameraZoomEntity zoom && !ConfigManagerCore.disableVehicleCameraChanges)
        {
            state.rightHandItemState.clear();
            state.leftHandItemState.clear();

            float offset = zoom.getRotateOffset();
            if (offset > -10F)
            {
                if (player == minecraft.player && minecraft.options.getCameraType().isFirstPerson())
                {
                    offset += ClientProxyCore.PLAYER_Y_OFFSET;
                }
                float partialTick = Mth.clamp(state.ageInTicks - player.tickCount, 0F, 1F);
                var pose = event.getPoseStack();
                pose.translate(0, -offset, 0);
                pose.rotateDegrees(Axis.YP, -Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot()));
                pose.rotateDegrees(Axis.ZP, Mth.lerp(partialTick, vehicle.xRotO, vehicle.getXRot()));
                pose.translate(0, offset, 0);
            }
        }
        else if (player.onGround() && player.getMainHandItem().getItem() instanceof IHoldableItem holdable
            && holdable.shouldCrouch(player))
        {
            state.isCrouching = true;
        }
    }
}
