/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.blocks;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.material.MapColor;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockMulti;
import micdoodle8.mods.galacticraft.core.blocks.BlockAdvanced;
import micdoodle8.mods.galacticraft.core.blocks.ISortableBlock;
import micdoodle8.mods.galacticraft.core.items.IShiftDescription;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.world.IChunkLoader;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;
import net.minecraft.server.level.ServerPlayer;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityCryogenicChamber;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityLaunchController;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityTerraformer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.StringRepresentable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;


public class BlockMachineMars extends BlockAdvanced implements EntityBlock, IShiftDescription, ISortableBlock, IPartialSealableBlock, LegacyBlockMetadata, CreativeVariants
{

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder loot)
    {
        return BlockUtil.miningDrops(loot, this, 1, this.getMetaFromState(state) & 12);
    }


    public static final int TERRAFORMER_METADATA = 0;
    public static final int CRYOGENIC_CHAMBER_METADATA = 4;
    public static final int LAUNCH_CONTROLLER_METADATA = 8;

    public static final EnumProperty<Direction> FACING = EnumProperty.create("facing", Direction.class, direction -> direction.getAxis() != Direction.Axis.Y);
    public static final EnumProperty<EnumMachineType> TYPE = EnumProperty.create("type", EnumMachineType.class);

    public enum EnumMachineType implements StringRepresentable
    {

        TERRAFORMER(0, "terraformer"), CRYOGENIC_CHAMBER(1, "cryogenic_chamber"), LAUNCH_CONTROLLER(2, "launch_controller");

        private final int meta;
        private final String name;

        EnumMachineType(int meta, String name)
        {
            this.meta = meta;
            this.name = name;
        }

        public int getMeta()
        {
            return this.meta;
        }

        public static EnumMachineType byMetadata(int meta)
        {
            return values()[meta % 3];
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
    }

    public BlockMachineMars(String assetName)
    {
        super(BlockUtil.properties(Constants.MOD_ID_PLANETS, assetName)
            .mapColor(MapColor.METAL).strength(1.8F, 2.5F).sound(SoundType.METAL).noOcclusion());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        int variant = GCItemData.variant(context.getItemInHand()) & 12;
        if (variant == CRYOGENIC_CHAMBER_METADATA && context.getClickedPos().getY() + 2 > context.getLevel().getMaxY())
        {
            return null;
        }
        return this.getStateFromMeta(variant | context.getHorizontalDirection().getOpposite().get2DDataValue());
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack)
    {
        int metadata = this.getMetaFromState(state);

        switch (metadata & 12)
        {

            case BlockMachineMars.CRYOGENIC_CHAMBER_METADATA:
                if (!worldIn.isClientSide())
                {
                    BlockMulti.onPlacement(worldIn, pos, placer, this);
                }
                break;

            case BlockMachineMars.LAUNCH_CONTROLLER_METADATA:
                WorldUtil.markAdjacentPadForUpdate(worldIn, pos);
                BlockEntity var8 = worldIn.getBlockEntity(pos);
                if (var8 instanceof IChunkLoader && !worldIn.isClientSide() && ConfigManagerMars.launchControllerChunkLoad && placer instanceof Player)
                {
                    ((IChunkLoader) var8).setOwnerName(placer.getName().getString());
                    ((IChunkLoader) var8).refreshChunkTickets();
                } else if (var8 instanceof TileEntityLaunchController && placer instanceof Player)
                {
                    ((TileEntityLaunchController) var8).setOwnerName(placer.getName().getString());
                }
                break;
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston)
    {
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
        if ((this.getMetaFromState(state) & 12) == LAUNCH_CONTROLLER_METADATA)
        {
            ChunkLoadingCallback.removeController(level, pos);
        }
    }

    @Override
    public boolean onMachineActivated(Level worldIn, BlockPos pos, BlockState state, Player playerIn, InteractionHand hand, ItemStack heldItem, Direction side, float hitX, float hitY, float hitZ)
    {
        EnumMachineType type = state.getValue(TYPE);
        if (type == EnumMachineType.LAUNCH_CONTROLLER)
        {
            if (!(worldIn.getBlockEntity(pos) instanceof TileEntityLaunchController controller))
            {
                return false;
            }
            if (playerIn instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openLaunchController(serverPlayer, controller);
            }
            return true;
        } else if (type == EnumMachineType.CRYOGENIC_CHAMBER)
        {
            return worldIn.isClientSide() || worldIn.getBlockEntity(pos) instanceof TileEntityCryogenicChamber chamber && chamber.onActivated(playerIn);
        } else
        {
            if (!(worldIn.getBlockEntity(pos) instanceof TileEntityTerraformer terraformer))
            {
                return false;
            }
            if (playerIn instanceof ServerPlayer serverPlayer)
            {
                GCMachineMenus.openTerraformer(serverPlayer, terraformer);
            }
            return true;
        }
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter worldIn, BlockPos pos)
    {
        EnumMachineType type = state.getValue(TYPE);
        return type == EnumMachineType.CRYOGENIC_CHAMBER ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int data)
    {
        BlockEntity tile = level.getBlockEntity(pos);
        return tile != null && tile.triggerEvent(id, data);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return switch (state.getValue(TYPE))
        {
            case LAUNCH_CONTROLLER -> new TileEntityLaunchController(pos, state);
            case CRYOGENIC_CHAMBER -> new TileEntityCryogenicChamber(pos, state);
            case TERRAFORMER -> new TileEntityTerraformer(pos, state);
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (type == GCBlockEntities.TERRAFORMER.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityTerraformer) tile).update();
        }
        if (type == GCBlockEntities.CRYOGENIC_CHAMBER.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityCryogenicChamber) tile).update();
        }
        if (type == GCBlockEntities.LAUNCH_CONTROLLER.get())
        {
            return (world, pos, blockState, tile) -> ((TileEntityLaunchController) tile).update();
        }
        return null;
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level world, BlockPos pos, Player player,
        boolean willHarvest, FluidState fluid)
    {
        if (getMetaFromState(state) >= BlockMachineMars.LAUNCH_CONTROLLER_METADATA)
        {
            WorldUtil.markAdjacentPadForUpdate(world, pos);
        }

        return super.onDestroyedByPlayer(state, world, pos, player, willHarvest, fluid);
    }

    public ItemStack getTerraformer()
    {
        return GCItemData.fromLegacyMetadata(this, 1, BlockMachineMars.TERRAFORMER_METADATA);
    }

    public ItemStack getChamber()
    {
        return GCItemData.fromLegacyMetadata(this, 1, BlockMachineMars.CRYOGENIC_CHAMBER_METADATA);
    }

    public ItemStack getLaunchController()
    {
        return GCItemData.fromLegacyMetadata(this, 1, BlockMachineMars.LAUNCH_CONTROLLER_METADATA);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        list.add(this.getTerraformer());
        list.add(this.getChamber());
        list.add(this.getLaunchController());
    }

    @Override
    public boolean isBed(BlockState state, BlockGetter world, BlockPos pos, Entity player)
    {
        return state.getValue(TYPE) == EnumMachineType.CRYOGENIC_CHAMBER;
    }

    @Override
    public void setBedOccupied(BlockState state, Level world, BlockPos pos, LivingEntity player, boolean occupied)
    {
        BlockEntity tile = world.getBlockEntity(pos);

        if (tile instanceof TileEntityCryogenicChamber)
        {
            ((TileEntityCryogenicChamber) tile).setOccupied(occupied);
        }
    }

    @Override
    public Direction getBedDirection(BlockState state, LevelReader world, BlockPos pos)
    {
        return state.getValue(FACING);
    }

    @Override
    public String getShiftDescription(int meta)
    {
        switch (meta)
        {
            case CRYOGENIC_CHAMBER_METADATA:
                return GCCoreUtil.translate("tile.cryo_chamber.description");
            case LAUNCH_CONTROLLER_METADATA:
                return GCCoreUtil.translate("tile.launch_controller.description");
            case TERRAFORMER_METADATA:
                return GCCoreUtil.translate("tile.terraformer.description");
        }
        return "";
    }

    @Override
    public boolean showDescription(int meta)
    {
        return true;
    }

    @Override
    public BlockState getStateFromMeta(int meta)
    {
        Direction enumfacing = Direction.from2DDataValue(meta % 4);
        EnumMachineType type = EnumMachineType.byMetadata((int) Math.floor(meta / 4.0));
        return this.defaultBlockState().setValue(FACING, enumfacing).setValue(TYPE, type);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return (state.getValue(FACING)).get2DDataValue() + state.getValue(TYPE).getMeta() * 4;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, TYPE);
    }

    @Override
    public void animateTick(BlockState state, Level worldIn, BlockPos pos, RandomSource rand)
    {
        if (state.getValue(TYPE) == EnumMachineType.CRYOGENIC_CHAMBER)
        {
            GalacticraftPlanets.spawnParticle("cryoFreeze", new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, 0.05 + rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze", new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, 0.05 + rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze", new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY(), pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, 0.05 + rand.nextDouble() * 0.01, 0.0));

            GalacticraftPlanets.spawnParticle("cryoFreeze", new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY() + 2.9F, pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, -0.05 - rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze", new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY() + 2.9F, pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, -0.05 - rand.nextDouble() * 0.01, 0.0));
            GalacticraftPlanets.spawnParticle("cryoFreeze", new Vector3(pos.getX() + 0.3 + rand.nextDouble() * 0.4, pos.getY() + 2.9F, pos.getZ() + 0.3 + rand.nextDouble() * 0.4),
                new Vector3(0.0, -0.05 - rand.nextDouble() * 0.01, 0.0));
        }
    }

    @Override
    public EnumSortCategoryBlock getCategory(int meta)
    {
        return EnumSortCategoryBlock.MACHINE;
    }

    @Override
    public boolean isSealed(Level world, BlockPos pos, Direction direction)
    {
        return world.getBlockState(pos).getValue(TYPE) != EnumMachineType.CRYOGENIC_CHAMBER;
    }
}
