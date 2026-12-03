/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.event.level.LevelEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import micdoodle8.mods.galacticraft.core.util.GCMath;


import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpinThruster;
import micdoodle8.mods.galacticraft.core.entities.ITumblable;
import micdoodle8.mods.galacticraft.core.entities.player.FreefallHandler;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;

import com.google.common.collect.Lists;

public class SpinManager
{

    private static final float GFORCE = 9.81F / 400F; // gravity in metres per
                                                      // tick squared
    public boolean doSpinning = true;
    public float angularVelocityRadians = 0F;
    public float skyAngularVelocity = this.angularVelocityRadians * Constants.RADIANS_TO_DEGREES;
    public float angularVelocityTarget = 0F;
    public float angularVelocityAccel = 0F;
    public double spinCentreX;
    public double spinCentreZ;
    private float momentOfInertia;
    private float massCentreX;
    private float massCentreZ;
    public int ssBoundsMaxX;
    public int ssBoundsMinX;
    public int ssBoundsMaxY;
    public int ssBoundsMinY;
    public int ssBoundsMaxZ;
    public int ssBoundsMinZ;

    private OrbitSpinSaveData savefile;

    private LinkedList<BlockPos> thrustersPlus = Lists.newLinkedList();
    private LinkedList<BlockPos> thrustersMinus = Lists.newLinkedList();
    private BlockPos oneSSBlock;
    // private HashSet<BlockPos> stationBlocks = new HashSet<>();

    private HashSet<BlockVec3> checked = new HashSet<BlockVec3>();

    private float artificialG;
    // Used to make continuous particles + thrust sounds at the spin thrusters
    // in this dimension
    // If false, make particles + sounds occasionally in small bursts, just for
    // fun (micro attitude changes)
    // see: BlockSpinThruster.randomDisplayTick()
    public boolean thrustersFiring = false;
    private boolean dataNotLoaded = true;
    private final HashSet<Entity> freefallingEntities = new HashSet<>();
    private List<Entity> loadedEntities = Lists.newLinkedList();

    private static final Map<Level, SpinManager> BY_LEVEL = new ConcurrentHashMap<>();
    private final Level level;

    private SpinManager(Level level)
    {
        this.level = level;
    }

    public static void register()
    {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level)
            {
                SpinManager spin = get(level);
                if (spin != null)
                {
                    spin.updateSpin();
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> {
            if (event.getLevel() instanceof Level level)
            {
                BY_LEVEL.remove(level);
            }
        });
    }

    public static SpinManager get(Level level)
    {
        return GCOrbit.isOrbit(level) ? BY_LEVEL.computeIfAbsent(level, SpinManager::new) : null;
    }

    public boolean isInFreefall(Entity entity)
    {
        return this.freefallingEntities.contains(entity);
    }

    public void markInFreefall(Entity entity)
    {
        this.freefallingEntities.add(entity);
    }

    public float getSpinRate()
    {
        return this.skyAngularVelocity;
    }

    /**
     * Sets the spin rate for the dimension in radians per tick For example,
     * 0.031415 would be 1/200 revolution per tick So that would be 1 revolution
     * every 10 seconds
     */
    public void setSpinRate(float angle)
    {
        this.angularVelocityRadians = angle;
        this.skyAngularVelocity = angle * Constants.RADIANS_TO_DEGREES;
    }

    public void setSpinRate(float angle, boolean firing)
    {
        this.setSpinRate(angle);
        this.thrustersFiring = firing;
    }

    public void setSpinCentre(double x, double z)
    {
        this.spinCentreX = x;
        this.spinCentreZ = z;
        if (this.level.isClientSide())
        {
            if (ConfigManagerCore.enableDebug)
            {
                GalacticraftCore.logger.info("Clientside update to spin centre: " + x + "," + z);
            }
        }
    }

    public void setSpinBox(int mx, int xx, int my, int yy, int mz, int zz)
    {
        this.ssBoundsMinX = mx;
        this.ssBoundsMaxX = xx;
        this.ssBoundsMinY = my;
        this.ssBoundsMaxY = yy;
        this.ssBoundsMinZ = mz;
        this.ssBoundsMaxZ = zz;
    }

    public void removeThruster(BlockPos thruster, boolean positive)
    {
        if (positive)
        {
            this.thrustersPlus.remove(thruster);
        } else
        {
            this.thrustersMinus.remove(thruster);
        }
    }

