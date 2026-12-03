/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets.mars.items;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.items.ItemGC;
import micdoodle8.mods.galacticraft.core.util.CreativeVariants;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.compat.transfer.fluids.capability.IFluidHandler.FluidAction;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.api.entity.IRocketType;
import micdoodle8.mods.galacticraft.api.entity.IRocketType.EnumRocketType;
import micdoodle8.mods.galacticraft.api.item.GCRarity;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.items.ISortableItem;
import micdoodle8.mods.galacticraft.core.tile.TileEntityLandingPad;
import micdoodle8.mods.galacticraft.core.util.EnumColor;
import micdoodle8.mods.galacticraft.core.util.EnumSortCategoryItem;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityCargoRocket;
import micdoodle8.mods.galacticraft.planets.mars.entities.EntityTier2Rocket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

public class ItemTier2Rocket extends ItemGC implements IHoldableItem, ISortableItem, GCRarity, CreativeVariants
{

    public ItemTier2Rocket()
    {
        super(GCItemData.properties(Constants.MOD_ID_PLANETS, "rocket_t2").stacksTo(1));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack heldStack, UseOnContext context)
    {
        Player player = context.getPlayer();
        if (player == null)
        {
            return InteractionResult.PASS;
        }

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = heldStack;
        boolean padFound = false;
        BlockEntity tile = null;

        if (world.isClientSide())
        {
            return InteractionResult.PASS;
        } else
        {
            float centerX = -1;
            float centerY = -1;
            float centerZ = -1;

            for (int i = -1; i < 2; i++)
            {
                for (int j = -1; j < 2; j++)
                {
                    BlockPos pos1 = pos.offset(i, 0, j);
                    BlockState state = world.getBlockState(pos1);
                    final Block id = state.getBlock();
                    int meta = LegacyBlockMetadata.metadata(id, state);

                    if (id == GCBlocks.landingPadFull && meta == 0)
                    {
                        padFound = true;
                        tile = world.getBlockEntity(pos1);

                        centerX = pos.getX() + i + 0.5F;
                        centerY = pos.getY() + 0.4F;
                        centerZ = pos.getZ() + j + 0.5F;

                        break;
                    }
                }

                if (padFound)
                {
                    break;
                }
            }

            if (padFound)
            {
                if (!placeRocketOnPad(stack, world, tile, centerX, centerY, centerZ))
                {
                    return InteractionResult.FAIL;
                }

                if (!player.isCreative())
                {
                    stack.shrink(1);
                }
                return InteractionResult.SUCCESS;
            } else
            {
                return InteractionResult.PASS;
            }
        }
    }

    public static boolean placeRocketOnPad(ItemStack stack, Level world, BlockEntity tile, float centerX, float centerY, float centerZ)
    {
        // Check whether there is already a rocket on the pad
        if (tile instanceof TileEntityLandingPad)
        {
            if (((TileEntityLandingPad) tile).getDockedEntity() != null)
            {
                return false;
            }
        } else
        {
            return false;
        }

        EntityAutoRocket rocket;

        if (GCItemData.variant(stack) < 10)
        {
            rocket = new EntityTier2Rocket(world, centerX, centerY, centerZ, EnumRocketType.values()[GCItemData.variant(stack)]);
        } else
        {
            rocket = new EntityCargoRocket(world, centerX, centerY, centerZ, EnumRocketType.values()[GCItemData.variant(stack) - 10]);
        }

        rocket.setPos(rocket.getX(), rocket.getY() + rocket.getOnPadYOffset(), rocket.getZ());

        var storedFuel = GCItemData.rocketFuel(stack);
        if (((IRocketType) rocket).getRocketType().getPreFueled())
        {
            if (rocket instanceof EntityTieredRocket)
            {
                ((EntityTieredRocket) rocket).fuelTank.fill(new FluidStack(GCFluids.FUEL.source.get(), rocket.getMaxFuel()), FluidAction.EXECUTE);
            } else
            {
                ((EntityCargoRocket) rocket).fuelTank.fill(new FluidStack(GCFluids.FUEL.source.get(), rocket.getMaxFuel()), FluidAction.EXECUTE);
            }
        } else if (storedFuel.isPresent())
        {
            rocket.fuelTank.fill(new FluidStack(GCFluids.FUEL.source.get(), storedFuel.get()), FluidAction.EXECUTE);
        }

        return world.addFreshEntity(rocket);
    }

    @Override
    public void addCreativeVariants(NonNullList<ItemStack> list)
    {
        for (int i = 0; i < EnumRocketType.values().length; i++)
        {
            list.add(GCItemData.variantStack(this, 1, i));
        }

        for (int i = 11; i < 10 + EnumRocketType.values().length; i++)
        {
            list.add(GCItemData.variantStack(this, 1, i));
        }
    }

    @Override
    public void appendHoverText(ItemStack par1ItemStack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn)
    {
        EnumRocketType type;

        if (GCItemData.variant(par1ItemStack) < 10)
        {
            type = EnumRocketType.values()[GCItemData.variant(par1ItemStack)];
        } else
        {
            type = EnumRocketType.values()[GCItemData.variant(par1ItemStack) - 10];
        }

        if (!type.getTooltip().isEmpty())
        {
            tooltip.accept(Component.literal(type.getTooltip()));
        }

        if (type.getPreFueled())
        {
            tooltip.accept(Component.literal(EnumColor.RED + "\u00a7o" + GCCoreUtil.translate("gui.creative_only.desc")));
        }

        var savedFuel = GCItemData.rocketFuel(par1ItemStack);
        if (savedFuel.isPresent())
        {
            int capacity = GCItemData.variant(par1ItemStack) < 10
                ? EntityTier2Rocket.BASE_FUEL_CAPACITY : EntityCargoRocket.BASE_FUEL_CAPACITY;

            tooltip.accept(Component.literal(GCCoreUtil.translate("gui.message.fuel.name") + ": " + savedFuel.get() + " / " + (capacity * ConfigManagerCore.rocketFuelFactor)));
        }

        if (GCItemData.variant(par1ItemStack) >= 10)
        {
            tooltip.accept(Component.literal(EnumColor.AQUA + GCCoreUtil.translate("gui.requires_controller.desc")));
        }
    }

    @Override
    public Component getName(ItemStack par1ItemStack)
    {
        return Component.translatable(("item.rocket_t2" + (GCItemData.variant(par1ItemStack) < 10 ? ".t2Rocket" : ".cargo_rocket")) + ".name");
    }

    @Override
    public boolean shouldHoldLeftHandUp(Player player)
    {
        return true;
    }

    @Override
    public boolean shouldHoldRightHandUp(Player player)
    {
        return true;
    }

    @Override
    public boolean shouldCrouch(Player player)
    {
        return true;
    }

    @Override
    public EnumSortCategoryItem getCategory(int meta)
    {
        return EnumSortCategoryItem.ROCKET;
    }
}
