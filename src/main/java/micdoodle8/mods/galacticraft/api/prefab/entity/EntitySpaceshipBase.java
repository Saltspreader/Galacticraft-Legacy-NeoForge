/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.prefab.entity;

import com.mojang.math.Axis;
import com.mojang.blaze3d.vertex.PoseStack;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.syncher.SynchedEntityData;
import com.google.common.base.Predicate;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.entity.IIgnoreShift;
import micdoodle8.mods.galacticraft.api.entity.ITelemetry;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3Dim;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.advancement.GCTriggers;
import micdoodle8.mods.galacticraft.core.client.screen.GameScreenText;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.MutableEvent;
import net.minecraftforge.fluids.capability.templates.FluidTank;

/**
 * Do not include this prefab class in your released mod download.
 */
public abstract class EntitySpaceshipBase extends Entity implements IPacketReceiver, IIgnoreShift, ITelemetry
{

    public static enum EnumLaunchPhase
    {
        UNIGNITED, IGNITED, LAUNCHED, LANDING
    }

    public int launchPhase;

    protected long ticks = 0;
    protected double dragAir;
    public int timeUntilLaunch;
    public float timeSinceLaunch;
    public float rollAmplitude;
    public float shipDamage;
    private ArrayList<BlockVec3Dim> telemetryList = new ArrayList<BlockVec3Dim>();
    private boolean addToTelemetry = false;
    public FluidTank fuelTank = new FluidTank(this.getFuelTankCapacity() * ConfigManagerCore.rocketFuelFactor);

    protected EntitySpaceshipBase(EntityType<?> type, Level level)
    {
        super(type, level);
        this.launchPhase = EnumLaunchPhase.UNIGNITED.ordinal();
        this.blocksBuilding = true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance)
    {
        double d0 = this.getBoundingBox().getSize();

        if (Double.isNaN(d0))
        {
            d0 = 1.0D;
        }

        d0 = d0 * 64.0D * 5.0;
        return distance < d0 * d0;
    }

    public abstract int getFuelTankCapacity();

    public abstract int getMaxFuel();

    public abstract int getScaledFuelLevel(int i);

    public abstract int getPreLaunchWait();

    @Override
    protected MovementEmission getMovementEmission()
    {
        return MovementEmission.NONE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    }

    @Override
    public boolean canCollideWith(Entity other)
    {
        return false;
    }

    @Override
    public boolean isPushable()
    {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource par1DamageSource, float par2)
    {
        if (!this.level().isClientSide() && !this.isRemoved())
        {
            Entity e = par1DamageSource.getEntity();
            boolean flag = e instanceof Player && ((Player) e).isCreative();
            if (this.isInvulnerableToBase(par1DamageSource) || this.getY() > 300 || (e instanceof LivingEntity && !(e instanceof Player)))
            {
                return false;
            } else
            {
                this.rollAmplitude = 10;
                this.syncVelocity = true;
                this.shipDamage += par2 * 10;

                if (e instanceof Player && ((Player) e).isCreative())
                {
                    this.shipDamage = 100;
                }

                if (flag || this.shipDamage > 90 && !this.level().isClientSide())
                {
                    this.ejectPassengers();

                    if (flag)
                    {
                        this.discard();
                    } else
                    {
                        this.discard();
                        this.dropShipAsItem();
                    }
                    return true;
                }

                return true;
            }
        } else
        {
            return true;
        }
    }

    public void dropShipAsItem()
    {
        if (this.level().isClientSide())
        {
            return;
        }

        for (final ItemStack item : this.getItemsDropped(new ArrayList<ItemStack>()))
        {
            EntityDrops.spawn(this, item.copy(), 0);
        }
    }

    public abstract List<ItemStack> getItemsDropped(List<ItemStack> droppedItemList);

    @Override
    public void animateHurt(float yaw)
    {
        this.performHurtAnimation();
    }

    public void performHurtAnimation()
    {
        this.rollAmplitude = 5;
        this.shipDamage += this.shipDamage * 10;
    }

    @Override
    public boolean isPickable()
    {
        return !this.isRemoved();
    }

    @Override
    public boolean shouldRiderSit()
    {
        return false;
    }

