/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.api.event.ZeroGravityEvent;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.TransformerHooks;
import micdoodle8.mods.galacticraft.core.dimension.SpinManager;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class FreefallHandler
{

    private double pPrevMotionX;
    public double pPrevMotionY;
    private double pPrevMotionZ;
    private float jetpackBoost;
    private double pPrevdY;
    public boolean sneakLast;
    public boolean onWall;

    public int pjumpticks = 0;
    private GCPlayerStatsClient stats;

    public FreefallHandler(GCPlayerStatsClient statsClientCapability)
    {
        stats = statsClientCapability;
    }

    public boolean testFreefall(Player player)
    {
        if (NeoForge.EVENT_BUS.post(new ZeroGravityEvent.InFreefall(player)).isCanceled())
        {
            return false;
        }

        // Test whether feet are on a block, also stops the login glitch
        int playerFeetOnY = (int) (player.getBoundingBox().minY - 0.01D);
        int xx = Mth.floor(player.getX());
        int zz = Mth.floor(player.getZ());
        BlockPos pos = new BlockPos(xx, playerFeetOnY, zz);
        BlockState state = player.level().getBlockState(pos);
        Block b = state.getBlock();
        if (!state.isAir() && !(b instanceof LiquidBlock))
        {
            double blockYmax;
            if (b == GCBlocks.platform)
                blockYmax = playerFeetOnY + 1.0D;
            else
                blockYmax = playerFeetOnY + state.getShape(player.level(), pos).max(net.minecraft.core.Direction.Axis.Y);
            if (player.getBoundingBox().minY - blockYmax < 0.01D && player.getBoundingBox().minY - blockYmax > -0.5D)
            {
                player.setOnGround(true);
                if (player.getBoundingBox().minY - blockYmax > 0D)
                {
                    player.setPos(player.getX(), player.getY() + blockYmax - player.getBoundingBox().minY, player.getZ());
                }
                else
                {
                    boolean intersects = state.getCollisionShape(player.level(), pos).toAabbs().stream()
                        .anyMatch(box -> box.move(pos).intersects(player.getBoundingBox()));
                    if (intersects)
                    {
                        player.setPos(player.getX(), player.getY() + blockYmax - player.getBoundingBox().minY, player.getZ());
                    }
                }
                return false;
            }
        }
        return true;
    }

    private boolean testFreefall(LocalPlayer p, boolean flag)
    {
        Level world = p.level();
        if (!GCOrbit.isZeroGravity(world))
        {
            return false;
        }
        if (NeoForge.EVENT_BUS.post(new ZeroGravityEvent.InFreefall(p)).isCanceled())
        {
            return false;
        }
        if (this.pjumpticks > 0 || (stats.isSsOnGroundLast() && p.input.keyPresses.jump()))
        {
            return false;
        }

        if (p.getVehicle() != null)
        {
            Entity e = p.getVehicle();
            if (e instanceof EntitySpaceshipBase)
            {
                return ((EntitySpaceshipBase) e).getLaunched();
            }
            if (e instanceof EntityLanderBase)
            {
                return false;
            }
            // TODO: should check whether lander has landed (whatever that
            // means)
            // TODO: could check other ridden entities - every entity should
            // have its own freefall check :(
        }

        // This is an "on the ground" check
        if (!flag)
        {
            return false;
        } else
        {
            float rY = p.getYRot() % 360F;
            double zreach = 0D;
            double xreach = 0D;
            if (rY < 80F || rY > 280F)
            {
                zreach = 0.2D;
            }
            if (rY < 170F && rY > 10F)
            {
                xreach = 0.2D;
            }
            if (rY < 260F && rY > 100F)
            {
                zreach = -0.2D;
            }
            if (rY < 350F && rY > 190F)
            {
                xreach = -0.2D;
            }
            AABB playerReach = p.getBoundingBox().expandTowards(xreach, 0, zreach);

            boolean checkBlockWithinReach;
            SpinManager spinManager = SpinManager.get(world);
            if (spinManager != null)
            {
                checkBlockWithinReach = playerReach.maxX >= spinManager.ssBoundsMinX && playerReach.minX <= spinManager.ssBoundsMaxX && playerReach.maxY >= spinManager.ssBoundsMinY
                    && playerReach.minY <= spinManager.ssBoundsMaxY && playerReach.maxZ >= spinManager.ssBoundsMinZ && playerReach.minZ <= spinManager.ssBoundsMaxZ;
                // Player is somewhere within the space station boundaries
            } else
            {
                checkBlockWithinReach = true;
            }

            if (checkBlockWithinReach)
            {
                // Check if the player's bounding box is in the same block
                // coordinates as any non-vacuum block (including torches etc)
                // If so, it's assumed the player has something close enough to
                // grab onto, so is not in freefall
                // Note: breatheable air here means the player is definitely not
                // in freefall
                int xm = Mth.floor(playerReach.minX);
                int xx = Mth.floor(playerReach.maxX);
                int ym = Mth.floor(playerReach.minY);
                int yy = Mth.floor(playerReach.maxY);
                int zm = Mth.floor(playerReach.minZ);
                int zz = Mth.floor(playerReach.maxZ);
                for (int x = xm; x <= xx; x++)
                {
                    for (int y = ym; y <= yy; y++)
                    {
                        for (int z = zm; z <= zz; z++)
                        {
                            // Blocks.AIR is hard vacuum - we want to check for
                            // that, here
                            Block b = world.getBlockState(new BlockPos(x, y, z)).getBlock();
                            if (Blocks.AIR != b && GCBlocks.brightAir != b)
                            {
                                this.onWall = true;
                                return false;
                            }
                        }
                    }
                }
            }
        }

        /*
         * if (freefall) { //If that check didn't produce a result, see if the
         * player is inside the walls //TODO: could apply special weightless
         * movement here like Coriolis force - the player is inside the walls,
         * not touching them, and in a vacuum int quadrant = 0; double xd =
         * p.posX - this.spinCentreX; double zd = p.posZ - this.spinCentreZ; if
         * (xd<0) { if (xd<-Math.abs(zd)) { quadrant = 2; } else quadrant =
         * (zd<0) ? 3 : 1; } else if (xd>Math.abs(zd)) { quadrant = 0; } else
         * quadrant = (zd<0) ? 3 : 1; int ymin =
         * Mth.floor(p.boundingBox.minY)-1; int ymax =
         * Mth.floor(p.boundingBox.maxY); int xmin, xmax, zmin, zmax;
         * switch (quadrant) { case 0: xmin =
         * Mth.floor(p.boundingBox.maxX); xmax = this.ssBoundsMaxX - 1;
         * zmin = Mth.floor(p.boundingBox.minZ)-1; zmax =
         * Mth.floor(p.boundingBox.maxZ)+1; break; case 1: xmin =
         * Mth.floor(p.boundingBox.minX)-1; xmax =
         * Mth.floor(p.boundingBox.maxX)+1; zmin =
         * Mth.floor(p.boundingBox.maxZ); zmax = this.ssBoundsMaxZ - 1;
         * break; case 2: zmin = Mth.floor(p.boundingBox.minZ)-1; zmax =
         * Mth.floor(p.boundingBox.maxZ)+1; xmin = this.ssBoundsMinX;
         * xmax = Mth.floor(p.boundingBox.minX); break; case 3: default:
         * xmin = Mth.floor(p.boundingBox.minX)-1; xmax =
         * Mth.floor(p.boundingBox.maxX)+1; zmin = this.ssBoundsMinZ;
         * zmax = Mth.floor(p.boundingBox.minZ); break; } //This block
         * search could cost a lot of CPU (but client side) - maybe optimise
         * later BLOCKCHECK0: for(int x = xmin; x <= xmax; x++) for (int z =
         * zmin; z <= zmax; z++) for (int y = ymin; y <= ymax; y++) if
         * (Blocks.AIR != this.worldProvider.world.getBlock(x, y, z)) { freefall
         * = false; break BLOCKCHECK0; } }
         */

        this.onWall = false;
        return true;
    }

    public void setupFreefallPre(LocalPlayer p)
    {
        double dY = p.getDeltaMovement().y - pPrevMotionY;
        jetpackBoost = 0F;
        pPrevdY = dY;
        pPrevMotionX = p.getDeltaMovement().x;
        pPrevMotionY = p.getDeltaMovement().y;
        pPrevMotionZ = p.getDeltaMovement().z;
    }

    public void freefallMotion(LocalPlayer p)
    {
        boolean jetpackUsed = false;
        double dX = p.getDeltaMovement().x - pPrevMotionX;
        double dY = p.getDeltaMovement().y - pPrevMotionY;
        double dZ = p.getDeltaMovement().z - pPrevMotionZ;

        double posOffsetX = -p.getDeltaMovement().x;
        double posOffsetY = -p.getDeltaMovement().y;
        if (posOffsetY == -TransformerHooks.getGravityForEntity(p))
            posOffsetY = 0;
        double posOffsetZ = -p.getDeltaMovement().z;
        // if (p.getAbilities().flying)

        GCPlayerStatsClient stats = GCPlayerStatsClient.get(p);
        /// Undo whatever vanilla tried to do to our y motion
        if (dY < 0D && p.getDeltaMovement().y != 0.0D)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, pPrevMotionY));
        } else if (dY > 0.01D && stats.isInFreefallLast())
        {
            // Impulse upwards - it's probably a jetpack from another mod
            if (dX < 0.01D && dZ < 0.01D)
            {
                float pitch = p.getXRot() / Constants.RADIANS_TO_DEGREES;
                jetpackBoost = (float) dY * Mth.cos(pitch) * 0.1F;
                float factor = 1 + Mth.sin(pitch) / 5;
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (dY * factor)));
                jetpackUsed = true;
            } else
            {
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (dY / 2)));
            }
        }

        p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x - (dX)));
