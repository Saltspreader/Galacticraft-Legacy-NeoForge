/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.util.GCDyeColors;
import net.minecraft.core.HolderLookup;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.api.item.IPaintable;
import micdoodle8.mods.galacticraft.api.tile.IDisableableMachine;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.network.IPacketReceiver;
import micdoodle8.mods.galacticraft.core.network.PacketDynamic;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;

import io.netty.buffer.ByteBuf;


//import net.minecraft.world.item.DyeColor;

public class TileEntityPainter extends TileEntityInventory implements IDisableableMachine, IPacketReceiver
{

    private static final int RANGE_DEFAULT = 96;
    public static Map<Integer, Set<BlockVec3>> loadedTilesForDim = new HashMap<Integer, Set<BlockVec3>>();

    public int range = RANGE_DEFAULT; // currently unused

    public int[] glassColor = new int[]
    {-1, -1, -1}; // Size of this array must
                  // match GlassType enum
    public final Set<Player> playersUsing = new HashSet<Player>();

    public int guiColor = 0xffffff;

    public TileEntityPainter(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.PAINTER.get(), pos, state, "tile.machine3.9.name");
        this.inventory = NonNullList.withSize(2, ItemStack.EMPTY);
    }

    @Override
    public int[] getSlotsForFace(Direction side)
    {
        return new int[0];
    }

    public void takeColorFromItem(ItemStack itemStack)
    {
        if (itemStack == null || itemStack.isEmpty())
        {
            return;
        }

        Item item = itemStack.getItem();
        int color = -1;
        DyeColor dye = DyeColor.getColor(itemStack);
        if (dye != null)
        {
            color = dye.getFireworkColor();
        } else if (item instanceof BlockItem)
        {
            Block b = ((BlockItem) item).getBlock();
            BlockState bs = LegacyBlockMetadata.stateFor(b, GCItemData.variant(itemStack));
            MapColor mapColor = bs.getMapColor(this.getLevel(), this.getBlockPos());
            color = mapColor.col;
        } else
        {
            color = tryOtherModDyes(itemStack);
        }

        if (color >= 0)
        {
            color = ColorUtil.addColorsBasic(color, this.guiColor);
            this.guiColor = color;
        }
    }

    private void applyColorToItem(ItemStack itemStack, int color, LogicalSide side, Player player)
    {
        if (itemStack == null || itemStack.isEmpty())
        {
            return;
        }

        Item item = itemStack.getItem();

        if (item instanceof IPaintable)
        {
            // TODO e.g. flags, eggs, rockets???
        } else if (item instanceof BlockItem)
        {
            color = ColorUtil.lighten(color, 0.03F);
            Block b = ((BlockItem) item).getBlock();
            int result = 0;
            if (b instanceof IPaintable)
            {
                result = ((IPaintable) b).setColor(color, player, side);
            }
            if (b instanceof BlockSpaceGlass)
            {
                int type = ((BlockSpaceGlass) b).type.ordinal();
                this.glassColor[type] = color;
                if (result > 0 && side == LogicalSide.CLIENT)
                {
                    BlockSpaceGlass.updateClientRender();
                }
            }
        }
    }

    private void setGlassColors(int color1, int color2, int color3)
    {
        boolean changes = false;
        if (this.glassColor[0] != color1)
        {
            changes = true;
            this.glassColor[0] = color1;
        }
        if (this.glassColor[1] != color2)
        {
            changes = true;
            this.glassColor[1] = color2;
        }
        if (this.glassColor[2] != color3)
        {
            changes = true;
            this.glassColor[2] = color3;
        }

//        if (changes)
//            ColorUtil.updateColorsForArea(this.world), this.pos, this.range, this.glassColor[0], this.glassColor[1], this.glassColor[2]);;
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        this.glassColor[0] = nbt.getIntOr("G1", -1);
        this.glassColor[1] = nbt.getIntOr("G2", -1);
        this.glassColor[2] = nbt.getIntOr("G3", -1);
        this.range = nbt.getIntOr("rge", RANGE_DEFAULT);
        this.guiColor = nbt.getIntOr("guic", 0xFFFFFF);
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        nbt.putInt("G1", this.glassColor[0]);
        nbt.putInt("G2", this.glassColor[1]);
        nbt.putInt("G3", this.glassColor[2]);
        nbt.putInt("guic", this.guiColor);
        nbt.putInt("rge", this.range);

    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return this.saveWithoutMetadata(registries);
    }

    private static Set<BlockVec3> getLoadedTiles(Level world)
    {
        int dimID = GCCoreUtil.getDimensionID(world);
        Set<BlockVec3> loaded = loadedTilesForDim.get(dimID);

        if (loaded == null)
        {
            loaded = new HashSet<BlockVec3>();
            loadedTilesForDim.put(dimID, loaded);
        }

        return loaded;
    }

    @Override
    public void onLoad()
    {
        if (this.getLevel().isClientSide())
        {
            // Request any networked information from server on first client
            // update
            GalacticraftCore.packetPipeline.sendToServer(new PacketDynamic(this));
        } else
        {
            this.getLoadedTiles(this.getLevel()).add(new BlockVec3(this.getBlockPos()));
        }
    }

    @Override
    public void onChunkUnloaded()
    {
        this.getLoadedTiles(this.getLevel()).remove(new BlockVec3(this.getBlockPos()));
        super.onChunkUnloaded();
    }

    @Override
    public void setRemoved()
    {
        if (this.getLevel() != null && !this.getLevel().isClientSide())
            this.getLoadedTiles(this.getLevel()).remove(new BlockVec3(this.getBlockPos()));
        super.setRemoved();
    }

    public static void onServerTick(Level world)
    {
        Set<BlockVec3> loaded = getLoadedTiles(world);
        List<ServerPlayer> allPlayers = PlayerUtil.getPlayersOnline();
        for (final ServerPlayer player : allPlayers)
        {
            if (player.level() != world)
                continue;

            BlockVec3 playerPos = new BlockVec3(player);
            BlockVec3 nearest = null;
            int shortestDistance = RANGE_DEFAULT * RANGE_DEFAULT;
            for (final BlockVec3 bv : loaded)
            {
                int distance = bv.distanceSquared(playerPos);
                if (distance < shortestDistance)
                {
                    shortestDistance = distance;
                    nearest = bv;
                }
            }

            if (nearest != null)
            {
                BlockEntity te = nearest.getTileEntity(world);
                if (te instanceof TileEntityPainter)
                {
                    ((TileEntityPainter) te).dominantToPlayer(player);
                }
            }

            // TODO
            // Make sure this works in a way so that the nearest Painter quickly
            // takes priority, but there is no race condition...
            // Also maybe some hysteresis?
        }
    }

    private void dominantToPlayer(ServerPlayer player)
    {
        GCPlayerStats.get(player).setGlassColors(this.glassColor[0], this.glassColor[1], this.glassColor[2]);
    }

    @Override
    public void setDisabled(int index, boolean disabled)
    {
        // Used to do the painting!
        for (Player entityPlayer : playersUsing)
        {
            this.buttonPressed(index, entityPlayer, LogicalSide.SERVER);
        }
    }

    public void buttonPressed(int index, Player player, LogicalSide side)
    {
        switch (index)
        {
            case 0: // Apply Paint
                this.applyColorToItem(this.getItem(1), this.guiColor, side, player);
                break;
            case 1: // Mix Colors
                this.takeColorFromItem(this.getItem(0));
                break;
            case 2: // Reset Colors
                this.guiColor = 0xffffff;
                break;
        }
        if (side == LogicalSide.SERVER)
        {
            this.setChanged();
        }
    }

    @Override
    public boolean getDisabled(int index)
    {
        return false;
    }

    @Override
    public void getNetworkedData(ArrayList<Object> sendData)
    {
        if (this.getLevel().isClientSide())
        {
            return;
        }

        sendData.add(this.guiColor);
    }

    @Override
    public void decodePacketdata(ByteBuf buffer)
    {
        if (this.getLevel().isClientSide())
        {
            try
            {
                this.guiColor = buffer.readInt();
            } catch (Exception ignore)
            {
                ignore.printStackTrace();
            }
        }
    }

    // Any special cases go here, e.g. coloured dye or paint items added by
    // other mods
    private static int tryOtherModDyes(ItemStack itemStack)
    {
        Identifier id = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
        if (id.equals(Identifier.fromNamespaceAndPath("ic2", "painter")))
        {
            return GCDyeColors.fromLegacyDamage(GCItemData.variant(itemStack)).getFireworkColor();
        }
        if (id.getNamespace().equals("biomesoplenty"))
        {
            return switch (id.getPath())
            {
                case "black_dye" -> DyeColor.BLACK.getFireworkColor();
                case "blue_dye" -> DyeColor.BLUE.getFireworkColor();
                case "brown_dye" -> DyeColor.BROWN.getFireworkColor();
                case "green_dye" -> DyeColor.GREEN.getFireworkColor();
                case "white_dye" -> DyeColor.WHITE.getFireworkColor();
                default -> -1;
            };
        }
        return -1;
    }
}
