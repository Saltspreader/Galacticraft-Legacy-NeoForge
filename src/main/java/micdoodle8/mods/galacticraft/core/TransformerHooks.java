/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Direction;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.entities.player.EnumGravity;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.planets.venus.VenusItems;

import org.lwjgl.opengl.GL11;

import static micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore.PLAYER_Y_OFFSET;

/**
 * These methods are called from vanilla minecraft through bytecode injection done in MicdoodleCore See https://github.com/micdoodle8/MicdoodleCore
 */
public class TransformerHooks
{

    public static List<Block>                spawnListAE2_GC             = new LinkedList<>();
    public static ThreadLocal<BufferBuilder> renderBuilder               = new ThreadLocal<>();

    public static double getGravityForEntity(Entity entity)
    {
        return GCWorldProperties.entityGravity(entity);
    }

    public static double getItemGravity(ItemEntity entity)
    {
        return GCWorldProperties.itemGravity(entity.level());
    }

    public static float getArrowGravity(AbstractArrow entity)
    {
        return GCWorldProperties.arrowGravity(entity.level());
    }

    public static float getRainStrength(Level world, float partialTicks)
    {
        return world.getRainLevel(partialTicks);
    }

    /*
     * Used to supplement the hard-coded blocklist in AE2's MeteoritePlacer class
     */
    public static boolean addAE2MeteorSpawn(Object o, Block b)
    {
        if (o instanceof Collection<?>)
        {
            ((Collection<Block>) o).add(b);
            ((Collection<Block>) o).addAll(spawnListAE2_GC);
            return true;
        }
        return false;
    }

    public static float getWorldBrightness(Level world)
    {
        if (world.dimension().equals(GCDimensions.MOON))
        {
            float f1 = WorldUtil.sunAngle(world);
            float f2 = 1.0F - (Mth.cos(f1 * Constants.twoPI) * 2.0F + 0.2F);

            if (f2 < 0.0F)
            {
                f2 = 0.0F;
            }

            if (f2 > 1.0F)
            {
                f2 = 1.0F;
            }

            f2 = 1.0F - f2;
            return f2 * 0.8F;
        }

        return world.environmentAttributes().getDimensionValue(EnvironmentAttributes.SKY_LIGHT_LEVEL);
    }

    public static float getColorRed(Level world)
    {
        return (float) WorldUtil.getWorldColor(world).x;
    }

    public static float getColorGreen(Level world)
    {
        return (float) WorldUtil.getWorldColor(world).y;
    }

    public static float getColorBlue(Level world)
    {
        return (float) WorldUtil.getWorldColor(world).z;
    }

    public static Vec3 getFogColorHook(Level world)
    {
        var eye = Minecraft.getInstance().getCameraEntity();
        var position = eye == null ? Vec3.ZERO : eye.position();
        var fog = world.environmentAttributes().getValue(EnvironmentAttributes.FOG_COLOR, position);
        return new Vec3(fog.x(), fog.y(), fog.z());
    }

    public static Vec3 getSkyColorHook(Level world)
    {
        var eye = Minecraft.getInstance().getCameraEntity();
        var position = eye == null ? Vec3.ZERO : eye.position();
        var sky = world.environmentAttributes().getValue(EnvironmentAttributes.SKY_COLOR, position);
        return new Vec3(sky.x(), sky.y(), sky.z());
    }

    public static double getRenderPosY(Entity viewEntity, double regular)
    {
        if (viewEntity.getY() >= 256)
        {
            return 255.0F;
        } else
        {
            return regular + viewEntity.getEyeHeight();
        }
    }

    public static boolean shouldRenderFire(Entity entity)
    {
        if (entity.level() == null || !GCWorldProperties.isSpace(entity.level()))
        {
            return entity.isOnFire();
        }

        if (!(entity instanceof LivingEntity) && !(entity instanceof AbstractArrow))
        {
            return entity.isOnFire();
        }

        if (entity.isOnFire())
        {
            if (OxygenUtil.noAtmosphericCombustion(entity.level()))
            {
                return OxygenUtil.isAABBInBreathableAirBlock(entity.level(), entity.getBoundingBox());
            } else
            {
                return true;
            }
            // Disable fire on Galacticraft worlds with no oxygen
        }

        return false;
    }

