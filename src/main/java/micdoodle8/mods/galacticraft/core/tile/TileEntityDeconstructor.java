/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraftforge.fml.LogicalSide;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import net.minecraft.world.item.Items;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundSource;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.miccore.Annotations.NetworkedField;

import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.annotations.ReplaceWith;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.recipe.INasaWorkbenchRecipe;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.GCItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachine2;
import micdoodle8.mods.galacticraft.core.blocks.BlockMachineBase;
import micdoodle8.mods.galacticraft.core.client.sounds.GCSounds;
import micdoodle8.mods.galacticraft.core.energy.item.ItemElectricBase;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseElectricBlock;
import micdoodle8.mods.galacticraft.core.inventory.IInventoryDefaults;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.planets.asteroids.items.AsteroidsItems;
import micdoodle8.mods.galacticraft.planets.mars.items.MarsItems;

public class TileEntityDeconstructor extends TileBaseElectricBlock implements IInventoryDefaults, WorldlyContainer, IMachineSides
{

	public static final float					SALVAGE_CHANCE				= 0.75F;
	public static final int						PROCESS_TIME_REQUIRED_BASE	= 250;
	public int									processTimeRequired			= PROCESS_TIME_REQUIRED_BASE;
	@NetworkedField(targetSide = LogicalSide.CLIENT)
	public int									processTicks				= 0;
	private ItemStack							producingStack				= ItemStack.EMPTY;
	private long								ticks;

	public static List<ItemStack>				salvageable					= new LinkedList<>();
	public static List<INasaWorkbenchRecipe>	knownRecipes				= new LinkedList<>();
	private int									recursiveCount;

	static
	{
		initialiseItemList();
	}

