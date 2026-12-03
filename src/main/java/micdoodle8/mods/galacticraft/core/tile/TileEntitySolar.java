/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.util.SolarEnvironment;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;


import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.transmission.NetworkType;
import micdoodle8.mods.galacticraft.api.transmission.tile.IConnector;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti.EnumBlockMultiType;
import micdoodle8.mods.galacticraft.core.blocks.BlockSolar;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseUniversalElectricalSource;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;

public class TileEntitySolar extends TileBaseUniversalElectricalSource implements IMultiBlock, IDisableableMachine, IInventoryDefaults, WorldlyContainer, IConnector
{

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state)
    {
        this.onDestroy(this);
        super.preRemoveSideEffects(pos, state);
    }


    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int              solarStrength      = 0;
    public float            targetAngle;
    public float            currentAngle;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean          disabled           = false;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int              disableCooldown    = 0;
    public static final int MAX_GENERATE_WATTS = 200;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int              generateWatts      = 0;

    private boolean         initialised        = false;
    private boolean         initialisedMulti   = false;
    private AABB   renderAABB;

    public TileEntitySolar(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.SOLAR_PANEL.get(), pos, state,
            state.getValue(BlockSolar.TYPE) == BlockSolar.EnumSolarType.ADVANCED_SOLAR
                ? "container.solaradvanced.name" : "container.solarbasic.name");
        int tier = state.getValue(BlockSolar.TYPE) == BlockSolar.EnumSolarType.ADVANCED_SOLAR ? 2 : 1;
        this.storage.setMaxExtract(TileEntitySolar.MAX_GENERATE_WATTS);
        this.storage.setMaxReceive(TileEntitySolar.MAX_GENERATE_WATTS);
        if (tier == 2)
        {
            this.storage.setCapacity(30000);
        }
        this.setTierGC(tier);
        this.initialised = true;
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        if (!this.initialised)
        {
            int metadata = LegacyBlockMetadata.metadata(this.getBlockState());
            if (metadata >= BlockSolar.ADVANCED_METADATA)
            {
                this.storage.setCapacity(30000);
                this.setTierGC(2);
            }
            this.initialised = true;
        }

        if (!this.initialisedMulti)
        {
            this.initialisedMulti = this.initialiseMultiTiles(this.getBlockPos(), this.getLevel());
        }

        if (!this.getLevel().isClientSide())
        {
            this.receiveEnergyGC(null, this.generateWatts, false);
        }

        super.update();

        if (!this.getLevel().isClientSide())
        {
            this.recharge(this.getInventory().get(0));

            if (this.disableCooldown > 0)
            {
                this.disableCooldown--;
            }

            if (!this.getDisabled(0) && this.ticks % 20 == 0)
            {
                this.solarStrength = 0;

                if (this.getLevel().isBrightOutside() && (SolarEnvironment.isGalacticraftDimension(this.getLevel()) || !this.getLevel().isRaining() && !this.getLevel().isThundering()))
                {
                    double distance = 100.0D;
                    double sinA = -Math.sin((this.currentAngle - 77.5D) / Constants.RADIANS_TO_DEGREES_D);
                    double cosA = Math.abs(Math.cos((this.currentAngle - 77.5D) / Constants.RADIANS_TO_DEGREES_D));

                    for (int x = -1; x <= 1; x++)
                    {
                        for (int z = -1; z <= 1; z++)
                        {
                            if (this.tierGC == 1)
                            {
                                if (this.getLevel().canSeeSky(this.getBlockPos().offset(x, 2, z)))
                                {
                                    boolean valid = true;

                                    for (int y = this.getBlockPos().getY() + 3; y < 256; y++)
                                    {
                                        BlockState state = this.getLevel().getBlockState(new BlockPos(this.getBlockPos().getX() + x, y, this.getBlockPos().getZ() + z));

                                        if (state.isSolidRender())
                                        {
                                            valid = false;
                                            break;
                                        }
                                    }

                                    if (valid)
                                    {
                                        this.solarStrength++;
                                    }
                                }
                            } else
                            {
                                boolean valid = true;

                                BlockVec3 blockVec = new BlockVec3(this).translate(x, 3, z);
                                for (double d = 0.0D; d < distance; d++)
                                {
                                    BlockVec3 blockAt = blockVec.clone().translate((int) (d * sinA), (int) (d * cosA), 0);
                                    BlockState state = blockAt.getBlockState(this.getLevel());

                                    if (state == null)
                                    {
                                        break;
                                    }

                                    if (state.isSolidRender())
                                    {
                                        valid = false;
                                        break;
                                    }
                                }

                                if (valid)
                                {
                                    this.solarStrength++;
                                }
                            }
                        }
                    }
                }
            }
        }

        float sunAngle = WorldUtil.sunAngle(this.getLevel()) - 0.7845194F;
        float celestialAngle = (sunAngle < 0.0F ? sunAngle + 1.0F : sunAngle) * 360.0F;
        if (!(SolarEnvironment.isOrbitLevel(this.getLevel())))
            celestialAngle += 12.5F;
        if (SolarEnvironment.isVenus(this.getLevel()))
            celestialAngle = 180F - celestialAngle;
        celestialAngle %= 360;
        boolean isDaytime = this.getLevel().isBrightOutside() && (celestialAngle < 180.5F || celestialAngle > 359.5F) || SolarEnvironment.isOrbitLevel(this.getLevel());

        if (this.tierGC == 1)
        {
            if (!isDaytime || this.getLevel().isRaining() || this.getLevel().isThundering())
            {
                this.targetAngle = 77.5F + 180.0F;
            } else
            {
                this.targetAngle = 77.5F;
            }
        } else
        {
            if (!isDaytime || this.getLevel().isRaining() || this.getLevel().isThundering())
            {
                this.targetAngle = 77.5F + 180F;
            } else if (celestialAngle > 27.5F && celestialAngle < 152.5F)
            {
                float difference = this.targetAngle - celestialAngle + 12.5F;

                this.targetAngle -= difference / 20.0F;
            } else if (celestialAngle <= 27.5F || celestialAngle > 270F)
            {
                this.targetAngle = 15F;
            } else if (celestialAngle >= 152.5F)
            {
                this.targetAngle = 140F;
            }
        }

        float difference = this.targetAngle - this.currentAngle;

        this.currentAngle += difference / 20.0F;

        if (!this.getLevel().isClientSide())
        {
            int generated = this.getGenerate();
            if (generated > 0)
            {
                this.generateWatts = Math.min(Math.max(generated, 0), TileEntitySolar.MAX_GENERATE_WATTS);
            } else
            {
                this.generateWatts = 0;
            }
        }

        this.produce();
    }

    protected boolean initialiseMultiTiles(BlockPos pos, Level world)
    {
        // Client can create its own fake blocks and tiles - no need for
        // networking in 1.8+
        if (world.isClientSide())
            this.onCreate(world, pos);

        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(pos, positions);
        boolean result = true;
        for (BlockPos vecToAdd : positions)
        {
            BlockEntity tile = world.getBlockEntity(vecToAdd);
            if (tile instanceof TileEntityMulti)
            {
                ((TileEntityMulti) tile).mainBlockPosition = pos;
            } else
            {
                result = false;
            }
        }
        return result;
    }

    public int getGenerate()
    {
        if (this.getDisabled(0))
        {
            return 0;
        }

        float sunAngle = WorldUtil.sunAngle(this.getLevel()) - 0.784690560F;
        float celestialAngle = (sunAngle < 0.0F ? sunAngle + 1.0F : sunAngle) * 360.0F;
        if (!(SolarEnvironment.isOrbitLevel(this.getLevel())))
            celestialAngle += 12.5F;

        if (SolarEnvironment.isVenus(this.getLevel()))
            celestialAngle = 180F - celestialAngle;
        celestialAngle %= 360F;

        float difference = (180.0F - Math.abs((this.currentAngle + 12.5F) % 180F - celestialAngle)) / 180.0F;

        return Mth.floor(0.01F * difference * difference * (this.solarStrength * (Math.abs(difference) * 500.0F)) * this.getSolarBoost());
    }

    public float getSolarBoost()
    {
        return SolarEnvironment.generationMultiplier(this.getLevel(), this.getBlockPos());
    }

    @Override
    public boolean onActivated(Player entityPlayer)
    {
        if (entityPlayer instanceof net.minecraft.server.level.ServerPlayer player)
        {
            micdoodle8.mods.galacticraft.core.GCMachineMenus.openSolar(player, this);
        }
        return true;
    }

    @Override
    public void onCreate(Level world, BlockPos placedPosition)
    {
        List<BlockPos> positions = new LinkedList<>();
        this.getPositions(placedPosition, positions);
        if (positions.size() > 0)
        {
            ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions.get(0), placedPosition, EnumBlockMultiType.SOLAR_PANEL_0.getMeta());
            positions.remove(0);
        }
        ((BlockMulti) GCBlocks.fakeBlock).makeFakeBlock(world, positions, placedPosition, this.getMultiType());
    }

    @Override
    public BlockMulti.EnumBlockMultiType getMultiType()
    {
        return (this.getTierGC() == 1) ? EnumBlockMultiType.SOLAR_PANEL_1 : EnumBlockMultiType.SOLAR_PANEL_0;
    }

    @Override
    public void getPositions(BlockPos placedPosition, List<BlockPos> positions)
    {
        int buildHeight = this.getLevel().getMaxY();
        int y = placedPosition.getY() + 1;
        if (y > buildHeight)
        {
            return;
        }
        positions.add(new BlockPos(placedPosition.getX(), y, placedPosition.getZ()));

        y++;
        if (y > buildHeight)
        {
            return;
        }
        for (int x = -1; x < 2; x++)
        {
            for (int z = -1; z < 2; z++)
            {
                positions.add(new BlockPos(placedPosition.getX() + x, y, placedPosition.getZ() + z));
            }
        }
    }

    @Override
    public void onDestroy(BlockEntity callingBlock)
    {
        final BlockPos thisBlock = getBlockPos();
        List<BlockPos> positions = new ArrayList<>();
        this.getPositions(thisBlock, positions);

        for (BlockPos pos : positions)
        {
            BlockState stateAt = this.getLevel().getBlockState(pos);

            if (stateAt.getBlock() == GCBlocks.fakeBlock)
            {
                EnumBlockMultiType type = stateAt.getValue(BlockMulti.MULTI_TYPE);
                if ((type == EnumBlockMultiType.SOLAR_PANEL_0 || type == EnumBlockMultiType.SOLAR_PANEL_1))
                {
                    if (this.getLevel().isClientSide() && this.getLevel().getRandom().nextDouble() < 0.1D)
                    {
                        this.getLevel().levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(this.getBlockState()));
                    }

                    this.getLevel().removeBlock(pos, false);
                }
            }
        }

        BlockUtil.destroyIfStillPlaced(this, true);
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.storage.setCapacity(nbt.getFloatOr("maxEnergy", 0.0F));
        this.currentAngle = nbt.getFloatOr("currentAngle", 0.0F);
        this.targetAngle = nbt.getFloatOr("targetAngle", 0.0F);
        this.disabled = nbt.getBooleanOr("disabled", false);
        this.disableCooldown = nbt.getIntOr("disabledCooldown", 0);

        this.initialised = false;
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putFloat("maxEnergy", this.getMaxEnergyStoredGC());
        nbt.putFloat("currentAngle", this.currentAngle);
        nbt.putFloat("targetAngle", this.targetAngle);
        nbt.putInt("disabledCooldown", this.disableCooldown);
        nbt.putBoolean("disabled", this.getDisabled(0));

    }

    /*
     * @Override public float getRequest(EnumFacing direction) { return 0; }
     */

    @Override
    public EnumSet<Direction> getElectricalInputDirections()
    {
        return EnumSet.noneOf(Direction.class);
    }

    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockSolar)
        {
            return state.getValue(BlockSolar.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public EnumSet<Direction> getElectricalOutputDirections()
    {
        return EnumSet.of(byIndex());
    }

    @Override
    public Direction getElectricOutputDirection()
    {
        return this.byIndex();
    }

    @Override
    public AABB getRenderBoundingBox()
    {
        if (this.renderAABB == null)
        {
            this.renderAABB = new AABB(getBlockPos().getX() - 1, getBlockPos().getY(), getBlockPos().getZ() - 1, getBlockPos().getX() + 2, getBlockPos().getY() + 4, getBlockPos().getZ() + 2);
        }
        return this.renderAABB;
    }

    public double getMaxRenderDistanceSquared()
    {
        return Constants.RENDERDISTANCE_LONG;
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        if (this.disableCooldown == 0)
        {
            this.disabled = disabled;
            this.disableCooldown = 20;
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        return this.disabled;
    }

    public int getScaledElecticalLevel(int i)
    {
        return (int) Math.floor(this.getEnergyStoredGC() * i / this.getMaxEnergyStoredGC());
    }

    @Override
    public int getMaxStackSize()
    {
        return 1;
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[] {0};
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack itemstack, Direction side)
    {
        return slotID == 0;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemstack)
    {
        return slotID == 0 && ItemElectricBase.isElectricItem(itemstack);
    }

    //    @Override
    //    public boolean hasCapability(Capability<?> cap, EnumFacing side)
    //    {
    //        if (cap == Capabilities.ENERGY_OUTPUTTER_CAPABILITY && this.canOutputEnergy(side))
    //        {
    //            return true;
    //        }
    //
    //        return super.hasCapability(cap, side);
    //    }
    //
    //    @Override
    //    public <T> T getCapability(Capability<T> cap, EnumFacing side)
    //    {
    //        if (CompatibilityManager.isMekanismLoaded())
    //        {
    //            if (cap != null && (cap == EnergyUtil.mekCableOutput))
    //            {
    //                return Capabilities.ENERGY_OUTPUTTER_CAPABILITY.cast(this);
    //            }
    //        }
    //
    //        return super.getCapability(cap, side);
    //    }

    @Override
    public boolean canConnect(Direction direction, NetworkType type)
    {
        if (direction == null || type != NetworkType.POWER)
        {
            return false;
        }

        return direction == this.getElectricOutputDirection();
    }
}
