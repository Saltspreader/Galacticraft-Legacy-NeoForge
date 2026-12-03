/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.tile;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
// import java.util.HashMap;
// import java.util.Map;
import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.entity.IDockable;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.tile.IFuelDock;
import micdoodle8.mods.galacticraft.api.tile.ILandingPadAttachable;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockLandingPadFull;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlockWithInventory;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPad;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import micdoodle8.mods.galacticraft.core.world.IChunkLoader;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars;
import micdoodle8.mods.galacticraft.planets.mars.network.PacketSimpleMars.EnumSimplePacketMars;
import micdoodle8.mods.miccore.Annotations.NetworkedField;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;

public class TileEntityLaunchController extends TileBaseElectricBlockWithInventory implements IChunkLoader, WorldlyContainer, ILandingPadAttachable
{

    public static final int WATTS_PER_TICK           = 1;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean          launchPadRemovalDisabled = true;
    private final Set<ChunkPos> forcedChunks = new HashSet<>();
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int              frequency                = -1;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int              destFrequency            = -1;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public String           ownerName                = "";
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean          frequencyValid;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean          destFrequencyValid;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public int              launchDropdownSelection;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean          launchSchedulingEnabled;
    @NetworkedField(targetSide = LogicalSide.CLIENT)
    public boolean          controlEnabled;
    public boolean          hideTargetDestination    = true;
    public boolean          requiresClientUpdate;
    public Object           attachedDock             = null;
    private boolean         frequencyCheckNeeded     = false;