    @Override
    public void tick()
    {
        this.ticks++;

        super.tick();

        if (this.addToTelemetry)
        {
            this.addToTelemetry = false;
            for (BlockVec3Dim vec : new ArrayList<BlockVec3Dim>(this.telemetryList))
            {
                BlockEntity t1 = vec.getTileEntityNoLoad();
                if (t1 instanceof TileEntityTelemetry && !t1.isRemoved())
                {
                    if (((TileEntityTelemetry) t1).linkedEntity == this)
                        ((TileEntityTelemetry) t1).addTrackedEntity(this);
                }
            }
        }

        for (Entity e : this.getPassengers())
        {
            e.fallDistance = 0.0F;
        }

        if (this.getY() > this.getExitHeight() && this.launchPhase == EnumLaunchPhase.LAUNCHED.ordinal())
        {
            this.onReachAtmosphere();
            if (this.isRemoved())
            {
                return;
            }
        }

        if (this.rollAmplitude > 0)
        {
            this.rollAmplitude--;
        }

        if (this.shipDamage > 0)
        {
            this.shipDamage--;
        }

        if (!this.level().isClientSide())
        {
            if (this.getY() < this.level().getMinY())
            {
                this.discard();
            } else if (this.getY() > this.getExitHeight()
                + (this.launchPhase == EnumLaunchPhase.LANDING.ordinal() ? 355 : 100))
            {
                for (Entity e : this.getPassengers())
                {
                    if (e instanceof ServerPlayer)
                    {
                        GCPlayerStats stats = GCPlayerStats.get(e);
                        if (stats != null && stats.isUsingPlanetSelectionGui())
                        {
                            this.discard();
                        }
                    } else
                        this.discard();
                }
            }

            if (this.timeSinceLaunch > 50 && this.onGround())
            {
                this.failRocket();
            }
        }

        if (this.launchPhase == EnumLaunchPhase.UNIGNITED.ordinal())
        {
            this.timeUntilLaunch = this.getPreLaunchWait();
        }

        if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal())
        {
            this.timeSinceLaunch++;
        } else
        {
            this.timeSinceLaunch = 0;
        }

        if (this.timeUntilLaunch > 0 && this.launchPhase == EnumLaunchPhase.IGNITED.ordinal())
        {
            this.timeUntilLaunch--;
        }

        AABB box = this.getBoundingBox().inflate(0.2D);

        final List<?> var15 = this.level().getEntities(this, box);

        if (var15 != null && !var15.isEmpty())
        {
            for (int var52 = 0; var52 < var15.size(); ++var52)
            {
                final Entity var17 = (Entity) var15.get(var52);

                if (this.getPassengers().contains(var17))
                {
                    var17.push(this);
                }
            }
        }

        if (!this.level().isClientSide() && this.timeUntilLaunch == 0 && this.launchPhase == EnumLaunchPhase.IGNITED.ordinal())
        {
            this.setLaunchPhase(EnumLaunchPhase.LAUNCHED);
            this.onLaunch();
        }