//        p.motionY -= dY;    //Enabling this will disable jetpacks
        p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z - (dZ)));

        float forwardInput = p.input.getMoveVector().y;
        if (forwardInput != 0)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x - (forwardInput * Mth.sin(p.getYRot() / Constants.RADIANS_TO_DEGREES) / (ConfigManagerCore.hardMode ? 600F : 200F))));
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z + (forwardInput * Mth.cos(p.getYRot() / Constants.RADIANS_TO_DEGREES) / (ConfigManagerCore.hardMode ? 600F : 200F))));
        }

        if (jetpackBoost != 0)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x - (jetpackBoost * Mth.sin(p.getYRot() / Constants.RADIANS_TO_DEGREES))));
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z + (jetpackBoost * Mth.cos(p.getYRot() / Constants.RADIANS_TO_DEGREES))));
        }

        if (p.input.keyPresses.shift())
        {
            if (!sneakLast)
            {
//              posOffsetY += 0.0268;
                sneakLast = true;
            }
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (ConfigManagerCore.hardMode ? 0.002D : 0.0032D)));
        } else if (sneakLast)
        {
            sneakLast = false;
//          posOffsetY -= 0.0268;
        }

        if (!jetpackUsed && p.input.keyPresses.jump())
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y + (ConfigManagerCore.hardMode ? 0.002D : 0.0032D)));
        }

        float speedLimit = ConfigManagerCore.hardMode ? 0.9F : 0.7F;

        if (p.getDeltaMovement().x > speedLimit)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, speedLimit));
        }
        if (p.getDeltaMovement().x < -speedLimit)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -speedLimit));
        }
        if (p.getDeltaMovement().y > speedLimit)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, speedLimit));
        }
        if (p.getDeltaMovement().y < -speedLimit)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -speedLimit));
        }
        if (p.getDeltaMovement().z > speedLimit)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, speedLimit));
        }
        if (p.getDeltaMovement().z < -speedLimit)
        {
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, -speedLimit));
        }
        pPrevMotionX = p.getDeltaMovement().x;
        pPrevMotionY = p.getDeltaMovement().y;
        pPrevMotionZ = p.getDeltaMovement().z;
        p.move(MoverType.SELF, p.getDeltaMovement().add(posOffsetX, posOffsetY, posOffsetZ));
    }

    /*
     * double dyaw = p.rotationYaw - p.prevRotationYaw; p.rotationYaw -= dyaw *
     * 0.8D; double dyawh = p.rotationYawHead - p.prevRotationYawHead;
     * p.rotationYawHead -= dyawh * 0.8D; while (p.rotationYaw > 360F) {
     * p.rotationYaw -= 360F; } while (p.rotationYaw < 0F) { p.rotationYaw +=
     * 360F; } while (p.rotationYawHead > 360F) { p.rotationYawHead -= 360F; }
     * while (p.rotationYawHead < 0F) { p.rotationYawHead += 360F; }
     */

    public void updateFreefall(Player p)
    {
        pPrevMotionX = p.getDeltaMovement().x;
        pPrevMotionY = p.getDeltaMovement().y;
        pPrevMotionZ = p.getDeltaMovement().z;
    }

    public void preVanillaMotion(LocalPlayer p)
    {
        this.setupFreefallPre(p);
        stats.setSsOnGroundLast(p.onGround());
    }

    public void postVanillaMotion(LocalPlayer p)
    {
        Level world = p.level();
        if (!GCOrbit.isZeroGravity(world))
        {
            return;
        }
        if (NeoForge.EVENT_BUS.post(new ZeroGravityEvent.Motion(p)).isCanceled())
        {
            return;
        }

        boolean freefall = stats.isInFreefall();
        freefall = this.testFreefall(p, freefall);
        stats.setInFreefall(freefall);
        stats.setInFreefallFirstCheck(true);

        SpinManager spinManager = stats.getPlatformControlled() ? null : SpinManager.get(world);
        boolean doCentrifugal = spinManager != null;

        if (freefall)
        {
            this.pjumpticks = 0;
            // Reverse effects of deceleration
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x / (0.91F)));
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z / (0.91F)));
            p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y / (0.9800000190734863D)));

            if (spinManager != null)
            {
                doCentrifugal = spinManager.updatePlayerForSpin(p, 1F);
            }

            // Do freefall motion
            if (!p.isCreative())
            {
                this.freefallMotion(p);
            } else
            {
                p.getAbilities().flying = true;
                // Half the normal acceleration in Creative mode
                double dx = p.getDeltaMovement().x - this.pPrevMotionX;
                double dy = p.getDeltaMovement().y - this.pPrevMotionY;
                double dz = p.getDeltaMovement().z - this.pPrevMotionZ;
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, p.getDeltaMovement().x - (dx / 2)));
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (dy / 2)));
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, p.getDeltaMovement().z - (dz / 2)));

                if (p.getDeltaMovement().x > 1.2F)
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, 1.2F));
                }
                if (p.getDeltaMovement().x < -1.2F)
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -1.2F));
                }
                if (p.getDeltaMovement().y > 0.7F)
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0.7F));
                }
                if (p.getDeltaMovement().y < -0.7F)
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -0.7F));
                }
                if (p.getDeltaMovement().z > 1.2F)
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, 1.2F));
                }
                if (p.getDeltaMovement().z < -1.2F)
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, -1.2F));
                }
            }
            // TODO: Think about endless drift?
            // Player may run out of oxygen - that will kill the player
            // eventually if can't get back to SS
            // Could auto-kill + respawn the player if floats too far away
            // (config option whether to lose items or not)
            // But we want players to be able to enjoy the view of the spinning
            // space station from the outside
            // Arm and leg movements could start tumbling the player?
        } else
        // Not freefall - within arm's length of something or jumping
        {
            double dy = p.getDeltaMovement().y - this.pPrevMotionY;
            // if (p.motionY < 0 && this.pPrevMotionY >= 0) p.posY -= p.motionY;
            // if (p.motionY != 0) p.motionY = this.pPrevMotionY;
            if (p.input.keyPresses.jump())
            {
                if ((p.onGround() || stats.isSsOnGroundLast()) && !p.isCreative())
                {
                    if (this.pjumpticks < 25)
                        this.pjumpticks++;
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (dy)));
                } else
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y + (0.015D)));
                    if (this.pjumpticks == 0)
                    {
                        p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (dy)));
                    }
                }
            } else if (this.pjumpticks > 0)
            {
                p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y + (0.0145D * this.pjumpticks)));
                this.pjumpticks = 0;
            } else if (p.input.keyPresses.shift())
            {
                if (!p.onGround())
                {
                    p.setDeltaMovement(p.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, p.getDeltaMovement().y - (0.015D)));
                }
                this.pjumpticks = 0;
            }
        }

        // Artificial gravity
        if (doCentrifugal && !p.onGround())
        {
            spinManager.applyCentrifugalForce(p);
        }

        this.pPrevMotionX = p.getDeltaMovement().x;
        this.pPrevMotionY = p.getDeltaMovement().y;
        this.pPrevMotionZ = p.getDeltaMovement().z;
    }

    /**
     * Used for non-player entities in ZeroGDimensions
     */
    public static boolean testEntityFreefall(Level worldObj, AABB entityBoundingBox)
    {
        // Check if the entity's bounding box is in the same block coordinates
        // as any non-vacuum block (including torches etc)
        // If so, it's assumed the entity has something close enough to catch
        // onto, so is not in freefall
        // Note: breatheable air here means the entity is definitely not in
        // freefall
        int xmx = Mth.floor(entityBoundingBox.maxX + 0.2D);
        int ym = Mth.floor(entityBoundingBox.minY - 0.1D);
        int yy = Mth.floor(entityBoundingBox.maxY + 0.1D);
        int zm = Mth.floor(entityBoundingBox.minZ - 0.2D);
        int zz = Mth.floor(entityBoundingBox.maxZ + 0.2D);
        if (ym < 0)
            ym = 0;
        if (yy > 255)
            yy = 255;

        for (int x = Mth.floor(entityBoundingBox.minX - 0.2D); x <= xmx; x++)
        {
            for (int z = zm; z <= zz; z++)
            {
                if (!worldObj.hasChunkAt(new BlockPos(x, 0, z)))
                    continue;

                for (int y = ym; y <= yy; y++)
                {
                    if (Blocks.AIR != worldObj.getBlockState(new BlockPos(x, y, z)).getBlock())
                    {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Call this on every freefalling non-player entity in a dimension either at
     * the end of the world tick (ideal) or else during the start of the next
     * world tick (e.g. during updateWeather())
     * 
     * May require iteration through the world's loadedEntityList See
     * SpinManager.updateSpin() for an example
     * 
     * @param e
     */
    public static void tickFreefallEntity(Entity e)
    {
        // Undo deceleration applied at the end of the previous tick
        boolean warnLog = false;
        if (e instanceof LivingEntity)
        {
            if (!NeoForge.EVENT_BUS.post(new ZeroGravityEvent.InFreefall((LivingEntity) e)).isCanceled())
            {
                var movement = e.getDeltaMovement();
                e.setDeltaMovement(movement.x / (double) 0.91F, movement.y, movement.z / (double) 0.91F);
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, e.getDeltaMovement().y / ((e instanceof Ghast) ? 0.91F : 0.9800000190734863D)));

                if (e.getDeltaMovement().x > 10D)
                {
                    warnLog = true;
                    e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, 10D));
                } else if (e.getDeltaMovement().x < -10D)
                {
                    warnLog = true;
                    e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -10D));
                }
                if (e.getDeltaMovement().y > 10D)
                {
                    warnLog = true;
                    e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 10D));
                } else if (e.getDeltaMovement().y < -10D)
                {
                    warnLog = true;
                    e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -10D));
                }
                if (e.getDeltaMovement().z > 10D)
                {
                    warnLog = true;
                    e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, 10D));
                } else if (e.getDeltaMovement().z < -10D)
                {
                    warnLog = true;
                    e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, -10D));
                }
            }
        } else if (e instanceof FallingBlockEntity)
        {
            e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, e.getDeltaMovement().y / (0.9800000190734863D)));
            // e.motionY += 0.03999999910593033D;
            // e.posY += 0.03999999910593033D;
            // e.lastTickPosY += 0.03999999910593033D;
            if (e.getDeltaMovement().y > 10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 10D));
            } else if (e.getDeltaMovement().y < -10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -10D));
            }
        } else
        {
            e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, e.getDeltaMovement().x / (0.9800000190734863D)));
            e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, e.getDeltaMovement().y / (0.9800000190734863D)));
            e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, e.getDeltaMovement().z / (0.9800000190734863D)));

            if (e.getDeltaMovement().x > 10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, 10D));
            } else if (e.getDeltaMovement().x < -10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.X, -10D));
            }
            if (e.getDeltaMovement().y > 10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 10D));
            } else if (e.getDeltaMovement().y < -10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, -10D));
            }
            if (e.getDeltaMovement().z > 10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, 10D));
            } else if (e.getDeltaMovement().z < -10D)
            {
                warnLog = true;
                e.setDeltaMovement(e.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Z, -10D));
            }
        }

        if (warnLog)
            GalacticraftCore.logger.debug(e.getName() + " moving too fast");
    }
}