    public static void orientCamera(float partialTicks)
    {
        Client.orientCamera(partialTicks);
    }

    private static final class Client
    {
        private static void orientCamera(float partialTicks)
        {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft == null || minecraft.player == null)
            {
                return;
            }
            LocalPlayer player = minecraft.player;
            GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);

            Entity viewEntity = minecraft.getCameraEntity();

            if (player.getVehicle() instanceof ICameraZoomEntity && minecraft.options.getCameraType().isFirstPerson())
            {
                Entity entity = player.getVehicle();
                float offset = ((ICameraZoomEntity) entity).getRotateOffset();
                if (offset > -10F)
                {
                    offset += PLAYER_Y_OFFSET;
                    GL11.glTranslatef(0, -offset, 0);
                    float anglePitch = entity.xRotO + (entity.getXRot() - entity.xRotO) * partialTicks;
                    float angleYaw = entity.yRotO + (entity.getYRot() - entity.yRotO) * partialTicks;
                    GL11.glRotatef(-anglePitch, 0.0F, 0.0F, 1.0F);
                    GL11.glRotatef(angleYaw, 0.0F, 1.0F, 0.0F);

                    GL11.glTranslatef(0, offset, 0);
                }
            }

            if (viewEntity instanceof LivingEntity && GCOrbit.isZeroGravity(viewEntity.level()) && !((LivingEntity) viewEntity).isSleeping())
            {
                float pitch = viewEntity.xRotO + (viewEntity.getXRot() - viewEntity.xRotO) * partialTicks;
                float yaw = viewEntity.yRotO + (viewEntity.getYRot() - viewEntity.yRotO) * partialTicks + 180.0F;
                float eyeHeightChange = viewEntity.getBbWidth() / 2.0F;

                GL11.glRotatef(-yaw, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(-pitch, 1.0F, 0.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.0F, 0.1F);

                EnumGravity gDir = stats.getGdir();
                GL11.glRotatef(180.0F * gDir.getThetaX(), 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(180.0F * gDir.getThetaZ(), 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(pitch * gDir.getPitchGravityX(), 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(pitch * gDir.getPitchGravityY(), 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(yaw * gDir.getYawGravityX(), 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(yaw * gDir.getYawGravityY(), 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(yaw * gDir.getYawGravityZ(), 0.0F, 0.0F, 1.0F);

                GL11.glTranslatef(eyeHeightChange * gDir.getEyeVecX(), eyeHeightChange * gDir.getEyeVecY(), eyeHeightChange * gDir.getEyeVecZ());

                if (stats.getGravityTurnRate() < 1.0F)
                {
                    GL11.glRotatef(90.0F * (stats.getGravityTurnRatePrev() + (stats.getGravityTurnRate() - stats.getGravityTurnRatePrev()) * partialTicks), stats.getGravityTurnVecX(), stats.getGravityTurnVecY(), stats.getGravityTurnVecZ());
                }
            }
        }
    }

    public static void renderFootprints(float partialTicks)
    {
        NeoForge.EVENT_BUS.post(new ClientProxyCore.EventSpecialRender(partialTicks));
    }

    public static double getCameraZoom(double previous)
    {
        if (ConfigManagerCore.disableVehicleCameraChanges)
        {
            return previous;
        }

        Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
        if (cameraEntity instanceof Player player && player.getVehicle() instanceof ICameraZoomEntity vehicle)
        {
            return vehicle.getCameraZoom();
        }

        return previous;
    }

    public static double armorDamageHook(LivingEntity entity)
    {
        if (entity instanceof Player)
        {
            GCPlayerStats stats = GCPlayerStats.get(entity);
            if (stats != null)
            {
                ItemStack shield = stats.getShieldControllerInSlot();
                if (shield != null && !shield.isEmpty() && shield.getItem() == VenusItems.basicItem && GCItemData.variant(shield) == 0)
                {
                    return 0D;
                }
            }
        }
        return 1D;
    }

    public static void setCurrentBuffer(BufferBuilder buffer)
    {
        renderBuilder.set(buffer);
    }

    public static float armorDamageHookF(LivingEntity entity)
    {
        return (float) armorDamageHook(entity);
    }

}
