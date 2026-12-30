/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import micdoodle8.mods.galacticraft.core.GCItems;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.world.item.context.BlockPlaceContext;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.core.registries.BuiltInRegistries;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.neoforged.fml.LogicalSide;
import java.util.List;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.Orientation;


import micdoodle8.mods.galacticraft.api.item.IPaintable;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPanelLight;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.RedstoneUtil;

public class BlockPanelLighting extends BlockAdvanced implements EntityBlock, ISortableBlock, IShiftDescription, IPaintable, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state));
    }


    public static final EnumProperty<PanelType> TYPE = EnumProperty.create("type", PanelType.class);

    public static int color = 0xf0f0e0;

    public enum PanelType implements StringRepresentable
    {

        SQUARE("square", 11), SPOTS("spots", 7), LINEAR("linear", 9), SF("sf", 2), SFDIAG("sfdiag", 2);
        // IF ADDING TO THIS ENUM, MAKE SURE TO CHANGE DEFINITION OF
        // PacketSimple.C_UPDATE_STATS!!!!!!

        private final String name;
        private final int light;

        private PanelType(String name, int lightValue)
        {
            this.name = name;
            this.light = lightValue;
        }

        @Override
        public String getSerializedName()
        {
            return this.getName();
        }

        public String getName()
        {
            return this.name;
        }

        public int getLight()
        {
            return this.light;
        }
    }

    public static final int PANELTYPES_LENGTH = PanelType.values().length;
    private static BlockState[] superState = new BlockState[PANELTYPES_LENGTH]; // -
                                                                                  // only
                                                                                  // used
                                                                                  // clientSide

    public BlockPanelLighting(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_CORE, assetName)
            .mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(1.0F, 2.5F).sound(SoundType.METAL));
        this.registerDefaultState(this.stateDefinition.any());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(TYPE);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < PANELTYPES_LENGTH; i++)
        {
            list.add(GCItemData.fromLegacyMetadata(this, 1, i));
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.getStateFromMeta(Math.max(0, GCItemData.variant(context.getItemInHand())));
    }

    private static Direction placementFacing(BlockPos pos, LivingEntity placer)
    {
        if (Math.abs(placer.getX() - pos.getX()) < 2.0D && Math.abs(placer.getZ() - pos.getZ()) < 2.0D)
        {
            double eyeOffset = placer.getEyeY() - pos.getY();
            if (eyeOffset > 2.0D)
            {
                return Direction.UP;
            }
            if (eyeOffset < 0.0D)
            {
                return Direction.DOWN;
            }
        }
        return placer.getDirection().getOpposite();
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        int damage = GCItemData.variant(stack);
        if (damage >= PANELTYPES_LENGTH)
            damage = 0;
        BlockEntity tile = worldIn.getBlockEntity(pos);
        if (tile instanceof TileEntityPanelLight && placer instanceof Player)
        {
            ((TileEntityPanelLight) tile).initialise(damage, placementFacing(pos, placer), (Player) placer, worldIn.isClientSide(),
                ((BlockPanelLighting) state.getBlock()).superState[damage]);
        }
    }

    @Override
    protected boolean useWrench(Level world, BlockPos pos, Player player, InteractionHand hand,
        ItemStack stack, Direction side, float hitX, float hitY, float hitZ)
    {
        if (stack.getItem() == GCItems.wrench && !player.isShiftKeyDown())
        {
            return this.onUseWrench(world, pos, player, hand, stack, side, hitX, hitY, hitZ);
        }
        return super.useWrench(world, pos, player, hand, stack, side, hitX, hitY, hitZ);
    }

    @Override
    public boolean onUseWrench(Level world, BlockPos pos, Player entityPlayer, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        BlockEntity tile = world.getBlockEntity(pos);
        if (!(tile instanceof TileEntityPanelLight))
        {
            return false;
        }
        BlockState bs = world.getBlockState(pos);
        if (!(bs.getBlock() instanceof BlockPanelLighting))
        {
            return false;
        }
        if (world.isClientSide())
        {
            return true;
        }
        PanelType type = bs.getValue(BlockPanelLighting.TYPE);
        TileEntityPanelLight tilegood = (TileEntityPanelLight) tile;
        int metadata = tilegood.meta;
        if (metadata < 8 && (type == PanelType.LINEAR || type == PanelType.SF) || metadata < 24 && type == PanelType.SFDIAG)
        {
            tilegood.meta += 8;
            tilegood.syncAppearance();
            return true;
        }

        int metaDir = ((metadata & 7) + 1) % 6;
        // DOWN->UP->NORTH->*EAST*->*SOUTH*->WEST
        // 0->1 1->2 2->5 3->4 4->0 5->3
        if (metaDir == 3) // after north
        {
            metaDir = 5;
        } else if (metaDir == 0)
        {
            metaDir = 3;
        } else if (metaDir == 5)
        {
            metaDir = 0;
        }

        tilegood.meta = metaDir;
        tilegood.syncAppearance();
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new TileEntityPanelLight(pos, state);
    }

    @Override
    public String getShiftDescription(int meta)
    {
        return GCCoreUtil.translate("tile.panel_lighting.description");
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        if (meta < 0 || meta >= PANELTYPES_LENGTH)
            meta = 0;
        return this.defaultBlockState().setValue(TYPE, PanelType.values()[meta]);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return ((PanelType) state.getValue(BlockPanelLighting.TYPE)).ordinal();
    }

    @Override
    public int getLightEmission(BlockState bs, BlockGetter world, BlockPos pos)
    {
        if (!(bs.getBlock() instanceof BlockPanelLighting))
        {
            return 0;
        }
        if (world instanceof Level && RedstoneUtil.isBlockReceivingRedstone((Level) world, pos))
        {
            return 0;
        }
        return ((PanelType) bs.getValue(BlockPanelLighting.TYPE)).getLight();
    }

    @Override
    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, Orientation orientation, boolean movedByPiston)
    {
        worldIn.getLightEngine().checkBlock(pos);
    }

    public static void updateClient(int type, BlockState state)
    {
        if (type >= PANELTYPES_LENGTH)
            type = 0;
        superState[type] = state;
    }

    public static void updateClient(List<Object> data)
    {
        BlockState state;
        for (int i = 0; i < PANELTYPES_LENGTH; i++)
        {
            state = TileEntityPanelLight.readBlockState((String) data.get(i + i + 1), (Integer) data.get(i + i + 2));
            if (state.getBlock() == Blocks.AIR)
            {
                state = null;
            }
            superState[i] = state;
        }
        color = (Integer) data.get(2 * PANELTYPES_LENGTH + 1);
    }

    public static void getNetworkedData(Object[] result, BlockState[] panel_lighting)
    {
        // IF CHANGING THIS, MAKE SURE TO CHANGE DEFINITION OF
        // PacketSimple.C_UPDATE_STATS
        Block block;
        BlockState bs;
        for (int i = 0; i < PANELTYPES_LENGTH; i++)
        {
            bs = panel_lighting[i];
            if (bs == null)
                bs = Blocks.AIR.defaultBlockState();
            block = bs.getBlock();
            result[i + i + 1] = ((Identifier) BuiltInRegistries.BLOCK.getKey(block)).toString();
            result[i + i + 2] = LegacyBlockMetadata.metadata(block, bs);
        }
    }

    @Override
    public int setColor(int color, Player p, LogicalSide side)
    {
        if (side == LogicalSide.CLIENT)
        {
            BlockPanelLighting.color = ColorUtil.lighten(ColorUtil.lightenFully(color, 255), 0.1F);
        } else
        {
            GCPlayerStats stats = GCPlayerStats.get(p);
            stats.setPanelLightingColor(color);
        }
        return 1;
    }
}
