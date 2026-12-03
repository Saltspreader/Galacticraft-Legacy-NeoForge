/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.blocks;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import micdoodle8.mods.galacticraft.api.block.IBlockFaceSupport;
import micdoodle8.mods.galacticraft.api.block.IPartialSealableBlock;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryBlock;
import micdoodle8.mods.galacticraft.planets.mars.MarsSludge;
import micdoodle8.mods.galacticraft.planets.venus.VenusAcid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jspecify.annotations.Nullable;

public class BlockGrating extends Block implements ISortableBlock, IPartialSealableBlock, LegacyBlockMetadata,
    IBlockFaceSupport, LiquidBlockContainer, BucketPickup
{
    private static final VoxelShape SHAPE = Block.box(0, 14, 0, 16, 16, 16);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Constants.MOD_ID_CORE);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Constants.MOD_ID_CORE);
    private static final ResourceKey<Item> ITEM_ID = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "grating"));

    private static final DeferredHolder<Block, BlockGrating> DRY = variant("grating", () -> Blocks.AIR, 0);
    private static final DeferredHolder<Block, BlockGrating> WATER = variant("grating1", () -> Blocks.WATER, 0);
    private static final DeferredHolder<Block, BlockGrating> LAVA = variant("grating2", () -> Blocks.LAVA, 15);
    private static final List<DeferredHolder<Block, BlockGrating>> FILLED = List.of(WATER, LAVA,
        variant("grating_oil", GCFluids.OIL.block, 0), variant("grating_fuel", GCFluids.FUEL.block, 0),
        variant("grating_sludge", MarsSludge.BLOCK, 15), variant("grating_sulphuric_acid", VenusAcid.BLOCK, 1));

    public static final DeferredHolder<Item, Item> ITEM = ITEMS.register("grating", () -> new BlockItem(DRY.get(),
        new Item.Properties().setId(ITEM_ID).useBlockDescriptionPrefix()));

    private final Supplier<? extends Block> liquid;

    private BlockGrating(Supplier<? extends Block> liquid, Properties properties)
    {
        super(properties);
        this.liquid = liquid;
        this.registerDefaultState(this.stateDefinition.any().setValue(LiquidBlock.LEVEL, 0));
    }

    public static void register(IEventBus modBus)
    {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
    }

    private static DeferredHolder<Block, BlockGrating> variant(String name, Supplier<? extends Block> liquid, int light)
    {
        return BLOCKS.register(name, () -> new BlockGrating(liquid, BlockUtil.properties(Constants.MOD_ID_CORE, name)
            .strength(0.5F, 15F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.IMMOVEABLE)
            .lightLevel(state -> light).overrideLootTable(Optional.of(
                ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "blocks/grating"))))));
    }

    @Nullable
    private static BlockGrating forFluid(Fluid fluid)
    {
        for (var entry : FILLED)
        {
            BlockGrating grating = entry.get();
            if (grating.liquid.get().defaultBlockState().getFluidState().getType().isSame(fluid))
            {
                return grating;
            }
        }
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(LiquidBlock.LEVEL);
    }

    @Override
    protected FluidState getFluidState(BlockState state)
    {
        BlockState liquidState = this.liquid.get().defaultBlockState();
        return liquidState.hasProperty(LiquidBlock.LEVEL)
            ? liquidState.setValue(LiquidBlock.LEVEL, state.getValue(LiquidBlock.LEVEL)).getFluidState()
            : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        BlockGrating filled = ConfigManagerCore.allowLiquidGratings && !fluid.isEmpty() ? forFluid(fluid.getType()) : null;
        return filled == null ? this.defaultBlockState() : filled.getStateFromMeta(fluid.createLegacyBlock().getValue(LiquidBlock.LEVEL));
    }

    @Override
    public boolean canPlaceLiquid(@Nullable LivingEntity entity, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid)
    {
        return ConfigManagerCore.allowLiquidGratings && this == DRY.get() && Fluids.WATER.isSame(fluid);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
        Player player, InteractionHand hand, BlockHitResult hit)
    {
        if (!ConfigManagerCore.allowLiquidGratings || this != DRY.get()
            || !(stack.getItem() instanceof BucketItem bucket) || !(new micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.wrappers.FluidBucketWrapper(stack).getFluid().getFluid() instanceof FlowingFluid fluid)
            || Fluids.WATER.isSame(fluid) || forFluid(fluid) == null)
        {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack))
        {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide())
        {
            var type = fluid.getFluidType();
            FluidStack contents = new FluidStack(fluid, 1000);
            if (type.isVaporizedOnPlacement(level, pos, contents))
            {
                type.onVaporize(player, level, pos, contents);
            }
            else
            {
                if (!this.placeLiquid(level, pos, state, fluid.getSource(false)))
                {
                    return InteractionResult.FAIL;
                }
                SoundEvent sound = type.getSound(player, level, pos, SoundActions.BUCKET_EMPTY);
                if (sound == null)
                {
                    sound = Fluids.LAVA.isSame(fluid) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
                }
                level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
            }
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid)
    {
        BlockGrating filled = ConfigManagerCore.allowLiquidGratings && this == DRY.get() ? forFluid(fluid.getType()) : null;
        if (filled == null)
        {
            return false;
        }
        if (!level.isClientSide())
        {
            return level.setBlock(pos, filled.getStateFromMeta(fluid.createLegacyBlock().getValue(LiquidBlock.LEVEL)), Block.UPDATE_ALL);
        }
        return true;
    }

    @Override
    public ItemStack pickupBlock(@Nullable LivingEntity entity, LevelAccessor level, BlockPos pos, BlockState state)
    {
        FluidState fluid = state.getFluidState();
        if (!fluid.isSource() || fluid.getType().getBucket() == Items.AIR)
        {
            return ItemStack.EMPTY;
        }
        return level.setBlock(pos, DRY.get().defaultBlockState(), Block.UPDATE_ALL)
            ? new ItemStack(fluid.getType().getBucket()) : ItemStack.EMPTY;
    }

    @Override
    public Optional<SoundEvent> getPickupSound()
    {
        return this.liquid.get().defaultBlockState().getFluidState().getType().getPickupSound();
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moving)
    {
        scheduleSource(state, level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
        Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random)
    {
        scheduleSource(state, ticks, level, pos);
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    private static void scheduleSource(BlockState state, Level level, BlockPos pos)
    {
        scheduleSource(state, level, level, pos);
    }

    private static void scheduleSource(BlockState state, ScheduledTickAccess ticks, LevelReader level, BlockPos pos)
    {
        FluidState fluid = state.getFluidState();
        if (fluid.isSource())
        {
            ticks.scheduleTick(pos, fluid.getType(), fluid.getType().getTickDelay(level));
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public boolean supportsBlockFace(BlockState state, BlockGetter level, BlockPos pos, Direction side)
    {
        return false;
    }

    @Override
    public boolean isSealed(Level level, BlockPos pos, Direction side)
    {
        return false;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData)
    {
        return new ItemStack(ITEM.get());
    }

    @Override
    public EnumSortCategoryBlock getCategory(int metadata)
    {
        return EnumSortCategoryBlock.DECORATION;
    }

    @Override
    public BlockState getStateFromMeta(int metadata)
    {
        return this.defaultBlockState().setValue(LiquidBlock.LEVEL, metadata & 15);
    }

    @Override
    public int getMetaFromState(BlockState state)
    {
        return state.getValue(LiquidBlock.LEVEL);
    }
}
