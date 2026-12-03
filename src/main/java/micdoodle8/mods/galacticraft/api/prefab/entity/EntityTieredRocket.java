/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.entity;

import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Field;
import java.util.ArrayList;
import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.entity.IWorldTransferCallback;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;

/**
 * Do not include this prefab class in your released mod download.
 */
public abstract class EntityTieredRocket extends EntityAutoRocket implements IRocketType, IDockable, IWorldTransferCallback, ICameraZoomEntity
{

    public EnumRocketType rocketType;
    public int launchCooldown;
    static Field marsConfigAllDimsAllowed;

    static
    {
        try
        {
            Class<?> marsConfig = Class.forName("micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars");
            marsConfigAllDimsAllowed = marsConfig.getField("launchControllerAllDims");
        } catch (Exception ignore)
        {
        }
    }

    protected EntityTieredRocket(EntityType<?> type, Level level)
    {
        super(type, level);
    }

    public void igniteCheckingCooldown()
    {
        if (!this.level().isClientSide() && this.launchCooldown <= 0)
        {
            this.ignite();
        }
    }

    @Override
    public void tick()
    {
        if (!this.level().isClientSide() && this.getWaitForPlayer())
        {
            if (!this.getPassengers().isEmpty())
            {
                Entity passenger = this.getPassengers().get(0);
                if (this.ticks >= 40)
                {
                    this.ejectPassengers();
                    passenger.startRiding(this, true, true);
                    this.setWaitForPlayer(false);
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -0.5D));
                } else
                {
                    this.setDeltaMovement(Vec3.ZERO);
                    passenger.setDeltaMovement(Vec3.ZERO);
                }
            } else
            {
                this.setDeltaMovement(Vec3.ZERO);
            }
        }

        super.tick();

        if (this.launchPhase >= EnumLaunchPhase.IGNITED.ordinal())
        {
            this.performHurtAnimation();
        }

        if (!this.level().isClientSide())
        {
            if (this.launchCooldown > 0)
            {
                this.launchCooldown--;
            }
            this.lastLastMotionY = this.lastMotionY;
            this.lastMotionY = this.getDeltaMovement().y;
        }
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        if (!this.level().isClientSide())
        {
            return;
        }
        this.rocketType = EnumRocketType.values()[buffer.readInt()];
        super.decodePacketdata(buffer);
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list)
    {
        if (this.level().isClientSide())
        {
            return;
        }
        list.add(this.rocketType != null ? this.rocketType.getIndex() : 0);
        super.getNetworkedData(list);
    }

    @Override
    public void onReachAtmosphere()
    {
        // Launch controlled
        if (this.destinationFrequency != -1)
        {
            if (this.level().isClientSide())
            {
                // stop the sounds on the client - but do not reset, the rocket
                // may start again
                this.stopRocketSound();
                return;
            }

            this.setTarget(true, this.destinationFrequency);

            if (this.targetVec != null)
            {
                if (this.targetDimension != GCCoreUtil.getDimensionID(this.level()))
                {
                    ServerLevel target = WorldUtil.getWorldForDimensionServer(this.targetDimension);
                    if (target != null)
                    {
                        boolean dimensionAllowed = this.targetDimension == ConfigManagerCore.idDimensionOverworld;

                        var destination = WorldUtil.getReachableCelestialBodiesForDimensionID(this.targetDimension);
                        if (destination != null)
                        {
                            dimensionAllowed = this.getRocketTier() >= destination.getTierRequirement();
                        } else
                        // No rocket flight to non-Galacticraft dimensions other
                        // than the Overworld allowed unless config
                        if ((this.targetDimension > 1 || this.targetDimension < -1) && marsConfigAllDimsAllowed != null)
                        {
                            try
                            {
                                if (marsConfigAllDimsAllowed.getBoolean(null))
                                {
                                    dimensionAllowed = true;
                                }
                            } catch (Exception e)
                            {
                                e.printStackTrace();
                            }
                        }

                        if (dimensionAllowed)
                        {
                            if (!this.getPassengers().isEmpty())
                            {
                                for (Entity passenger : this.getPassengers())
                                {
                                    if (passenger instanceof ServerPlayer)
                                    {
                                        WorldUtil.transferEntityToDimension(passenger, this.targetDimension, target, false, this);
                                        break;
                                    }
                                }
                            } else
                            {
                                Entity e = WorldUtil.transferEntityToDimension(this, this.targetDimension, target, false, null);
                                if (e instanceof EntityAutoRocket)
                                {
                                    e.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5f);
                                    ((EntityAutoRocket) e).setLaunchPhase(EnumLaunchPhase.LANDING);
                                    ((EntityAutoRocket) e).setWaitForPlayer(false);
                                } else
                                {
                                    GalacticraftCore.logger.info("Error: failed to recreate the unmanned rocket in landing mode on target planet.");

                                }
                            }
                            return;
                        }
                    }
                    // No destination world found - in this situation continue
                    // into regular take-off (as if Not launch controlled)
                } else
                {
                    // Same dimension controlled rocket flight
                    this.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
                    // Stop any lateral motion, otherwise it will update to an
                    // incorrect x,z position first tick after spawning above
                    // target
                    this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                    // Small upward motion initially, to keep clear of own flame
                    // trail from launch
                    this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.1D));
                    for (Entity passenger : this.getPassengers())
                    {
                        if (passenger instanceof ServerPlayer)
                        {
                            WorldUtil.forceMoveEntityToPos(passenger, (ServerLevel) this.level(), new Vector3(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F),
                                false);
                            this.setWaitForPlayer(true);
                            GalacticraftCore.logger.debug("Rocket repositioned, waiting for player");
                        }
                    }
                    this.setLaunchPhase(EnumLaunchPhase.LANDING);
                    // Do not destroy the rocket, we still need it!
                    return;
                }
            } else
            {
                // Launch controlled launch but no valid target frequency =
                // rocket loss [INVESTIGATE]
                GalacticraftCore.logger.info("Error: the launch controlled rocket failed to find a valid landing spot when it reached space.");
                this.fuelTank.drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
                this.setPos(this.getX(), Math.max(255, this.getExitHeight() - 200), this.getZ());
                return;
            }
        }

        // Not launch controlled
        if (!this.level().isClientSide())
        {
            for (Entity e : this.getPassengers())
            {
                if (e instanceof ServerPlayer)
                {
                    ServerPlayer player = (ServerPlayer) e;

                    GCPlayerStats stats = GCPlayerStats.get(player);
                    if (!WorldUtil.toCelestialSelection(player, stats, this.getRocketTier()))
                    {
                        return;
                    }
                    this.onTeleport(player);
                }
            }

            // Destroy any rocket which reached the top of the atmosphere and is
            // not controlled by a Launch Controller
            this.discard();
        }

        // Client side, non-launch controlled, do nothing - no reason why it
        // can't continue flying until the GUICelestialSelection activates
    }

    @Override
    protected boolean shouldCancelExplosion()
    {
        return this.hasValidFuel() && Math.abs(this.lastLastMotionY) < 4;
    }

    public void onTeleport(ServerPlayer player)
    {
    }

    @Override
    protected void onRocketLand(BlockPos pos)
    {
        super.onRocketLand(pos);
        this.launchCooldown = 40;
    }

    @Override
    public void onLaunch()
    {
        super.onLaunch();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location)
    {
        if (hand != InteractionHand.MAIN_HAND || this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal())
        {
            return InteractionResult.PASS;
        }
        if (!(player instanceof ServerPlayer serverPlayer))
        {
            return InteractionResult.SUCCESS;
        }

        int dimension = GCCoreUtil.getDimensionID(this.level());
        if (this.hasPassenger(player))
        {
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_RESET_THIRD_PERSON,
                    dimension, new Object[0]), serverPlayer);
            GCPlayerStats.get(serverPlayer).setChatCooldown(0);
            this.ejectPassengers();
            return InteractionResult.SUCCESS;
        }
        if (serverPlayer.startRiding(this))
        {
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_DISPLAY_ROCKET_CONTROLS,
                    dimension, new Object[0]), serverPlayer);
            GCPlayerStats.get(serverPlayer).setChatCooldown(0);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        if (this.level().isClientSide())
            return;
        nbt.putInt("Type", this.rocketType.getIndex());
        super.addAdditionalSaveData(nbt);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        this.rocketType = EnumRocketType.values()[nbt.getIntOr("Type", 0)];
        super.readAdditionalSaveData(nbt);
    }

    @Override
    public EnumRocketType getRocketType()
    {
        return this.rocketType;
    }

    @Override
    public int getContainerSize()
    {
        if (this.rocketType == null)
            return 2;
        return this.rocketType.getInventorySpace();
    }

    @Override
    public void onWorldTransferred(Level world)
    {
        if (this.targetVec != null)
        {
            this.setPos(this.targetVec.getX() + 0.5F, this.targetVec.getY() + 800, this.targetVec.getZ() + 0.5F);
            this.setLaunchPhase(EnumLaunchPhase.LANDING);
            this.setWaitForPlayer(true);
            this.setDeltaMovement(Vec3.ZERO);
        } else
        {
            this.discard();
        }
    }

    @Override
    public float getRotateOffset()
    {
        return -1.5F;
    }

    @Override
    public boolean isPlayerRocket()
    {
        return true;
    }
}