    /**
     * This will check all blocks which are in contact with each other to find
     * the shape of the spacestation. It also finds the centre of mass (to
     * rotate around) and the moment of inertia (how easy/hard this is to
     * rotate). <p> If placingThruster is true, it will return false if the
     * thruster (at baseBlock) is not in contact with the "existing"
     * spacestation - so the player cannot place thrusters on outlying
     * disconnected blocks and expect them to have an effect. <p> Note: this
     * check will briefly load, server-side, all chunks which have spacestation
     * blocks in them or 1 block adjacent to those.
     *
     * @param baseBlock
     * @return
     */
    public boolean refresh(BlockPos baseBlock, boolean placingThruster)
    {
        if (this.oneSSBlock == null
            || this.level.getBlockState(this.oneSSBlock).isAir())
        {
            if (baseBlock != null)
            {
                this.oneSSBlock = baseBlock;
            } else
            {
                this.oneSSBlock = new BlockPos(0, 64, 0);
            }
        }

        // Find contiguous blocks using an algorithm like the oxygen sealer one
        List<BlockVec3> currentLayer = new LinkedList<BlockVec3>();
        List<BlockVec3> nextLayer = new LinkedList<BlockVec3>();
        final List<BlockPos> foundThrusters = new LinkedList<BlockPos>();

        this.checked.clear();
        currentLayer.add(new BlockVec3(this.oneSSBlock));
        this.checked.add(new BlockVec3(this.oneSSBlock));
        BlockState bsStart = this.level.getBlockState(this.oneSSBlock);
        Block bStart = bsStart.getBlock();
        if (bStart instanceof BlockSpinThruster)
        {
            foundThrusters.add(this.oneSSBlock);
        }

        int thisssBoundsMaxX = this.oneSSBlock.getX();
        int thisssBoundsMinX = thisssBoundsMaxX;
        int thisssBoundsMaxY = this.oneSSBlock.getY();
        int thisssBoundsMinY = thisssBoundsMaxY;
        int thisssBoundsMaxZ = this.oneSSBlock.getZ();
        int thisssBoundsMinZ = thisssBoundsMaxZ;
        float thismass = 0.1F; // Mass of a thruster
        float thismassCentreX = 0.1F * thisssBoundsMaxX;
        float thismassCentreY = 0.1F * thisssBoundsMaxY;
        float thismassCentreZ = 0.1F * thisssBoundsMaxZ;
        float thismoment = 0F;

        while (currentLayer.size() > 0)
        {
            int bits;
            for (BlockVec3 vec : currentLayer)
            {
                bits = vec.sideDoneBits;
                if (vec.x < thisssBoundsMinX)
                {
                    thisssBoundsMinX = vec.x;
                }
                if (vec.y < thisssBoundsMinY)
                {
                    thisssBoundsMinY = vec.y;
                }
                if (vec.z < thisssBoundsMinZ)
                {
                    thisssBoundsMinZ = vec.z;
                }
                if (vec.x > thisssBoundsMaxX)
                {
                    thisssBoundsMaxX = vec.x;
                }
                if (vec.y > thisssBoundsMaxY)
                {
                    thisssBoundsMaxY = vec.y;
                }
                if (vec.z > thisssBoundsMaxZ)
                {
                    thisssBoundsMaxZ = vec.z;
                }

                for (int side = 0; side < 6; side++)
                {
                    if ((bits & (1 << side)) != 0)
                    {
                        continue;
                    }
                    BlockVec3 sideVec = vec.newVecSide(side);

                    if (sideVec != null && !this.checked.contains(sideVec))
                    {
                        this.checked.add(sideVec);
                        BlockState state = sideVec.getBlockState(this.level);
                        if (state == null)
                        {
                            continue;
                        }
                        Block b = state.getBlock();
                        if (!state.isAir() && (!(b instanceof LiquidBlock) || state.getFluidState().isSource()))
                        {
                            nextLayer.add(sideVec);
                            if (bsStart.isAir())
                            {
                                this.oneSSBlock = sideVec.toBlockPos();
                                bStart = b;
                            }
                            float m = 1.0F;
                            // Liquids have a mass of 1, stone, metal blocks etc
                            // will be heavier
                            if (!(b instanceof LiquidBlock))
                            {
                                // For most blocks, hardness gives a good idea
                                // of mass
                                m = state.getDestroySpeed(this.level, sideVec.toBlockPos());
                                if (m < 0.1F)
                                {
                                    m = 0.1F;
                                } else if (m > 30F)
                                {
                                    m = 30F;
                                }
                                // Wood items have a high hardness compared with
                                // their presumed mass
                                if (state.getSoundType() == SoundType.WOOD)
                                {
                                    m /= 4;
                                }

                                // TODO: higher mass for future Galacticraft
                                // hi-density item like neutronium
                                // Maybe also check for things in other mods by
                                // name: lead, uranium blocks?
                            }
                            thismassCentreX += m * sideVec.x;
                            thismassCentreY += m * sideVec.y;
                            thismassCentreZ += m * sideVec.z;
                            thismass += m;
                            thismoment += m * (sideVec.x * sideVec.x + sideVec.z * sideVec.z);
                            if (b instanceof BlockSpinThruster && !RedstoneUtil.isBlockReceivingRedstone(this.level, sideVec.toBlockPos()))
                            {
                                foundThrusters.add(sideVec.toBlockPos());
                            }
                        }
                    }
                }
            }

            currentLayer = nextLayer;
            nextLayer = new LinkedList<BlockVec3>();
        }

        if (placingThruster && !this.checked.contains(new BlockVec3(baseBlock)))
        {
            if (foundThrusters.size() > 0)
            {
                // The thruster was not placed on the existing contiguous space
                // station: it must be.
                if (ConfigManagerCore.enableDebug)
                {
                    GalacticraftCore.logger.info("Thruster placed on wrong part of space station: base at " + this.oneSSBlock + " - baseBlock was " + baseBlock + " - found " + foundThrusters.size());
                }
                return false;
            }

            // No thruster on the original space station - so assume the player
            // made new station and start check again
            // This offers players a reset option: just remove all thrusters
            // from original station then starting adding to new one
            // (This first check prevents an infinite loop)
            if (!this.oneSSBlock.equals(baseBlock))
            {
                this.oneSSBlock = baseBlock;
                BlockState state = this.level.getBlockState(this.oneSSBlock);
                if (!state.isAir())
                {
                    return this.refresh(baseBlock, true);
                }
            }

            return false;

        }

        // Update thruster lists based on what was found
        this.thrustersPlus.clear();
        this.thrustersMinus.clear();
        for (BlockPos thruster : foundThrusters)
        {
            BlockState state = this.level.getBlockState(thruster);
            boolean reversed = state.getValue(BlockSpinThruster.ORIENTATION);
            if (reversed)
            {
                this.thrustersMinus.add(thruster);
            } else
            {
                this.thrustersPlus.add(thruster);
            }
        }

        // Calculate centre of mass
        float mass = thismass;

        this.massCentreX = thismassCentreX / thismass + 0.5F;
        float massCentreY = thismassCentreY / thismass + 0.5F;
        this.massCentreZ = thismassCentreZ / thismass + 0.5F;
        // System.out.println("(X,Z) = "+this.massCentreX+","+this.massCentreZ);

        this.setSpinCentre(this.massCentreX, this.massCentreZ);

        // The boundary is at the outer edges of the blocks
        this.ssBoundsMaxX = thisssBoundsMaxX + 1;
        this.ssBoundsMinX = thisssBoundsMinX;
        this.ssBoundsMaxY = thisssBoundsMaxY + 1;
        this.ssBoundsMinY = thisssBoundsMinY;
        this.ssBoundsMaxZ = thisssBoundsMaxZ + 1;
        this.ssBoundsMinZ = thisssBoundsMinZ;

        // Calculate momentOfInertia
        thismoment -= this.massCentreX * this.massCentreX * mass;
        thismoment -= this.massCentreZ * this.massCentreZ * mass;
        this.momentOfInertia = thismoment;

        // TODO
        // TODO defy gravity
        // TODO break blocks which are outside SS (not in checked)
        // TODO prevent spin if there is a huge number of blocks outside SS

        GalacticraftCore.logger.debug("MoI = " + this.momentOfInertia + " CoMx = " + this.massCentreX + " CoMz = " + this.massCentreZ);

        // Send packets to clients in this dimension
        List<Object> objList = new ArrayList<Object>();
        objList.add(Double.valueOf(this.spinCentreX));
        objList.add(Double.valueOf(this.spinCentreZ));
        GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_DATA, GCCoreUtil.getDimensionID(this.level), objList),
            GCCoreUtil.getDimensionID(this.level));

        objList = new ArrayList<Object>();
        objList.add(Integer.valueOf(this.ssBoundsMinX));
        objList.add(Integer.valueOf(this.ssBoundsMaxX));
        objList.add(Integer.valueOf(this.ssBoundsMinY));
        objList.add(Integer.valueOf(this.ssBoundsMaxY));
        objList.add(Integer.valueOf(this.ssBoundsMinZ));
        objList.add(Integer.valueOf(this.ssBoundsMaxZ));
        GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_BOX, GCCoreUtil.getDimensionID(this.level), objList),
            GCCoreUtil.getDimensionID(this.level));

        this.updateSpinSpeed();

        return true;
    }

    public void updateSpinSpeed()
    {
        if (this.momentOfInertia > 0F)
        {
            float netTorque = 0F;
            int countThrusters = 0;
            int countThrustersReverse = 0;

            for (BlockPos thruster : this.thrustersPlus)
            {
                float xx = thruster.getX() - this.massCentreX;
                float zz = thruster.getZ() - this.massCentreZ;
                netTorque += GCMath.sqrt(xx * xx + zz * zz);
                countThrusters++;
            }
            for (BlockPos thruster : this.thrustersMinus)
            {
                float xx = thruster.getX() - this.massCentreX;
                float zz = thruster.getZ() - this.massCentreZ;
                netTorque -= GCMath.sqrt(xx * xx + zz * zz);
                countThrustersReverse++;
            }

            if (countThrusters == countThrustersReverse)
            {
                this.angularVelocityAccel = 0.000004F;
                this.angularVelocityTarget = 0F;
            } else
            {
                countThrusters += countThrustersReverse;
                if (countThrusters > 4)
                {
                    countThrusters = 4;
                }

                float maxRx = Math.max(this.ssBoundsMaxX - this.massCentreX, this.massCentreX - this.ssBoundsMinX);
                float maxRz = Math.max(this.ssBoundsMaxZ - this.massCentreZ, this.massCentreZ - this.ssBoundsMinZ);
                float maxR = Math.max(maxRx, maxRz);
                this.angularVelocityTarget = GCMath.sqrt(GFORCE / maxR) / 2;
                // The divide by 2 is not scientific but is a Minecraft factor
                // as everything happens more quickly
                float spinCap = 0.00125F * countThrusters;

                // TODO: increase this above 20F in release versions so
                // everything happens more slowly
                this.angularVelocityAccel = netTorque / this.momentOfInertia / 20F;
                if (this.angularVelocityAccel < 0)
                {
                    this.angularVelocityAccel = -this.angularVelocityAccel;
                    this.angularVelocityTarget = -this.angularVelocityTarget;
                    if (this.angularVelocityTarget < -spinCap)
                    {
                        this.angularVelocityTarget = -spinCap;
                    }
                } else
                // Do not make it spin too fast or players might get dizzy
                // Also make it so players need minimum 4 thrusters for best
                // spin
                if (this.angularVelocityTarget > spinCap)
                {
                    this.angularVelocityTarget = spinCap;
                }

                if (ConfigManagerCore.enableDebug)
                {
                    GalacticraftCore.logger.info("MaxR = " + maxR + " Angular vel = " + this.angularVelocityTarget + " Angular accel = " + this.angularVelocityAccel);
                }
            }
        }

        if (!this.level.isClientSide())
        {
            // Save the updated data for the world
            this.save();
        }
    }

    public void updateSpin()
    {
        if (this.level instanceof ServerLevel serverLevel)
        {
            if (this.dataNotLoaded)
            {
                this.savefile = OrbitSpinSaveData.initWorldData(this.level);
                if (this.savefile.datacompound.isEmpty())
                {
                    this.writeToNBT(this.savefile.datacompound);
                    this.savefile.setDirty();
                }
                else
                {
                    this.readFromNBT(this.savefile.datacompound);
                }
                if (ConfigManagerCore.enableDebug)
                {
                    GalacticraftCore.logger.info("Loading data from save: " + this.savefile.datacompound.getFloat("omegaSky"));
                }
                this.dataNotLoaded = false;
            }

            if (this.doSpinning)
            {
                boolean updateNeeded = true;
                if (this.angularVelocityTarget < this.angularVelocityRadians)
                {
                    float newAngle = this.angularVelocityRadians - this.angularVelocityAccel;
                    if (newAngle < this.angularVelocityTarget)
                    {
                        newAngle = this.angularVelocityTarget;
                    }
                    this.setSpinRate(newAngle);
                    this.thrustersFiring = true;
                } else if (this.angularVelocityTarget > this.angularVelocityRadians)
                {
                    float newAngle = this.angularVelocityRadians + this.angularVelocityAccel;
                    if (newAngle > this.angularVelocityTarget)
                    {
                        newAngle = this.angularVelocityTarget;
                    }
                    this.setSpinRate(newAngle);
                    this.thrustersFiring = true;
                } else if (this.thrustersFiring)
                {
                    this.thrustersFiring = false;
                } else
                {
                    updateNeeded = false;
                }

                if (updateNeeded)
                {
                    this.writeToNBT(this.savefile.datacompound);
                    this.savefile.setDirty();
                    List<Object> objList = new ArrayList<Object>();
                    objList.add(Float.valueOf(this.angularVelocityRadians));
                    objList.add(Boolean.valueOf(this.thrustersFiring));
                    GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_SPIN, GCCoreUtil.getDimensionID(this.level), objList),
                        GCCoreUtil.getDimensionID(this.level));
                }
            }

            // Update entity positions if in freefall
            this.freefallingEntities.clear();
            this.loadedEntities.clear();
            serverLevel.getAllEntities().forEach(this.loadedEntities::add);
            for (Entity e : this.loadedEntities)
            {
                // TODO: What about vehicles from GC (buggies) and other mods?
                if ((e instanceof ItemEntity || e instanceof LivingEntity && !(e instanceof Player) || e instanceof PrimedTnt || e instanceof FallingBlockEntity) && !e.onGround())
                {
                    AABB entityBoundingBox = e.getBoundingBox();
                    boolean outsideStation = entityBoundingBox.maxX < this.ssBoundsMinX || entityBoundingBox.minX > this.ssBoundsMaxX || entityBoundingBox.maxY < this.ssBoundsMinY
                        || entityBoundingBox.minY > this.ssBoundsMaxY || entityBoundingBox.maxZ < this.ssBoundsMinZ || entityBoundingBox.minZ > this.ssBoundsMaxZ;

                    if (outsideStation || FreefallHandler.testEntityFreefall(this.level, entityBoundingBox))
                    {
                        if (this.doSpinning)
                        {
                            this.moveRotatedEntity(e, this.spinCentreX, this.spinCentreZ, this.angularVelocityRadians);
                        }
                        this.markInFreefall(e);
                        FreefallHandler.tickFreefallEntity(e);
                        if (e instanceof ITumblable)
                        {
                            ((ITumblable) e).setTumbling(3F);
                        }
                    } else
                    {
                        if (e instanceof ITumblable)
                        {
                            ((ITumblable) e).setTumbling(0F);
                        }
                    }
                }
            }
        }
    }

    private void moveRotatedEntity(Entity e, double rotationCentreX, double rotationCentreZ, float deltaTheta)
    {
        // Do the rotation
        if (deltaTheta != 0F)
        {
            float angle;
            final double xx = e.getX() - rotationCentreX;
            final double zz = e.getZ() - rotationCentreZ;
            double arc = Math.sqrt(xx * xx + zz * zz);
            if (xx == 0D)
            {
                angle = zz > 0 ? 3.1415926535F / 2 : -3.1415926535F / 2;
            } else
            {
                angle = (float) Math.atan(zz / xx);
            }
            if (xx < 0D)
            {
                angle += 3.1415926535F;
            }
            angle += deltaTheta / 3F;
            arc = arc * deltaTheta;
            final double offsetX = -arc * Mth.sin(angle);
            final double offsetZ = arc * Mth.cos(angle);
            e.setPosRaw(e.getX() + offsetX, e.getY(), e.getZ() + offsetZ);
            e.xOld += offsetX;
            e.zOld += offsetZ;

            // Rotated into an unloaded chunk (probably also drifted out to
            // there): byebye
            if (!e.level().hasChunkAt(new BlockPos(Mth.floor(e.getX()), 64, Mth.floor(e.getZ()))))
            {
                e.discard();
                return;
            }

            e.setBoundingBox(e.getBoundingBox().move(offsetX, 0.0D, offsetZ));
            // TODO check for block collisions here - if so move the entity
            // appropriately and apply fall damage
            // Moving the entity = slide along / down
            float yaw = e.getYRot() + this.skyAngularVelocity;
            while (yaw > 360F)
            {
                yaw -= 360F;
            }
            e.setYRot(yaw);

            // Rotate the motion vector (motionX, motionZ) by the angular
            // rotation
            double velocity = Math.sqrt(e.getDeltaMovement().x * e.getDeltaMovement().x + e.getDeltaMovement().z * e.getDeltaMovement().z);
            if (e.getDeltaMovement().x == 0D)
            {
                angle = e.getDeltaMovement().z > 0 ? 3.1415926535F / 2 : -3.1415926535F / 2;
            } else
            {
                angle = (float) Math.atan(e.getDeltaMovement().z / e.getDeltaMovement().x);
            }
            if (e.getDeltaMovement().x < 0D)
            {
                angle += 3.1415926535F;
            }
            angle += deltaTheta;
            e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, velocity * Mth.cos(angle)));
            e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, velocity * Mth.sin(angle)));
        }
    }

    public boolean updatePlayerForSpin(Player p, float partial)
    {
        float angleDelta = partial * this.angularVelocityRadians;
        if (this.doSpinning && angleDelta != 0F)
        {
            // TODO maybe need to test to make sure xx and zz are not too large
            // (outside sight range of SS)
            // TODO think about server + network load (loading/unloading chunks)
            // when movement is rapid
            // Maybe reduce chunkloading radius?

            boolean doCentrifugal = false;
            float angle;
            final double xx = p.getX() - this.spinCentreX;
            final double zz = p.getZ() - this.spinCentreZ;
            double arc = Math.sqrt(xx * xx + zz * zz);
            if (xx == 0D)
            {
                angle = zz > 0 ? 3.1415926535F / 2 : -3.1415926535F / 2;
            } else
            {
                angle = (float) Math.atan(zz / xx);
            }
            if (xx < 0D)
            {
                angle += 3.1415926535F;
            }
            angle += angleDelta / 3F;
            arc = arc * angleDelta;
            double offsetX = -arc * Math.sin(angle);
            double offsetZ = arc * Math.cos(angle);

            // Check for block collisions here - if so move the player
            // appropriately
            // First check that there are no existing collisions where the
            // player is now (TODO: bounce the player away)
            if (p.level().noCollision(p, p.getBoundingBox()))
            {
                // Now check for collisions in the new direction and if there
                // are some, try reducing the movement
                boolean obstructed;
                do
                {
                    obstructed = !p.level().noCollision(p, p.getBoundingBox().expandTowards(offsetX, 0.0D, offsetZ));
                    if (obstructed)
                    {
                        if (!doCentrifugal)
                        {
                            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x + (-offsetX)));
                            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z + (-offsetZ)));
                        }
                        offsetX /= 2D;
                        offsetZ /= 2D;
                        if (offsetX < 0.01D && offsetX > -0.01D)
                        {
                            offsetX = 0D;
                        }
                        if (offsetZ < 0.01D && offsetZ > -0.01D)
                        {
                            offsetZ = 0D;
                        }
                        doCentrifugal = true;

                    }
                } while (obstructed);

                p.setPosRaw(p.getX() + offsetX, p.getY(), p.getZ() + offsetZ);
                p.setBoundingBox(p.getBoundingBox().move(offsetX, 0.0D, offsetZ));
            }

            float rotation = this.skyAngularVelocity * partial;
            p.yBodyRot += rotation;
            float yaw = p.getYRot() + rotation;
            while (yaw > 360F)
            {
                yaw -= 360F;
            }
            while (yaw < 0F)
            {
                yaw += 360F;
            }
            p.setYRot(yaw);

            return doCentrifugal;
        }

        return false;
    }

    public void applyCentrifugalForce(Player p)
    {
        int quadrant = 0;
        double xd = p.getX() - this.spinCentreX;
        double zd = p.getZ() - this.spinCentreZ;
        double accel = Math.sqrt(xd * xd + zd * zd) * this.angularVelocityRadians * this.angularVelocityRadians * 4D;

        if (xd < 0)
        {
            if (xd < -Math.abs(zd))
            {
                quadrant = 2;
            } else
            {
                quadrant = zd < 0 ? 3 : 1;
            }
        } else if (xd > Math.abs(zd))
        {
            quadrant = 0;
        } else
        {
            quadrant = zd < 0 ? 3 : 1;
        }

        switch (quadrant)
        {
            case 0:
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x + (accel)));
                break;
            case 1:
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z + (accel)));
                break;
            case 2:
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x - (accel)));
                break;
            case 3:
            default:
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z - (accel)));
        }
    }

    /**
     * Call this when player first login/transfer to this dimension <p> TODO
     * how can this code be called by other mods / plugins with teleports (e.g.
     * Bukkit)? See WorldUtil.teleportEntity()
     *
     * @param player
     */
    public void sendPackets(ServerPlayer player)
    {
        List<Object> objList = new ArrayList<Object>();
        objList.add(this.angularVelocityRadians);
        objList.add(this.thrustersFiring);
        if (player == null)
        {
            GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_SPIN, GCCoreUtil.getDimensionID(this.level), objList),
                GCCoreUtil.getDimensionID(this.level));
        } else
        {
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_SPIN, GCCoreUtil.getDimensionID(player.level()), objList), player);
        }

        objList = new ArrayList<>();
        objList.add(this.spinCentreX);
        objList.add(this.spinCentreZ);
        if (player == null)
        {
            GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_DATA, GCCoreUtil.getDimensionID(this.level), objList),
                GCCoreUtil.getDimensionID(this.level));
        } else
        {
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_DATA, GCCoreUtil.getDimensionID(player.level()), objList), player);
        }

        objList = new ArrayList<>();
        objList.add(this.ssBoundsMinX);
        objList.add(this.ssBoundsMaxX);
        objList.add(this.ssBoundsMinY);
        objList.add(this.ssBoundsMaxY);
        objList.add(this.ssBoundsMinZ);
        objList.add(this.ssBoundsMaxZ);
        if (player == null)
        {
            GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_BOX, GCCoreUtil.getDimensionID(this.level), objList),
                GCCoreUtil.getDimensionID(this.level));
        } else
        {
            GalacticraftCore.packetPipeline.sendTo(new PacketSimple(PacketSimple.EnumSimplePacket.C_UPDATE_STATION_BOX, GCCoreUtil.getDimensionID(player.level()), objList), player);
        }
    }

    private void save()
    {
        if (this.savefile == null)
        {
            this.savefile = OrbitSpinSaveData.initWorldData(this.level);
            this.dataNotLoaded = false;
        }
        this.writeToNBT(this.savefile.datacompound);
        this.savefile.setDirty();
    }

    public void readFromNBT(CompoundTag nbt)
    {
        this.doSpinning = true;// nbt.getBoolean("doSpinning");
        this.angularVelocityRadians = nbt.getFloatOr("omegaRad", 0.0F);
        this.skyAngularVelocity = nbt.getFloatOr("omegaSky", 0.0F);
        this.angularVelocityTarget = nbt.getFloatOr("omegaTarget", 0.0F);
        this.angularVelocityAccel = nbt.getFloatOr("omegaAcc", 0.0F);

        CompoundTag oneBlock = (CompoundTag) nbt.get("oneBlock");
        if (oneBlock != null)
        {
//            this.oneSSBlock = BlockVec3.readFromNBT(oneBlock);
            this.oneSSBlock = new BlockPos(oneBlock.getIntOr("x", 0), oneBlock.getIntOr("y", 0), oneBlock.getIntOr("z", 0));
        } else
        {
            this.oneSSBlock = null;
        }

        // A lot of the data can be refreshed by refresh
        this.refresh(this.oneSSBlock, false);

        this.sendPackets(null);
    }

    public CompoundTag writeToNBT(CompoundTag nbt)
    {
        nbt.putBoolean("doSpinning", this.doSpinning);
        nbt.putFloat("omegaRad", this.angularVelocityRadians);
        nbt.putFloat("omegaSky", this.skyAngularVelocity);
        nbt.putFloat("omegaTarget", this.angularVelocityTarget);
        nbt.putFloat("omegaAcc", this.angularVelocityAccel);
        if (this.oneSSBlock != null)
        {
            CompoundTag oneBlock = new CompoundTag();
            oneBlock.putInt("x", this.oneSSBlock.getX());
            oneBlock.putInt("y", this.oneSSBlock.getY());
            oneBlock.putInt("z", this.oneSSBlock.getZ());
            nbt.put("oneBlock", oneBlock);
        }
        return nbt;
    }
}
