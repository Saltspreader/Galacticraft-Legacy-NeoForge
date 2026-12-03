/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import java.util.HashSet;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import micdoodle8.mods.galacticraft.core.compat.transfer.items.ItemHandlerHelper;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.items.ItemEmergencyKit;


public class TileEntityEmergencyBox extends BlockEntity
{

    private static final float SPEED = 4F;
    public float angleA = 0F;
    public float angleB = 0F;
    public float angleC = 0F;
    public float angleD = 0F;
    public float lastAngleA = 0F;
    public float lastAngleB = 0F;
    public float lastAngleC = 0F;
    public float lastAngleD = 0F;

    private boolean openN = false;
    private boolean openW = false;
    private boolean openS = false;
    private boolean openE = false;
    private int cooldown = 0;

    private HashSet<BlockVec3> airToRestore = new HashSet<>();
    private boolean activated = false;
    private Vec3 vec3Centre;
    private Vec3 thisVec3;
    private AABB mobsAABB;

    public TileEntityEmergencyBox(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.EMERGENCY_BOX.get(), pos, state);
    }

    public void update()
    {
        if (!this.activated)
        {
            this.activated = true;
            if (this.getLevel() instanceof ServerLevel)
            {
                this.setLightBlocks();
            }
            this.thisVec3 = new Vec3(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ());
            this.vec3Centre = new Vec3(this.getBlockPos().getX() + 0.5D, this.getBlockPos().getY() + 0.5D, this.getBlockPos().getZ() + 0.5D);
            this.mobsAABB = new AABB(this.getBlockPos().getX() - 14, this.getBlockPos().getY() - 7, this.getBlockPos().getZ() - 14, this.getBlockPos().getX() + 14, this.getBlockPos().getY() + 7, this.getBlockPos().getZ() + 14);
        }

        if (this.getLevel().isClientSide())
        {
            if (this.openN && this.angleA < 90F)
            {
                this.lastAngleA = this.angleA;
                this.angleA += SPEED;
                if (this.angleA > 90F)
                    this.angleA = 90F;
            }
            if (this.openW && this.angleB < 90F)
            {
                this.lastAngleB = this.angleB;
                this.angleB += SPEED;
                if (this.angleB > 90F)
                    this.angleB = 90F;
            }
            if (this.openS && this.angleC < 90F)
            {
                this.lastAngleC = this.angleC;
                this.angleC += SPEED;
                if (this.angleC > 90F)
                    this.angleC = 90F;
            }
            if (this.openE && this.angleD < 90F)
            {
                this.lastAngleD = this.angleD;
                this.angleD += SPEED;
                if (this.angleD > 90F)
                    this.angleD = 90F;
            }

            if (!this.openN && this.angleA > 0F)
            {
                this.lastAngleA = this.angleA;
                this.angleA -= SPEED;
                if (this.angleA < 0F)
                    this.angleA = 0F;
            }
            if (!this.openW && this.angleB > 0F)
            {
                this.lastAngleB = this.angleB;
                this.angleB -= SPEED;
                if (this.angleB < 0F)
                    this.angleB = 0F;
            }
            if (!this.openS && this.angleC > 0F)
            {
                this.lastAngleC = this.angleC;
                this.angleC -= SPEED;
                if (this.angleC < 0F)
                    this.angleC = 0F;
            }
            if (!this.openE && this.angleD > 0F)
            {
                this.lastAngleD = this.angleD;
                this.angleD -= SPEED;
                if (this.angleD < 0F)
                    this.angleD = 0F;
            }
        } else
        {
            if (this.cooldown > 0)
            {
                this.cooldown--;
            }

            boolean updateRequired = false;
            if (this.openN)
            {
                boolean clash = false;
                BlockPos testPos = this.getBlockPos().north(1);
                BlockState bs = this.getLevel().getBlockState(testPos);
                if (!(bs.getBlock() instanceof AirBlock))
                {
                    if (bs.isSolidRender())
                    {
                        clash = true;
                    } else
                    {
                        AABB check = new AABB(0.125D, 0.125D, 11 / 16D, 0.875D, 0.875D, 1D);
                        clash = Shapes.joinIsNotEmpty(Shapes.create(check), bs.getCollisionShape(this.getLevel(), testPos), BooleanOp.AND);
                    }
                }
                if (clash)
                {
                    this.openN = false;
                    updateRequired = true;
                }
            }
            if (this.openS)
            {
                boolean clash = false;
                BlockPos testPos = this.getBlockPos().south(1);
                BlockState bs = this.getLevel().getBlockState(testPos);
                if (!(bs.getBlock() instanceof AirBlock))
                {
                    if (bs.isSolidRender())
                    {
                        clash = true;
                    } else
                    {
                        AABB check = new AABB(0.125D, 0.125D, 0D, 0.875D, 0.875D, 5 / 16D);
                        clash = Shapes.joinIsNotEmpty(Shapes.create(check), bs.getCollisionShape(this.getLevel(), testPos), BooleanOp.AND);
                    }
                }
                if (clash)
                {
                    this.openS = false;
                    updateRequired = true;
                }
            }
            if (this.openW)
            {
                boolean clash = false;
                BlockPos testPos = this.getBlockPos().west(1);
                BlockState bs = this.getLevel().getBlockState(testPos);
                if (!(bs.getBlock() instanceof AirBlock))
                {
                    if (bs.isSolidRender())
                    {
                        clash = true;
                    } else
                    {
                        AABB check = new AABB(11 / 16D, 0.125D, 0.125D, 1D, 0.875D, 0.875D);
                        clash = Shapes.joinIsNotEmpty(Shapes.create(check), bs.getCollisionShape(this.getLevel(), testPos), BooleanOp.AND);
                    }
                }
                if (clash)
                {
                    this.openW = false;
                    updateRequired = true;
                }
            }
            if (this.openE)
            {
                boolean clash = false;
                BlockPos testPos = this.getBlockPos().east(1);
                BlockState bs = this.getLevel().getBlockState(testPos);
                if (!(bs.getBlock() instanceof AirBlock))
                {
                    if (bs.isSolidRender())
                    {
                        clash = true;
                    } else
                    {
                        AABB check = new AABB(0D, 0.125D, 0.125D, 5 / 16D, 0.875D, 0.875D);
                        clash = Shapes.joinIsNotEmpty(Shapes.create(check), bs.getCollisionShape(this.getLevel(), testPos), BooleanOp.AND);
                    }
                }
                if (clash)
                {
                    this.openE = false;
                    updateRequired = true;
                }
            }

            if (updateRequired)
            {
                this.updateClients();
            }

            if (this.getLevel().getRandom().nextInt(15) == 0)
            {
                this.scareMobs();
            }
        }
    }

    private void scareMobs()
    {
        List<PathfinderMob> moblist = this.getLevel().getEntitiesOfClass(PathfinderMob.class, mobsAABB,
            entry -> entry instanceof Enemy && entry instanceof IEntityBreathable);
        if (!moblist.isEmpty())
        {
            for (PathfinderMob mob : moblist)
            {
                PathNavigation nav = mob.getNavigation();
                if (nav == null)
                {
                    continue;
                }

                Vec3 vecNewTarget = DefaultRandomPos.getPosAway(mob, 12, 5, vec3Centre);
                if (vecNewTarget == null)
                {
                    vecNewTarget = DefaultRandomPos.getPosAway(mob, 14, 7, vec3Centre);
                    if (vecNewTarget == null)
                        continue;
                }
                double distanceNew = vecNewTarget.distanceToSqr(thisVec3);
                double distanceCurrent = thisVec3.distanceToSqr(mob.position());
                if (distanceNew > distanceCurrent)
                {
                    Vec3 vecOldTarget = null;
                    if (nav.getPath() != null && !nav.getPath().isDone())
                    {
                        vecOldTarget = nav.getPath().getNextEntityPos(mob);
                    }
                    if (vecOldTarget == null || distanceCurrent > vecOldTarget.distanceToSqr(thisVec3))
                    {
                        nav.moveTo(vecNewTarget.x, vecNewTarget.y, vecNewTarget.z, 1.1D);
                    }
                }
            }
        }
    }

    public float getAngleA(float f)
    {
        float result = this.angleA + (this.angleA - this.lastAngleA) * f;
        if (result > 90F)
            result = 90F;
        if (result < 0F)
            result = 0F;
        return result;
    }

    public float getAngleB(float f)
    {
        float result = this.angleB + (this.angleB - this.lastAngleB) * f;
        if (result > 90F)
            result = 90F;
        if (result < 0F)
            result = 0F;
        return result;
    }

    public float getAngleC(float f)
    {
        float result = this.angleC + (this.angleC - this.lastAngleC) * f;
        if (result > 90F)
            result = 90F;
        if (result < 0F)
            result = 0F;
        return result;
    }

    public float getAngleD(float f)
    {
        float result = this.angleD + (this.angleD - this.lastAngleD) * f;
        if (result > 90F)
            result = 90F;
        if (result < 0F)
            result = 0F;
        return result;
    }

    public void click(Player player, Direction side, boolean kitted)
    {
        switch (side)
        {
            case NORTH:
                if (this.openN && this.cooldown == 0)
                {
                    if (kitted)
                    {
                        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(GCItems.emergencyKit), 0);
                        this.getLevel().setBlock(this.getBlockPos(), GCBlocks.emergencyBox.defaultBlockState(), 3);
                        break;
                    } else
                    {
                        ItemStack stack = player.getInventory().getSelectedItem();
                        if (!stack.isEmpty() && stack.getItem() instanceof ItemEmergencyKit)
                        {
                            player.getInventory().setItem(player.getInventory().getSelectedSlot(), ItemStack.EMPTY);
                            this.getLevel().setBlock(this.getBlockPos(), LegacyBlockMetadata.stateFor(GCBlocks.emergencyBox, 1), 3);
                            this.openW = false;
                            this.openS = false;
                            this.openE = false;
                        }
                    }
                }
                this.cooldown = 12;
                this.openN = !this.openN;
                this.updateClients();
                break;
            case WEST:
                if (this.openW && this.cooldown == 0)
                {
                    if (kitted)
                    {
                        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(GCItems.emergencyKit), 0);
                        this.getLevel().setBlock(this.getBlockPos(), GCBlocks.emergencyBox.defaultBlockState(), 3);
                        break;
                    } else
                    {
                        ItemStack stack = player.getInventory().getSelectedItem();
                        if (!stack.isEmpty() && stack.getItem() instanceof ItemEmergencyKit)
                        {
                            player.getInventory().setItem(player.getInventory().getSelectedSlot(), ItemStack.EMPTY);
                            this.getLevel().setBlock(this.getBlockPos(), LegacyBlockMetadata.stateFor(GCBlocks.emergencyBox, 1), 3);
                            this.openN = false;
                            this.openS = false;
                            this.openE = false;
                        }
                    }
                }
                this.cooldown = 12;
                this.openW = !this.openW;
                this.updateClients();
                break;
            case SOUTH:
                if (this.openS && this.cooldown == 0)
                {
                    if (kitted)
                    {
                        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(GCItems.emergencyKit), 0);
                        this.getLevel().setBlock(this.getBlockPos(), GCBlocks.emergencyBox.defaultBlockState(), 3);
                        break;
                    } else
                    {
                        ItemStack stack = player.getInventory().getSelectedItem();
                        if (!stack.isEmpty() && stack.getItem() instanceof ItemEmergencyKit)
                        {
                            player.getInventory().setItem(player.getInventory().getSelectedSlot(), ItemStack.EMPTY);
                            this.getLevel().setBlock(this.getBlockPos(), LegacyBlockMetadata.stateFor(GCBlocks.emergencyBox, 1), 3);
                            this.openN = false;
                            this.openW = false;
                            this.openE = false;
                        }
                    }
                }
                this.cooldown = 12;
                this.openS = !this.openS;
                this.updateClients();
                break;
            case EAST:
                if (this.openE && this.cooldown == 0)
                {
                    if (kitted)
                    {
                        ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(GCItems.emergencyKit), 0);
                        this.getLevel().setBlock(this.getBlockPos(), GCBlocks.emergencyBox.defaultBlockState(), 3);
                        break;
                    } else
                    {
                        ItemStack stack = player.getInventory().getSelectedItem();
                        if (!stack.isEmpty() && stack.getItem() instanceof ItemEmergencyKit)
                        {
                            player.getInventory().setItem(player.getInventory().getSelectedSlot(), ItemStack.EMPTY);
                            this.getLevel().setBlock(this.getBlockPos(), LegacyBlockMetadata.stateFor(GCBlocks.emergencyBox, 1), 3);
                            this.openN = false;
                            this.openW = false;
                            this.openS = false;
                        }
                    }
                }
                this.cooldown = 12;
                this.openE = !this.openE;
                this.updateClients();
                break;
            default:
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        int data = nbt.getIntOr("open", 0);
        this.openN = (data & 1) == 1;
        this.openW = (data & 2) == 2;
        this.openS = (data & 4) == 4;
        this.openE = (data & 8) == 8;
        if (this.getLevel() == null || !this.getLevel().isClientSide())
        {
            this.airToRestore.clear();
            ListTag airBlocks = nbt.read("air", ExtraCodecs.NBT).filter(ListTag.class::isInstance).map(ListTag.class::cast).orElseGet(ListTag::new);
            if (airBlocks.size() > 0)
            {
                for (int j = airBlocks.size() - 1; j >= 0; j--)
                {
                    CompoundTag tag1 = airBlocks.getCompoundOrEmpty(j);
                    if (tag1 != null)
                    {
                        this.airToRestore.add(BlockVec3.readFromNBT(tag1));
                    }
                }
            }
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        int data = (this.openN ? 1 : 0) + (this.openW ? 2 : 0) + (this.openS ? 4 : 0) + (this.openE ? 8 : 0);
        nbt.putInt("open", data);

        ListTag airBlocks = new ListTag();
        for (BlockVec3 vec : this.airToRestore)
        {
            CompoundTag tag = new CompoundTag();
            vec.writeToNBT(tag);
            airBlocks.add(tag);
        }
        nbt.store("air", ExtraCodecs.NBT, airBlocks);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        tag.putInt("open", (this.openN ? 1 : 0) | (this.openW ? 2 : 0) | (this.openS ? 4 : 0) | (this.openE ? 8 : 0));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void updateClients()
    {
        this.setChanged();
        if (this.getLevel() instanceof ServerLevel level)
        {
            BlockState state = this.getBlockState();
            level.sendBlockUpdated(this.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    private void brightenAir(BlockPos blockpos, BlockState newState)
    {
        if (this.getLevel().setBlock(blockpos, newState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE))
        {
            this.airToRestore.add(new BlockVec3(blockpos));
            this.setChanged();
        }
    }

    private void setDarkerAir(BlockVec3 vec)
    {
        BlockPos blockpos = vec.toBlockPos();
        Block b = this.getLevel().getBlockState(blockpos).getBlock();
        BlockState newState;
        if (b == GCBlocks.brightAir)
        {
            newState = Blocks.AIR.defaultBlockState();
        } else if (b == GCBlocks.brightBreatheableAir)
        {
            newState = GCBlocks.breatheableAir.defaultBlockState();
        } else
        {
            return;
        }

        this.getLevel().setBlock(blockpos, newState, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private void revertAir()
    {
        if (this.airToRestore.isEmpty())
            return;

        for (BlockVec3 vec : this.airToRestore)
        {
            this.setDarkerAir(vec);
        }
        this.airToRestore.clear();
        this.setChanged();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        if (this.getLevel() instanceof ServerLevel)
        {
            this.revertAir();
        }
        super.preRemoveSideEffects(pos, state);
    }

    private void setLightBlocks()
    {
        this.setLightBlock(new BlockPos(this.getBlockPos().getX() - 6, this.getBlockPos().getY(), this.getBlockPos().getZ()));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX() + 6, this.getBlockPos().getY(), this.getBlockPos().getZ()));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ() - 6));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ() + 6));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX() - 5, this.getBlockPos().getY(), this.getBlockPos().getZ() - 5));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX() - 5, this.getBlockPos().getY(), this.getBlockPos().getZ() + 5));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX() + 5, this.getBlockPos().getY(), this.getBlockPos().getZ() + 5));
        this.setLightBlock(new BlockPos(this.getBlockPos().getX() + 5, this.getBlockPos().getY(), this.getBlockPos().getZ() - 5));
    }

    private boolean setLightBlock(BlockPos blockPos)
    {
        BlockState bs = this.getLevel().getBlockState(blockPos);
        if (bs.getBlock() == Blocks.AIR)
        {
            this.brightenAir(blockPos, GCBlocks.brightAir.defaultBlockState());
            return true;
        } else if (bs.getBlock() == GCBlocks.breatheableAir)
        {
            this.brightenAir(blockPos, GCBlocks.brightBreatheableAir.defaultBlockState());
            return true;
        }

        blockPos = blockPos.above(1);
        bs = this.getLevel().getBlockState(blockPos);
        if (bs.getBlock() == Blocks.AIR)
        {
            this.brightenAir(blockPos, GCBlocks.brightAir.defaultBlockState());
            return true;
        } else if (bs.getBlock() == GCBlocks.breatheableAir)
        {
            this.brightenAir(blockPos, GCBlocks.brightBreatheableAir.defaultBlockState());
            return true;
        }

        return false;
    }
}
