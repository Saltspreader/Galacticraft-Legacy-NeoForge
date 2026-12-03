/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import net.minecraft.core.BlockPos;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.core.HolderLookup;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.api.distmarker.Dist;
import java.util.ArrayList;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

import micdoodle8.mods.galacticraft.core.network.GalacticraftPacketBuffer;
import net.minecraftforge.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.blocks.AsteroidBlocks;

import io.netty.buffer.ByteBuf;

public class TileEntityPanelLight extends BlockEntity implements IPacketReceiver
{

    public int meta;
    private BlockState superState;
    public int color = 0xf0f0e0;

    public TileEntityPanelLight(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.PANEL_LIGHT.get(), pos, state);
    }

    public void initialise(int type, Direction facing, Player player, boolean isRemote, BlockState superStateClient)
    {
        this.meta = facing.ordinal();
        if (isRemote)
        {
            this.superState = superStateClient;
            this.color = BlockPanelLighting.color;
        } else
        {
            GCPlayerStats stats = GCPlayerStats.get(player);
            this.superState = stats.getPanelLightingBases()[type];
            this.color = stats.getPanelLightingColor();
        }
        this.syncAppearance();
    }

    public BlockState getBaseBlock()
    {
        if (this.superState != null && !this.superState.isAir() && !(this.superState.getBlock() instanceof BlockPanelLighting))
        {
            return this.superState;
        }
        return AsteroidBlocks.blockBasic == null ? Blocks.IRON_BLOCK.defaultBlockState()
            : LegacyBlockMetadata.stateFor(AsteroidBlocks.blockBasic, 6);
    }

    public BlockPanelLighting.PanelType getPanelType()
    {
        return this.getBlockState().getValue(BlockPanelLighting.TYPE);
    }

    public void syncAppearance()
    {
        this.setChanged();
        if (this.getLevel() != null && !this.getLevel().isClientSide())
        {
            BlockState current = this.getBlockState();
            this.getLevel().sendBlockUpdated(this.getBlockPos(), current, current, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);

        this.meta = nbt.getIntOr("meta", 0);
        if (nbt.read("col", ExtraCodecs.NBT).isPresent())
        {
            this.color = nbt.getIntOr("col", 0);
        }
        CompoundTag tag = nbt.read("sust", CompoundTag.CODEC).orElseGet(CompoundTag::new);
        if (!tag.isEmpty())
        {
            this.superState = readBlockState(tag);
        }
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("meta", this.meta);
        nbt.putInt("col", this.color);
        if (this.superState != null)
        {
            CompoundTag tag = new CompoundTag();
            writeBlockState(tag, this.superState);
            nbt.store("sust", ExtraCodecs.NBT, tag);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    //TODO Create datafixer to transition to NBTUtil methods

    /**
     * Reads a blockstate from the given tag. In MC1.10+ use NBTUtil instead!
     */
    public static BlockState readBlockState(CompoundTag tag)
    {
        if (!(tag.get("Name") instanceof StringTag))
        {
            return Blocks.AIR.defaultBlockState();
        } else
        {
            Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(tag.getStringOr("Name", "")));

            if (tag.contains("Meta"))
            {
                int meta = tag.getIntOr("Meta", 0);
                if (meta >= 0 && meta < 16)
                {
                    return LegacyBlockMetadata.stateFor(block, meta);
                }
            }

            return block.defaultBlockState();
        }
    }

    /**
     * Writes the given blockstate to the given tag. In MC1.10+ use NBTUtil
     * instead!
     */
    public static CompoundTag writeBlockState(CompoundTag tag, BlockState state)
    {

        tag.putString("Name", BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        tag.putInt("Meta", LegacyBlockMetadata.metadata(state.getBlock(), state));
        return tag;
    }

    public static BlockState readBlockState(String name, Integer meta)
    {
        Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(name));
        if (block == null)
        {
            return Blocks.AIR.defaultBlockState();
        }
        return LegacyBlockMetadata.stateFor(block, meta);
    }

    @Override
    public void onLoad()
    {
        if (this.getLevel().isClientSide())
        {
            // Request any networked information from server on first client update
            GalacticraftCore.packetPipeline.sendToServer(new PacketDynamic(this));
        }
    }

    @Override
    public void getNetworkedData(ArrayList<Object> sendData)
    {
        if (this.getLevel().isClientSide())
        {
            return;
        }

        sendData.add((byte) this.meta);
        sendData.add(this.color);
        if (this.superState != null)
        {
            Block block = this.superState.getBlock();
            if (block == Blocks.AIR)
            {
                this.superState = null;
                return;
            }

            sendData.add(BuiltInRegistries.BLOCK.getKey(block).toString());
            sendData.add((byte) LegacyBlockMetadata.metadata(block, this.superState));
        }
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        if (this.getLevel().isClientSide())
        {
            try
            {
                this.meta = buffer.readByte();
                this.color = buffer.readInt();
                if (buffer.readableBytes() > 0)
                {
                    String name = GalacticraftPacketBuffer.readString(buffer);
                    int otherMeta = buffer.readByte();
                    this.superState = readBlockState(name, otherMeta);
                    BlockUtil.refreshBlockRender(this.getLevel(), this.getBlockPos());
                }
            } catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    public boolean getEnabled()
    {
        return !RedstoneUtil.isBlockReceivingRedstone(this.getLevel(), this.getBlockPos());
    }
}