        if (this.level().isClientSide())
        {
            this.getInterpolation().interpolate();
        }
        else
        {
            this.setXRot(Mth.clamp(this.getXRot(), -90F, 90F));
            if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal())
            {
                this.setDeltaMovement(Vec3.ZERO);
            }
            else
            {
                double pitchFactor = -50D * Math.sin(this.getXRot() * 0.01 / Constants.RADIANS_TO_DEGREES_D);
                double yaw = this.getYRot() / Constants.RADIANS_TO_DEGREES_D;
                this.setDeltaMovement(pitchFactor * Math.cos(yaw), this.getDeltaMovement().y, pitchFactor * Math.sin(yaw));
            }
            this.move(MoverType.SELF, this.getDeltaMovement());
        }

        if (!this.level().isClientSide() && this.ticks % 3 == 0)
        {
            GalacticraftCore.packetPipeline.sendToDimension(new PacketDynamic(this), GCCoreUtil.getDimensionID(this.level()));
            // PacketDispatcher.sendPacketToAllInDimension(GCCorePacketManager.getPacket(GalacticraftCore.CHANNELENTITIES,
            // this, this.getNetworkedData(new ArrayList())),
            // this.world.provider.getDimension());
        }

        if (this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal())
        {
            if (getPassengers().size() >= 1) // When the screen changes to the
                                             // map, the player is not riding
                                             // the rocket anymore.
            {
                if (getPassengers().get(0) instanceof ServerPlayer)
                {
                    GCTriggers.LAUNCH_ROCKET.get().trigger(((ServerPlayer) getPassengers().get(0)));
                }
            }
        }
    }

    protected boolean isOrbitLevel()
    {
        int dimension = GCCoreUtil.getDimensionID(this.level());
        return WorldUtil.registeredSpaceStations != null && WorldUtil.registeredSpaceStations.containsKey(dimension);
    }

    protected boolean isInVacuum()
    {
        if (this.isOrbitLevel())
        {
            return true;
        }
        if (this.level().dimension().equals(Level.OVERWORLD))
        {
            return false;
        }
        var body = WorldUtil.getReachableCelestialBodiesForDimensionID(GCCoreUtil.getDimensionID(this.level()));
        return body != null && body.atmosphere.hasNoGases();
    }

    protected double getFuelUseMultiplier()
    {
        if (this.isOrbitLevel())
        {
            return 0.5;
        }
        return switch (this.level().dimension().identifier().toString())
        {
            case "galacticraftcore:moon" -> 0.7;
            case "galacticraftplanets:mars", "galacticraftplanets:venus", "galacticraftplanets:asteroids" -> 0.9;
            default -> 1.0;
        };
    }

    protected double getExitHeight()
    {
        return this.isOrbitLevel() ? 750 : 1200;
    }

    @Override
    protected InterpolationHandler createInterpolationHandler()
    {
        return LinearInterpolationHandler.create(this);
    }

    public abstract boolean hasValidFuel();

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        if (!this.level().isClientSide())
        {
            return;
        }
        this.setLaunchPhase(EnumLaunchPhase.values()[buffer.readInt()]);
        this.timeSinceLaunch = buffer.readFloat();
        this.timeUntilLaunch = buffer.readInt();
    }

    @Override
    public void getNetworkedData(ArrayList<Object> list)
    {
        if (this.level().isClientSide())
        {
            return;
        }
        list.add(this.launchPhase);
        list.add(this.timeSinceLaunch);
        list.add(this.timeUntilLaunch);
    }

    public void turnYaw(float f)
    {
        this.setYRot(this.getYRot() + f);
    }

    public void turnPitch(float f)
    {
        this.setXRot(this.getXRot() + f);
    }

    protected void failRocket()
    {
        for (Entity passenger : this.getPassengers())
        {
            passenger.hurt(DamageSourceGC.source(passenger.level(), DamageSourceGC.SPACESHIP_CRASH), (int) (4.0D * 20 + 1.0D));
        }

        if (!ConfigManagerCore.disableSpaceshipGrief)
        {
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), 5, Level.ExplosionInteraction.BLOCK);
        }

        this.discard();
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt)
    {
        nbt.putInt("launchPhase", this.launchPhase + 1);
        nbt.putInt("timeUntilLaunch", this.timeUntilLaunch);
        if (telemetryList.size() > 0)
        {
            ListTag teleNBTList = new ListTag();
            for (BlockVec3Dim vec : new ArrayList<BlockVec3Dim>(this.telemetryList))
            {
                CompoundTag tag = new CompoundTag();
                vec.writeToNBT(tag);
                teleNBTList.add(tag);
            }
            nbt.store("telemetryList", ExtraCodecs.NBT, teleNBTList);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt)
    {
        this.timeUntilLaunch = nbt.getIntOr("timeUntilLaunch", 0);

        boolean hasOldTags = false;

        // Backwards compatibility:
        if (nbt.read("launched", ExtraCodecs.NBT).isPresent())
        {
            hasOldTags = true;

            boolean launched = nbt.getBooleanOr("launched", false);

            if (launched)
            {
                this.setLaunchPhase(EnumLaunchPhase.LAUNCHED);
            }
        }

        // Backwards compatibility:
        if (nbt.read("ignite", ExtraCodecs.NBT).isPresent())
        {
            hasOldTags = true;

            int ignite = nbt.getIntOr("ignite", 0);

            if (ignite == 1)
            {
                this.setLaunchPhase(EnumLaunchPhase.IGNITED);
            }
        }

        // Backwards compatibility:
        if (hasOldTags)
        {
            if (this.launchPhase < EnumLaunchPhase.LAUNCHED.ordinal() && this.launchPhase != EnumLaunchPhase.IGNITED.ordinal())
            {
                this.setLaunchPhase(EnumLaunchPhase.UNIGNITED);
            }
        } else
        {
            this.setLaunchPhase(EnumLaunchPhase.values()[nbt.getIntOr("launchPhase", 0) - 1]);
        }

        // Update all Telemetry Units which are still tracking this rocket
        this.telemetryList.clear();
        if (nbt.read("telemetryList", ExtraCodecs.NBT).isPresent())
        {
            ListTag teleNBT = nbt.read("telemetryList", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
            if (teleNBT.size() > 0)
            {
                for (int j = teleNBT.size() - 1; j >= 0; j--)
                {
                    CompoundTag tag1 = teleNBT.getCompoundOrEmpty(j);
                    if (tag1 != null)
                    {
                        this.telemetryList.add(BlockVec3Dim.readFromNBT(tag1));
                    }
                }
                this.addToTelemetry = true;
            }
        }
    }

    public boolean getLaunched()
    {
        return this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal();
    }

    public boolean canBeRidden()
    {
        return false;
    }

    public void ignite()
    {
        this.setLaunchPhase(EnumLaunchPhase.IGNITED);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger)
    {
        return this.position().add(0, this.getMountedYOffset(), 0);
    }

    public double getMountedYOffset()
    {
        return -0.9D;
    }

    public double getOnPadYOffset()
    {
        return 0D;
    }

    public void onLaunch()
    {
        RocketLaunchEvent.BUS.post(new RocketLaunchEvent(this));
    }

    public void onReachAtmosphere()
    {
    }

    public void spawnParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12)
    {
    }

    @Override
    public boolean canRiderInteract()
    {
        return true;
    }

    public Identifier getSpaceshipGui()
    {
        Identifier texture = GalacticraftRegistry.getResouceLocationForDimension(this.level().dimension());
        if (texture != null)
        {
            return texture;
        }

        int dimensionId = GCCoreUtil.getDimensionID(this.level());
        if (WorldUtil.getReachableCelestialBodiesForDimensionID(dimensionId) == null)
        {
            return GalacticraftRegistry.getResouceLocationForDimension(Level.OVERWORLD);
        }
        return null;
    }

    public void setLaunchPhase(EnumLaunchPhase phase)
    {
        this.launchPhase = phase.ordinal();
    }

    @Override
    public boolean shouldIgnoreShiftExit()
    {
        return this.launchPhase >= EnumLaunchPhase.LAUNCHED.ordinal();
    }

    public static final class RocketLaunchEvent extends MutableEvent implements EntityEvent
    {
        public static final EventBus<RocketLaunchEvent> BUS = EventBus.create(RocketLaunchEvent.class);

        public final EntitySpaceshipBase rocket;

        public RocketLaunchEvent(EntitySpaceshipBase entity)
        {
            rocket = entity;
        }

        @Override
        public EntitySpaceshipBase getEntity()
        {
            return this.rocket;
        }
    }

    public void addTelemetry(TileEntityTelemetry tile)
    {
        BlockVec3Dim position = new BlockVec3Dim(tile);
        if (!this.telemetryList.contains(position))
        {
            this.telemetryList.add(position);
        }
    }

    public ArrayList<TileEntityTelemetry> getTelemetry()
    {
        ArrayList<TileEntityTelemetry> returnList = new ArrayList<TileEntityTelemetry>();
        for (BlockVec3Dim vec : new ArrayList<BlockVec3Dim>(this.telemetryList))
        {
            BlockEntity t1 = vec.getTileEntity();
            if (t1 instanceof TileEntityTelemetry && !t1.isRemoved())
            {
                if (((TileEntityTelemetry) t1).linkedEntity == this)
                    returnList.add((TileEntityTelemetry) t1);
            }
        }
        return returnList;
    }

    @Override
    public void transmitData(int[] data)
    {
        data[0] = this.timeUntilLaunch;
        data[1] = (int) this.getY();
        // data[2] is entity speed already set as default by TileEntityTelemetry
        data[3] = this.getScaledFuelLevel(100);
        data[4] = (int) this.getXRot();
    }

    @Override
    public void receiveData(int[] data, String[] str)
    {
        // Spaceships:
        // data0 = launch countdown
        // data1 = height
        // data2 = speed
        // data3 = fuel remaining
        // data4 = pitch angle
        int countdown = data[0];
        str[0] = "";
        str[1] = (countdown == 400) ? GCCoreUtil.translate("gui.rocket.on_launchpad")
            : ((countdown > 0) ? GCCoreUtil.translate("gui.rocket.countdown") + ": " + countdown / 20 : GCCoreUtil.translate("gui.rocket.launched"));
        str[2] = GCCoreUtil.translate("gui.rocket.height") + ": " + data[1];
        str[3] = GameScreenText.makeSpeedString(data[2]);
        str[4] = GCCoreUtil.translate("gui.message.fuel.name") + ": " + data[3] + "%";
    }

    @Override
    public void adjustDisplay(int[] data, PoseStack pose)
    {
        pose.rotateDegrees(Axis.XN, data[4]);
        pose.translate(0, this.getBbHeight() / 4, 0);
    }

    /**
     * Used in RenderTier1Rocket for standard rendering. Ignore if using a
     * custom renderer.
     *
     * @return Y-axis offset for rendering at correct position
     */
    public float getRenderOffsetY()
    {
        return 1.34F;
    }

    public static final Predicate<Entity> rocketSelector = new Predicate<Entity>()
    {

        @Override
        public boolean apply(Entity e)
        {
            return e instanceof EntitySpaceshipBase && e.isAlive();
        }
    };

    public int getBrightnessForRender()
    {
        double height = this.getY() + (double) this.getEyeHeight();
        if (height > 255D)
            height = 255D;
        BlockPos blockpos = BlockPos.containing(this.getX(), height, this.getZ());
        return this.level().hasChunkAt(blockpos) ? BlockUtil.packedLight(this.level(), blockpos) : 0;
    }
}