    public TileEntityLaunchController(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.LAUNCH_CONTROLLER.get(), pos, state, "container.launchcontroller.name");
        this.storage.setMaxExtract(6);
        this.noRedstoneControl = true;
        this.inventory = NonNullList.withSize(1, ItemStack.EMPTY);
    }

    @Override
    public void update()
    {
        super.update();

        if (!this.getLevel().isClientSide())
        {
            this.controlEnabled = this.launchSchedulingEnabled && this.hasEnoughEnergyToRun && !this.getDisabled(0);

            if (this.frequencyCheckNeeded)
            {
                this.checkDestFrequencyValid();
                this.frequencyCheckNeeded = false;
            }

            if (this.requiresClientUpdate)
            {
                // PacketDispatcher.sendPacketToAllPlayers(this.getPacket());
                // TODO
                this.requiresClientUpdate = false;
            }

            if (this.ticks % 40 == 0)
            {
                this.setFrequency(this.frequency);
                this.setDestinationFrequency(this.destFrequency);
            }

            if (this.ticks % 20 == 0 || this.forcedChunks.isEmpty() && ConfigManagerMars.launchControllerChunkLoad)
            {
                this.refreshChunkTickets();
            }
        }
        else
        {
            if (this.frequency == -1 && this.destFrequency == -1)
            {
                GalacticraftCore.packetPipeline.sendToServer(new PacketSimpleMars(EnumSimplePacketMars.S_UPDATE_ADVANCED_GUI, GCCoreUtil.getDimensionID(this.getLevel()), new Object[]
                {5, this.getBlockPos(), 0}));
            }
        }
    }

    @Override
    public String getOwnerName()
    {
        return this.ownerName;
    }

    @Override
    public void setOwnerName(String ownerName)
    {
        this.ownerName = ownerName;
    }

    private static final java.util.Set<TileEntityLaunchController> LOADED =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    @Override
    public void onLoad()
    {
        super.onLoad();
        if (this.getLevel() instanceof ServerLevel)
        {
            LOADED.add(this);
        }
    }

    public static List<TileEntityLaunchController> getLoadedControllers(ServerLevel level)
    {
        return LOADED.stream().filter(controller -> controller.getLevel() == level && !controller.isRemoved()
                && level.getChunkSource().getChunkNow(controller.getBlockPos().getX() >> 4, controller.getBlockPos().getZ() >> 4) != null)
                .toList();
    }

    @Override
    public void setRemoved()
    {
        if (this.getLevel() instanceof ServerLevel level)
        {
            LOADED.remove(this);
            for (ChunkPos chunk : this.forcedChunks)
            {
                ChunkLoadingCallback.releaseChunk(level, chunk);
            }
            this.forcedChunks.clear();
        }
        super.setRemoved();
    }

    @Override
    public void refreshChunkTickets()
    {
        if (!(this.getLevel() instanceof ServerLevel level) || this.isRemoved())
        {
            return;
        }

        Set<ChunkPos> desired = new HashSet<>();
        if (ConfigManagerMars.launchControllerChunkLoad)
        {
            BlockPos pos = this.getBlockPos();
            desired.add(new ChunkPos(pos.getX() >> 4, pos.getZ() >> 4));
            for (int x = -2; x <= 2; x++)
            {
                for (int z = -2; z <= 2; z++)
                {
                    BlockPos pad = pos.offset(x, 0, z);
                    if (level.hasChunkAt(pad) && level.getBlockState(pad).getBlock() instanceof BlockLandingPadFull)
                    {
                        desired.add(new ChunkPos(pad.getX() >> 4, pad.getZ() >> 4));
                    }
                }
            }
            ChunkLoadingCallback.addToList(level, pos.getX(), pos.getY(), pos.getZ(), this.getOwnerName());
        }

        for (ChunkPos chunk : this.forcedChunks)
        {
            if (!desired.contains(chunk))
            {
                ChunkLoadingCallback.releaseChunk(level, chunk);
            }
        }
        for (ChunkPos chunk : desired)
        {
            if (!this.forcedChunks.contains(chunk))
            {
                ChunkLoadingCallback.retainChunk(level, chunk);
            }
        }
        this.forcedChunks.clear();
        this.forcedChunks.addAll(desired);
    }

    @Override
    public BlockPos getCoords()
    {
        return new BlockPos(this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ());
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        this.ownerName = nbt.getStringOr("OwnerName", "");
        this.launchDropdownSelection = nbt.getIntOr("LaunchSelection", 0);
        this.frequency = nbt.getIntOr("ControllerFrequency", 0);
        this.destFrequency = nbt.getIntOr("TargetFrequency", 0);
        this.frequencyCheckNeeded = true;
        this.launchPadRemovalDisabled = nbt.getBooleanOr("LaunchPadRemovalDisabled", false);
        this.launchSchedulingEnabled = nbt.getBooleanOr("LaunchPadSchedulingEnabled", false);
        this.hideTargetDestination = nbt.getBooleanOr("HideTargetDestination", false);
        this.requiresClientUpdate = GCCoreUtil.getEffectiveSide() == LogicalSide.SERVER;
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putString("OwnerName", this.ownerName);
        nbt.putInt("LaunchSelection", this.launchDropdownSelection);
        nbt.putInt("ControllerFrequency", this.frequency);
        nbt.putInt("TargetFrequency", this.destFrequency);
        nbt.putBoolean("LaunchPadRemovalDisabled", this.launchPadRemovalDisabled);
        nbt.putBoolean("LaunchPadSchedulingEnabled", this.launchSchedulingEnabled);
        nbt.putBoolean("HideTargetDestination", this.hideTargetDestination);
    }

    @Override
    public boolean hasCustomName()
    {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slotID, ItemStack itemStack)
    {
        return slotID == 0 && ItemElectricBase.isElectricItem(itemStack);
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[]
        {0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return this.canPlaceItem(slotID, par2ItemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
    {
        return slotID == 0;
    }

    @Override
    public boolean shouldUseEnergy()
    {
        return !this.getDisabled(0);
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        if (this.disableCooldown == 0)
        {
            switch (index)
            {
                case 0:
                    this.disabled = disabled;
                    this.disableCooldown = 10;
                    break;
                case 1:
                    this.launchSchedulingEnabled = disabled;
                    break;
                case 2:
                    this.hideTargetDestination = disabled;
                    this.disableCooldown = 10;
                    break;
            }
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        switch (index)
        {
            case 0:
                return this.disabled;
            case 1:
                return this.launchSchedulingEnabled;
            case 2:
                return this.hideTargetDestination;
        }

        return true;
    }

    @Override
    public boolean canAttachToLandingPad(BlockGetter world, BlockPos pos)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        return tile instanceof TileEntityLandingPad;
    }

    public void setFrequency(int frequency)
    {
        this.frequency = frequency;

        if (this.frequency >= 0)
        {
            this.frequencyValid = true;
            ServerLevel[] servers = GCCoreUtil.getWorldServerList(this.getLevel());

            worldLoop: for (int i = 0; i < servers.length; i++)
            {
                ServerLevel world = servers[i];

                for (BlockEntity tile2 : getLoadedControllers(world))
                {
                    if (this != tile2)
                    {
                        tile2 = world.getBlockEntity(tile2.getBlockPos());
                        if (tile2 == null)
                        {
                            continue;
                        }

                        if (tile2 instanceof TileEntityLaunchController)
                        {
                            TileEntityLaunchController launchController2 = (TileEntityLaunchController) tile2;

                            if (launchController2.frequency == this.frequency)
                            {
                                GalacticraftPlanets.logger.debug("Launch Controller frequency conflict at " + tile2.getBlockPos() + " on dim: " + GCCoreUtil.getDimensionID(tile2));
                                this.frequencyValid = false;
                                break worldLoop;
                            }
                        }
                    }
                }
            }
        }
        else
        {
            this.frequencyValid = false;
        }
    }

    public void setDestinationFrequency(int frequency)
    {
        if (frequency != this.destFrequency)
        {
            this.destFrequency = frequency;
            this.checkDestFrequencyValid();
            this.updateRocketOnDockSettings();
        }
    }

    public void checkDestFrequencyValid()
    {
        if (!this.getLevel().isClientSide())
        {
            this.destFrequencyValid = false;
            if (this.destFrequency >= 0)
            {
                ServerLevel[] servers = GCCoreUtil.getWorldServerList(this.getLevel());
                for (int i = 0; i < servers.length; i++)
                {
                    ServerLevel world = servers[i];

                    for (BlockEntity tile2 : getLoadedControllers(world))
                    {
                        if (this != tile2)
                        {
                            tile2 = world.getBlockEntity(tile2.getBlockPos());
                            if (tile2 == null)
                            {
                                continue;
                            }

                            if (tile2 instanceof TileEntityLaunchController)
                            {
                                TileEntityLaunchController launchController2 = (TileEntityLaunchController) tile2;

                                if (launchController2.frequency == this.destFrequency)
                                {
                                    this.destFrequencyValid = true;
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean validFrequency()
    {
        this.checkDestFrequencyValid();
        return !this.getDisabled(0) && this.hasEnoughEnergyToRun && this.frequencyValid && this.destFrequencyValid;
    }

    public void setLaunchDropdownSelection(int newvalue)
    {
        if (newvalue != this.launchDropdownSelection)
        {
            this.launchDropdownSelection = newvalue;
            this.checkDestFrequencyValid();
            this.updateRocketOnDockSettings();
        }
    }

    public void setLaunchSchedulingEnabled(boolean newvalue)
    {
        if (newvalue != this.launchSchedulingEnabled)
        {
            this.launchSchedulingEnabled = newvalue;
            this.checkDestFrequencyValid();
            this.updateRocketOnDockSettings();
        }
    }

    public void updateRocketOnDockSettings()
    {
        if (this.attachedDock instanceof TileEntityLandingPad)
        {
            TileEntityLandingPad pad = ((TileEntityLandingPad) this.attachedDock);
            IDockable rocket = pad.getDockedEntity();
            if (rocket instanceof EntityAutoRocket)
            {
                ((EntityAutoRocket) rocket).updateControllerSettings(pad);
            }
        }
    }

    public void setAttachedPad(IFuelDock pad)
    {
        this.attachedDock = pad;
    }

    @Override
    public Direction byIndex()
    {
        BlockState state = this.getLevel().getBlockState(getBlockPos());
        if (state.getBlock() instanceof BlockMachineMars)
        {
            return state.getValue(BlockMachineMars.FACING);
        }
        return Direction.NORTH;
    }

    @Override
    public Direction getElectricInputDirection()
    {
        return byIndex().getClockWise();
    }

    @Override
    @Deprecated
    @ForRemoval(deadline = "4.1.0")
    @ReplaceWith("byIndex()")
    public Direction getFront()
    {
        return this.byIndex();
    }
}
