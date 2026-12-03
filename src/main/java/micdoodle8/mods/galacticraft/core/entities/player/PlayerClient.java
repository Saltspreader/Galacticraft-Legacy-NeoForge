/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import net.minecraft.world.entity.player.Input;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.CameraType;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockBasicMoon;
import micdoodle8.mods.galacticraft.core.client.FootprintRenderer;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.event.EventWakePlayer;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.tile.TileEntityAdvanced;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.Mth;
import micdoodle8.mods.galacticraft.core.util.GCChat;

public class PlayerClient implements IPlayerClient
{

    private double downMot2;
    private LocalPlayer tickingPlayer;
    private Vec3 positionBeforeTick;
    private net.minecraft.world.level.Level levelBeforeTick;

    public void register()
    {
        NeoForge.EVENT_BUS.addListener(MovementInputUpdateEvent.class, event -> {
            Input keys = event.getInput().keyPresses;
            if (keys.shift() && event.getEntity().getVehicle() instanceof IIgnoreShift vehicle && vehicle.shouldIgnoreShiftExit())
            {
                event.getInput().keyPresses = new Input(keys.forward(), keys.backward(), keys.left(),
                    keys.right(), keys.jump(), false, keys.sprint());
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Pre.class, event -> {
            if (event.getEntity() instanceof LocalPlayer player && GCPlayerStatsClient.get(player) != null)
            {
                this.tickingPlayer = player;
                this.levelBeforeTick = player.level();
                this.positionBeforeTick = player.position();
                this.onUpdate(player);
                this.onLivingUpdatePre(player);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof LocalPlayer player && player == this.tickingPlayer)
            {
                if (player.level() == this.levelBeforeTick && GCPlayerStatsClient.get(player) != null)
                {
                    Vec3 movement = player.position().subtract(this.positionBeforeTick);
                    this.updateFeet(player, movement.x, movement.z);
                    this.onLivingUpdatePost(player);
                }
                this.tickingPlayer = null;
                this.levelBeforeTick = null;
                this.positionBeforeTick = null;
            }
        });
    }

    @Override
    public void move(LocalPlayer player, MoverType type, double x, double y, double z)
    {
        this.updateFeet(player, x, z);
    }

    @Override
    public boolean wakeUpPlayer(LocalPlayer player, boolean immediately, boolean updateWorldFlag, boolean setSpawn)
    {
        return this.wakeUpPlayer(player, immediately, updateWorldFlag, setSpawn, false);
    }

    @Override
    public void onUpdate(LocalPlayer player)
    {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        stats.setTick(stats.getTick() + 1);

        if (stats.isUsingParachute() && !player.getAbilities().flying && !player.isInWater())
        {
            player.setDeltaMovement(player.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -0.5D));
            player.setDeltaMovement(player.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, player.getDeltaMovement().x * (0.5F)));
            player.setDeltaMovement(player.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, player.getDeltaMovement().z * (0.5F)));
        }
    }

    @Override
    public boolean isEntityInsideOpaqueBlock(LocalPlayer player, boolean vanillaInside)
    {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        if (vanillaInside && stats.isInFreefall())
        {
            stats.setInFreefall(false);
            return false;
        }
        return !(player.getVehicle() instanceof EntityLanderBase) && vanillaInside;
    }

    @Override
    public void onLivingUpdatePre(LocalPlayer player)
    {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);

        if (stats.getPlatformControlled() || GCOrbit.isZeroGravity(player.level()))
        {
            stats.setInFreefallLast(stats.isInFreefall());
            stats.setInFreefall(stats.getPlatformControlled() || stats.getFreefallHandler().testFreefall(player));
            this.downMot2 = stats.getDownMotionLast();
            stats.setDownMotionLast(player.getDeltaMovement().y);
            stats.getFreefallHandler().preVanillaMotion(player);
            if (stats.getPlatformControlled())
            {
                player.setDeltaMovement(0D, stats.getPlatformVelocity(player.getY()), 0D);
            }
        }
    }

    public void cancelLimbSwing(LocalPlayer player)
    {
        player.walkAnimation.stop();
    }

    @Override
    public void onLivingUpdatePost(LocalPlayer player)
    {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        boolean ridingThirdPersonEntity = player.getVehicle() instanceof ICameraZoomEntity && ((ICameraZoomEntity) player.getVehicle()).defaultThirdPerson();

        if (stats.getPlatformControlled() || GCOrbit.isZeroGravity(player.level()))
        {
            stats.getFreefallHandler().postVanillaMotion(player);

            if (stats.isInFreefall() || ridingThirdPersonEntity)
            {
                this.cancelLimbSwing(player);
            } else
            {
                if (stats.isInFreefallLast() && this.downMot2 < -0.008D)
                {
                    stats.setLandingTicks(5 - (int) (Math.min(this.downMot2, stats.getDownMotionLast()) * 40));
                    if (stats.getLandingTicks() > stats.getMaxLandingticks())
                    {
                        if (stats.getLandingTicks() > stats.getMaxLandingticks() + 4)
                        {
                            stats.getFreefallHandler().pjumpticks = stats.getLandingTicks() - stats.getMaxLandingticks() - 5;
                        }
                        stats.setLandingTicks(stats.getMaxLandingticks());
                    }
                    float dYmax = 0.3F * stats.getLandingTicks() / stats.getMaxLandingticks();
                    float factor = 1F;
                    for (int i = 0; i <= stats.getLandingTicks(); i++)
                    {
                        stats.getLandingYOffset()[i] = dYmax * Mth.sin(i * 3.1415926F / stats.getLandingTicks()) * factor;
                        factor *= 0.97F;
                    }
                }
            }

            if (stats.getLandingTicks() > 0)
            {
                stats.setLandingTicks(stats.getLandingTicks() - 1);
                this.cancelLimbSwing(player);
            }
        } else
        {
            stats.setInFreefall(false);
            if (ridingThirdPersonEntity)
            {
                this.cancelLimbSwing(player);
            }
        }

        if (ridingThirdPersonEntity && !stats.isLastRidingCameraZoomEntity())
        {
            if (!ConfigManagerCore.disableVehicleCameraChanges)
                Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }

        if (player.getVehicle() instanceof ICameraZoomEntity)
        {
            if (!ConfigManagerCore.disableVehicleCameraChanges)
            {
                stats.setLastZoomed(true);
                TickHandlerClient.zoom(((ICameraZoomEntity) player.getVehicle()).getCameraZoom());
            }
        } else if (stats.isLastZoomed())
        {
            if (!ConfigManagerCore.disableVehicleCameraChanges)
            {
                stats.setLastZoomed(false);
                TickHandlerClient.zoom(4.0F);
            }
        }

        stats.setLastRidingCameraZoomEntity(ridingThirdPersonEntity);

        if (stats.isUsingParachute())
        {
            player.resetFallDistance();
        }

        PlayerGearData gearData = GalacticraftCore.proxy.getGearData(player);

        stats.setUsingParachute(false);

        if (gearData != null)
        {
            stats.setUsingParachute(gearData.getParachute() != null);

        }

        if (stats.isUsingParachute() && player.onGround())
        {
            stats.setUsingParachute(false);
            stats.setLastUsingParachute(false);
            CameraType[] modes = CameraType.values();
            int previousCamera = stats.getThirdPersonView();
            if (previousCamera >= 0 && previousCamera < modes.length)
            {
                Minecraft.getInstance().options.setCameraType(modes[previousCamera]);
            }
        }

        if (!stats.isLastUsingParachute() && stats.isUsingParachute())
        {
            Minecraft.getInstance().getSoundManager().play(
                new SimpleSoundInstance(GCSounds.parachute, SoundSource.PLAYERS, 0.95F + player.getRandom().nextFloat() * 0.1F,
                        1.0F, player.getRandom(), player.getX(), player.getY(), player.getZ()));
        }

        stats.setLastUsingParachute(stats.isUsingParachute());
        stats.setLastOnGround(player.onGround());
    }

    @Override
    public float getBedOrientationInDegrees(LocalPlayer player, float vanillaDegrees)
    {
        BlockPos bed = player.getSleepingPos().orElse(null);
        if (bed != null)
        {
            if (player.level().getBlockEntity(bed) instanceof TileEntityAdvanced)
            {
//                int j = player.world.getBlock(x, y, z).getBedDirection(player.world, x, y, z);
                BlockState state = player.level().getBlockState(bed);
                switch (LegacyBlockMetadata.metadata(state.getBlock(), state) - 4)
                {
                    case 0:
                        return 90.0F;
                    case 1:
                        return 270.0F;
                    case 2:
                        return 180.0F;
                    case 3:
                        return 0.0F;
                }
            } else
            {
                return vanillaDegrees;
            }
        }

        return vanillaDegrees;
    }

    private void updateFeet(LocalPlayer player, double motionX, double motionZ)
    {
        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        double motionSqrd = motionX * motionX + motionZ * motionZ;

        // If the player is on the moon, not airbourne and not riding anything
        if (motionSqrd > 0.001 && player.level() != null && player.level().dimension().equals(GCDimensions.MOON) && player.getVehicle() == null && !player.getAbilities().flying)
        {
            int iPosX = Mth.floor(player.getX());
            int iPosY = Mth.floor(player.getY() - 0.05);
            int iPosZ = Mth.floor(player.getZ());
            BlockPos pos1 = new BlockPos(iPosX, iPosY, iPosZ);
            BlockState state = player.level().getBlockState(pos1);

            // If the block below is the moon block
            if (state.getBlock() == GCBlocks.blockMoon)
            {
                // And is the correct metadata (moon turf)
                if (state.getValue(BlockBasicMoon.BASIC_TYPE_MOON) == BlockBasicMoon.EnumBlockBasicMoon.MOON_TURF)
                {
                    // If it has been long enough since the last step
                    if (stats.getDistanceSinceLastStep() > 0.35)
                    {
                        Vector3 pos = new Vector3(player);
                        // Set the footprint position to the block below and add
                        // random number to stop z-fighting
                        pos.y = Mth.floor(player.getY()) + player.getRandom().nextFloat() / 100.0F;

                        // Adjust footprint to left or right depending on step
                        // count
                        switch (stats.getLastStep())
                        {
                            case 0:
                                pos.translate(new Vector3(Math.sin(Math.toRadians(-player.getYRot() + 90)) * 0.25, 0, Math.cos(Math.toRadians(-player.getYRot() + 90)) * 0.25));
                                break;
                            case 1:
                                pos.translate(new Vector3(Math.sin(Math.toRadians(-player.getYRot() - 90)) * 0.25, 0, Math.cos(Math.toRadians(-player.getYRot() - 90)) * 0.25));
                                break;
                        }

                        pos = WorldUtil.getFootprintPosition(player.level(), player.getYRot() - 180, pos, new BlockVec3(player));

                        long chunkKey = ChunkPos.pack(pos.intX() >> 4, pos.intZ() >> 4);
                        int lightmapVal = BlockUtil.packedLight(player.level(), new BlockPos(pos.intX(), pos.intY(), pos.intZ()));
                        FootprintRenderer.addFootprint(chunkKey, GCCoreUtil.getDimensionID(player.level()), pos, player.getYRot(), PlayerUtil.getName(player), lightmapVal);

                        // Increment and cap step counter at 1
                        stats.setLastStep((stats.getLastStep() + 1) % 2);
                        stats.setDistanceSinceLastStep(0);
                    } else
                    {
                        stats.setDistanceSinceLastStep(stats.getDistanceSinceLastStep() + motionSqrd);
                    }
                }
            }
        }
    }

    public boolean wakeUpPlayer(LocalPlayer player, boolean immediately, boolean updateWorldFlag, boolean setSpawn, boolean bypass)
    {
        BlockPos c = player.getSleepingPos().orElse(null);

        if (c != null)
        {
            EventWakePlayer event = new EventWakePlayer(player, c, immediately, updateWorldFlag, setSpawn, bypass);
            boolean cancelled = NeoForge.EVENT_BUS.post(event).isCanceled();

            if (bypass || !cancelled)
            {
                return false;
            }
        }

        return true;
    }

    @Override
    public void onBuild(int i, LocalPlayer player)
    {
        // 0 : opened GC inventory tab
        // 1,2,3 : Compressor, CF, Standard Wrench
        // 4,5,6 : Fuel loader, Launchpad, NASA Workbench
        // 7: oil found 8: placed rocket

        GCPlayerStatsClient stats = GCPlayerStatsClient.get(player);
        int flag = stats.getBuildFlags();
        if (flag == -1)
        {
            flag = 0;
        }
        int repeatCount = flag >> 9;
        if (repeatCount <= 3)
        {
            repeatCount++;
        }
        if ((flag & 1 << i) > 0)
        {
            return;
        }
        flag |= 1 << i;
        stats.setBuildFlags((flag & 511) + (repeatCount << 9));
        GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_BUILDFLAGS_UPDATE, GCCoreUtil.getDimensionID(player.level()), new Object[]
        {stats.getBuildFlags()}));
        switch (i)
        {
            case 0:
            case 1:
            case 2:
            case 3:
                player.sendSystemMessage(GCChat.wikiLink("gui.message.help1", "/1", true));
                player.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.message.help1a") + EnumColor.AQUA + " /gchelp"));
                break;
            case 4:
            case 5:
            case 6:
                player.sendSystemMessage(GCChat.wikiLink("gui.message.help2", "/2", true));
                break;
            case 7:
                player.sendSystemMessage(GCChat.wikiLink("gui.message.help3", "/oil", true));
                break;
            case 8:
                player.sendSystemMessage(GCChat.wikiLink("gui.message.prelaunch", "/pre", true));
                break;
        }
    }
}