	private static void initialiseItemList()
	{
		addSalvage(GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 5)); // T3 plate
		addSalvage(GCItemData.fromLegacyMetadata(AsteroidsItems.basicItem, 1, 6)); // Compressed titanium
		addSalvage(new ItemStack(AsteroidsItems.basicItem, 1)); // Titanium ingot
		addSalvage(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 3)); // T2 plate
		addSalvage(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 5)); // Compressed desh
		addSalvage(GCItemData.fromLegacyMetadata(MarsItems.marsItemBasic, 1, 2)); // Desh ingot
		addSalvage(new ItemStack(GCItems.flagPole));
		addSalvage(new ItemStack(GCItems.heavyPlatingTier1));
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.itemBasicMoon, 1, 1)); // Compressed meteoric iron
		addSalvage(new ItemStack(GCItems.itemBasicMoon, 1)); // Meteoric iron ingot
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 9)); // Compressed steel
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 10)); // Compressed bronze
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 6));
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 7));
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 8));
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 11)); // Compressed iron
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 3));
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 4));
		addSalvage(GCItemData.fromLegacyMetadata(GCItems.basicItem, 1, 5));
		addSalvage(new ItemStack(Items.IRON_INGOT));
		addSalvage(new ItemStack(Items.GOLD_INGOT));
		addSalvage(new ItemStack(Items.GOLD_NUGGET));
		addSalvage(new ItemStack(Items.DIAMOND));
	}

	public static void initialiseRecipeList()
	{
		knownRecipes.addAll(GalacticraftRegistry.getRocketT1Recipes());
		knownRecipes.addAll(GalacticraftRegistry.getBuggyBenchRecipes());
	}

	public static void initialiseRecipeListPlanets()
	{
		knownRecipes.addAll(GalacticraftRegistry.getRocketT2Recipes());
		knownRecipes.addAll(GalacticraftRegistry.getCargoRocketRecipes());
		knownRecipes.addAll(GalacticraftRegistry.getRocketT3Recipes());
		knownRecipes.addAll(GalacticraftRegistry.getAstroMinerRecipes());
	}

	public TileEntityDeconstructor(BlockPos pos, BlockState state)
	{
		super(GCBlockEntities.DECONSTRUCTOR.get(), pos, state, "tile.machine2.10.name");
		this.storage.setMaxExtract(ConfigManagerCore.hardMode ? 90 : 75);
		this.setTierGC(2);
		this.inventory = NonNullList.withSize(11, ItemStack.EMPTY);
	}

	public static void addSalvage(ItemStack itemStack)
	{
		for (ItemStack inList : salvageable)
		{
			if (GCItemData.sameItemAndMetadata(inList, itemStack))
				return;
		}
		salvageable.add(itemStack.copy());
	}

	public static boolean isSalvage(ItemStack stack)
	{
		for (ItemStack inList : salvageable)
		{
			if (GCItemData.sameItemAndMetadata(inList, stack))
				return true;
		}
		return false;
	}

	@Override
	public void update()
	{
		super.update();

		if (!this.getLevel().isClientSide())
		{
			boolean updateInv = false;

			if (this.hasEnoughEnergyToRun)
			{
				if (this.canDeconstruct())
				{
					++this.processTicks;

					if ((this.processTicks * 5) % this.processTimeRequired == 5)
					{
						this.getLevel().playSound(null, this.getBlockPos(), GCSounds.deconstructor, SoundSource.BLOCKS, 0.25F, this.getLevel().getRandom().nextFloat() * 0.04F + 0.38F);
					}

					if (this.processTicks >= this.processTimeRequired)
					{
						this.processTicks = 0;
						this.deconstruct();
						updateInv = true;
					}
				}
				else
				{
					this.processTicks = 0;
				}
			}
			else
			{
				this.processTicks = 0;
			}

			if (updateInv)
			{
				this.setChanged();
			}
		}

		this.ticks++;
	}

	private boolean canDeconstruct()
	{
		return !this.getInventory().get(1).isEmpty();
	}

	public void deconstruct()
	{
		List<ItemStack> ingredients = new LinkedList<>();
		ingredients.add(GCItemData.fromLegacyMetadata(this.getInventory().get(1).getItem(), 1, GCItemData.variant(this.getInventory().get(1))));
		this.recursiveCount = 0;
		List<ItemStack> salvaged = this.getSalvageable(ingredients, null);
		salvaged = this.squashList(salvaged);
		salvaged = this.randomChanceList(salvaged);
		if (salvaged != null)
		{
			for (ItemStack output : salvaged)
			{
				this.addToOutputMatrix(output);
			}
		}
		this.removeItem(1, 1);
	}

	private List<ItemStack> getSalvageable(List<ItemStack> ingredients, ItemStack done)
	{
		if (ingredients == null || ingredients.isEmpty())
		{
			return null;
		}
		if (this.recursiveCount++ > 10)
		{
			return null;
		}

		List<ItemStack> ret = new LinkedList<>();
		for (ItemStack stack : ingredients)
		{
			if (isSalvage(stack))
			{
				ret.add(stack);
			}
			else
			{
				GalacticraftCore.logger.debug("Trying to " + this.recursiveCount + " break down " + stack.toString());
				List<ItemStack> ingredients2 = this.getIngredients(stack);
				if (ingredients2 != null)
				{
					if (done != null)
					{
						Iterator<ItemStack> it = ingredients2.iterator();
						while (it.hasNext())
						{
							if (ItemStack.matches(it.next(), done))
								it.remove(); // prevent recursive A->{B} B->{A}
								             // type recipe chains
						}
					}
					List<ItemStack> recursive = this.getSalvageable(ingredients2, stack);
					if (recursive != null && !recursive.isEmpty())
					{
						ret.addAll(recursive);
					}
				}
			}
		}
		this.recursiveCount--;
		return ret;
	}

	private List<ItemStack> squashList(List<ItemStack> ingredients)
	{
		if (ingredients == null || ingredients.isEmpty())
		{
			return null;
		}
		List<ItemStack> ret = new LinkedList<>();
		for (ItemStack stack : ingredients)
		{
			boolean matched = false;
			for (ItemStack stack1 : ret)
			{
				if (GCItemData.sameItemAndMetadata(stack, stack1))
				{
					matched = true;
					stack1.grow(stack.getCount());
					break;
				}
			}
			if (!matched)
			{
				ret.add(stack);
			}
		}
		return ret;
	}

	private List<ItemStack> randomChanceList(List<ItemStack> ingredients)
	{
		if (ingredients == null || ingredients.isEmpty())
		{
			return null;
		}
		List<ItemStack> ret = new LinkedList<>();
		for (ItemStack stack : ingredients)
		{
			int count = stack.getCount();
			int result = 0;
			for (int i = 0; i < count; i++)
			{
				if (this.getLevel().getRandom().nextFloat() < SALVAGE_CHANCE)
				{
					result++;
				}
			}
			if (result > 0)
			{
				stack.setCount(result);
				ret.add(stack);
			}
		}
		return ret;
	}

	private List<ItemStack> getIngredients(ItemStack stack)
	{
		for (INasaWorkbenchRecipe recipe : knownRecipes)
		{
			ItemStack test = recipe.getRecipeOutput();
			if (GCItemData.sameItemAndMetadata(test, stack) && test.getCount() == 1)
			{
				return toItemStackList(recipe.getRecipeInput().values());
			}
		}
		if (!(this.getLevel() instanceof ServerLevel level))
		{
			return null;
		}
		ContextMap context = SlotDisplayContext.fromLevel(level);
		for (RecipeHolder<?> recipe : level.getServer().getRecipeManager().getRecipes())
		{
			for (RecipeDisplay display : recipe.value().display())
			{
				List<SlotDisplay> inputs = switch (display)
				{
					case ShapedCraftingRecipeDisplay shaped -> shaped.ingredients();
					case ShapelessCraftingRecipeDisplay shapeless -> shapeless.ingredients();
					default -> List.of();
				};
				if (inputs.isEmpty())
				{
					continue;
				}

				ItemStack output = display.result().resolveForFirstStack(context);
				if (output.getCount() == 1 && GCItemData.sameItemAndMetadata(output, stack))
				{
					List<ItemStack> result = new LinkedList<>();
					for (SlotDisplay input : inputs)
					{
						ItemStack ingredient = input.resolveForFirstStack(context);
						if (!ingredient.isEmpty())
						{
							result.add(GCItemData.variant(ingredient) == RecipeItemTags.WILDCARD_VALUE
								? new ItemStack(ingredient.getItem(), ingredient.getCount()) : ingredient.copy());
						}
					}
					return result;
				}
			}
		}
		return null;
	}

	private List<ItemStack> toItemStackList(Collection<ItemStack> inputs)
	{
		List<ItemStack> ret = new LinkedList<>();
		for (ItemStack o : inputs)
		{
			if (o != null && !o.isEmpty())
			{
				ret.add(o.copy());
			}
		}
		return ret;
	}

	private void addToOutputMatrix(ItemStack stack)
	{
		for (int i = 2; i < 11; i++)
		{
			if (this.getInventory().get(i).isEmpty())
			{
				this.getInventory().set(i, stack);
				return;
			}
			if (!(GCItemData.sameItemAndMetadata(stack, this.getInventory().get(i))))
			{
				continue;
			}
			int size = this.getInventory().get(i).getCount();
			if (size + stack.getCount() < this.getMaxStackSize())
			{
				this.getInventory().get(i).grow(stack.getCount());
				return;
			}
			this.getInventory().get(i).setCount(this.getMaxStackSize());
			stack.shrink(this.getMaxStackSize() - size);
		}
		GCCoreUtil.spawnItem(this.getLevel(), this.getBlockPos(), stack);
	}

	@Override
	public void loadAdditional(ValueInput par1NBTTagCompound)
	{
		super.loadAdditional(par1NBTTagCompound);
		this.processTicks = par1NBTTagCompound.getIntOr("smeltingTicks", 0);

		this.readMachineSidesFromNBT(par1NBTTagCompound); // Needed by
		                                                  // IMachineSides
	}

	@Override
	public void saveAdditional(ValueOutput nbt)
	{
		super.saveAdditional(nbt);
		nbt.putInt("smeltingTicks", this.processTicks);

		this.addMachineSidesToNBT(nbt); // Needed by IMachineSides
	}

	@Override
	public boolean canPlaceItem(int slotID, ItemStack itemStack)
	{
		if (slotID == 0)
		{
			return itemStack != null && !itemStack.isEmpty() && ItemElectricBase.isElectricItem(itemStack);
		}

		return slotID == 1;
	}

	@Override
	public int[] getSlotsForFace(Direction side)
	{
		if (side == Direction.DOWN)
		{
			return new int[] {2, 3, 4, 5, 6, 7, 8, 9, 10};
		}

		return new int[] {1};
	}

	@Override
	public boolean canTakeItemThroughFace(int slotID, ItemStack par2ItemStack, Direction par3)
	{
		return slotID >= 2;
	}

	@Override
	public boolean shouldUseEnergy()
	{
		return this.processTicks > 0;
	}

	@Override
	public Direction byIndex()
	{
		return BlockMachineBase.byIndex(this.getLevel().getBlockState(getBlockPos()));
	}

	@Override
	public Direction getElectricInputDirection()
	{
		switch (this.getSide(MachineSide.ELECTRIC_IN))
		{
			case RIGHT:
				return byIndex().getCounterClockWise();
			case REAR:
				return byIndex().getOpposite();
			case TOP:
				return Direction.UP;
			case BOTTOM:
				return Direction.DOWN;
			case LEFT:
			default:
				return byIndex().getClockWise();
		}
	}

	@Override
	public ItemStack getBatteryInSlot()
	{
		return this.getItem(0);
	}

	// ------------------
	// Added these methods and field to implement IMachineSides properly
	// ------------------
	@Override
	public MachineSide[] listConfigurableSides()
	{
		return new MachineSide[] {MachineSide.ELECTRIC_IN};
	}

	@Override
	public Face[] listDefaultFaces()
	{
		return new Face[] {Face.LEFT};
	}

	private MachineSidePack[] machineSides;

	@Override
	public synchronized MachineSidePack[] getAllMachineSides()
	{
		if (this.machineSides == null)
		{
			this.initialiseSides();
		}

		return this.machineSides;
	}

	@Override
	public void setupMachineSides(int length)
	{
		this.machineSides = new MachineSidePack[length];
	}

	@Override
	public void onLoad()
	{
		this.clientOnLoad();
	}

	@Override
	public IMachineSidesProperties getConfigurationType()
	{
		return BlockMachine2.MACHINESIDES_RENDERTYPE;
	}
	// ------------------END OF IMachineSides implementation

	@Override
	@Deprecated
	@ForRemoval(deadline = "4.1.0")
	@ReplaceWith("byIndex()")
	public Direction getFront()
	{
		return this.byIndex();
	}
}
