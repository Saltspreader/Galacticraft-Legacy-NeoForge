package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.tile.IMultiBlock;
import java.util.Set;
import java.util.IdentityHashMap;
import java.util.Collections;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.galacticraft.api.vector.BlockTuple;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;


public class BlockUtil
{

    public static final String FULL_ID_MATCHER   = "^(?<resloc>(?<namespace>[a-z\\d\\._-]+):(?<path>[a-z\\d\\._-]+))(?::(?<meta>[0-9\\*]{1,}))?$";
    public static final String SHORTHAND_MATCHER = "^(?<resloc>[a-z\\d\\._-]+)(?::(?<meta>[0-9\\*]{1,}))?$";

    public static final Pattern FULL_ID_REGEX   = Pattern.compile(FULL_ID_MATCHER);
    public static final Pattern SHORTHAND_REGEX = Pattern.compile(SHORTHAND_MATCHER);

    public static NonNullList<ItemStack> getListFromStringArray(String[] strArr)
    {
        NonNullList<ItemStack> nnl = NonNullList.create();
        for (String str : strArr)
        {
            addToBlockStackList(getResloc(str), nnl);
        }
        return nnl;
    }

    public static NonNullList<MultiBlockStateHolder> getBlockStateHolderList(NonNullList<ItemStack> itemStacks)
    {
        final Map<Block, List<BlockState>> stateList = new HashMap<>();
        for (ItemStack stack : itemStacks)
        {
            Block b = ((BlockItem) stack.getItem()).getBlock();
            BlockState state = LegacyBlockMetadata.stateFor(b, GCItemData.variant(stack));
            if (stateList.keySet().contains(b))
            {
                if (!stateList.get(b).contains(state))
                {
                    stateList.get(b).add(state);
                }
            } else
            {
                List<BlockState> list = new ArrayList<>();
                list.add(state);
                stateList.put(b, list);
            }
        }

        NonNullList<MultiBlockStateHolder> mbsl = NonNullList.create();
        for (Entry<Block, List<BlockState>> e : stateList.entrySet())
        {
            mbsl.add(new MultiBlockStateHolder(e.getKey(), e.getValue()));
        }
        return mbsl;
    }

    public static BlockTuple getBlockTupleFromString(String string)
    {
        Block oldFormat = parseBlockFromOldConfigFormat(string);
        if (oldFormat != null)
        {
            GalacticraftCore.logger.debug("oldFormat: " + string);
            return new BlockTuple(oldFormat, parseMetaFromOldConfigFormat(string));
        }
        
        ItemStack stack = getItemStackFromString(string);
        return stack.getItem() instanceof BlockItem blockItem ? new BlockTuple(blockItem.getBlock(), GCItemData.variant(stack)) : null;
    }

    @Nullable
    private static Block parseBlockFromOldConfigFormat(String string)
    {
        Identifier id = Identifier.tryParse(string);
        return id == null ? null : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
    }

    private static int parseMetaFromOldConfigFormat(String string)
    {
        int lastColon = string.lastIndexOf(':');
        int meta      = -1;
        if (lastColon > 0)
        {
            try
            {
                meta = Integer.parseInt(string.substring(lastColon + 1, string.length()));
            } catch (NumberFormatException ex)
            {
            }
        }
        return meta;
    }

    public static ItemStack getItemStackFromString(String string)
    {
        return getItemStackFromResloc(getResloc(string));
    }

    private static void addToBlockStackList(Resloc resloc, NonNullList<ItemStack> nnl)
    {
        GalacticraftCore.logger.debug("Attempting to locate Block with ResourceLocation: " + resloc.toString() + " | Input: " + resloc.rawInput);
        Block block = BuiltInRegistries.BLOCK.getValue(resloc.id);
        if (resloc.isBlock(block))
        {
            ItemStack i = resloc.toItemStack(block);
            if (resloc.isWildcard() && block instanceof CreativeVariants variants)
            {
                variants.addCreativeVariants(nnl);
            } else
            {
                nnl.add(i);
            }
        } else
        {
            GalacticraftCore.logger.error("No block with ResourceLocation (" + resloc.rawInput + ") could be located. Skipping");
        }
    }

    private static ItemStack getItemStackFromResloc(Resloc resloc)
    {
        NonNullList<ItemStack> nnl = NonNullList.create();
        addToBlockStackList(resloc, nnl);
        return nnl.isEmpty() ? ItemStack.EMPTY : nnl.get(0);
    }

    public static Resloc getResloc(String string)
    {
        boolean isShorthand = string.matches(SHORTHAND_MATCHER);
        Matcher m           = isShorthand ? SHORTHAND_REGEX.matcher(string) : FULL_ID_REGEX.matcher(string);
        boolean found       = m.find();
        if (found)
        {
            if (m.group("meta") != null)
            {
                return Resloc.of(m.group("resloc"), m.group("meta"));
            }

            return Resloc.of(m.group("resloc"));
        }
        return Resloc.of("null");
    }


    public static class Resloc
    {

        private final Identifier id;
        private String rawInput;
        private int meta;

        public static Resloc of(String resourceName, String meta)
        {
            return new Resloc(resourceName, meta);
        }

        public static Resloc of(String resourceName)
        {
            return new Resloc(resourceName);
        }

        public Resloc(String resourceName)
        {
            this(resourceName, "");
        }

        public Resloc(String resourceName, String meta)
        {
            this.id = Identifier.parse(resourceName);
            this.rawInput = resourceName;
            setMetaValue(meta);
        }

        private void setMetaValue(String meta)
        {
            this.rawInput = meta.isEmpty() ? rawInput : rawInput + ":" + meta;
            this.meta = (meta.equals("*")) ? RecipeItemTags.WILDCARD_VALUE : safeParse(meta);
        }

        public boolean isBlock(Block block)
        {
            return this.id.equals(BuiltInRegistries.BLOCK.getKey(block));
        }

        @Override
        public String toString()
        {
            return this.id.toString();
        }

        private int safeParse(String str)
        {
            try
            {
                return Integer.parseInt(str);
            } catch (NumberFormatException e)
            {
                return 0;
            }
        }

        public int getMeta()
        {
            return this.meta;
        }

        public boolean isWildcard()
        {
            return this.meta == RecipeItemTags.WILDCARD_VALUE;
        }

        public ItemStack toItemStack(Block block)
        {
            return meta > 0 ? GCItemData.fromLegacyMetadata(block, 1, this.meta) : new ItemStack(block);
        }
    }

    public record MultiBlockStateHolder(Block getBlock, List<BlockState> getBlockstateList) { }

    public static int packedLight(Level level, BlockPos pos)
    {
        return LightCoordsUtil.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
    }

    public static void refreshBlockRender(Level level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
    }
    private static final ThreadLocal<Set<IMultiBlock>> ACTIVE_MULTIBLOCK_REMOVALS =
        ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

    public static void removeMultiblockFromPart(IMultiBlock multiblock, BlockEntity part)
    {
        Set<IMultiBlock> active = ACTIVE_MULTIBLOCK_REMOVALS.get();
        if (!active.add(multiblock))
        {
            return;
        }
        try
        {
            multiblock.onDestroy(part);
        }
        finally
        {
            active.remove(multiblock);
            if (active.isEmpty())
            {
                ACTIVE_MULTIBLOCK_REMOVALS.remove();
            }
        }
    }

    public static void destroyIfStillPlaced(BlockEntity entity, boolean drop)
    {
        Level level = entity.getLevel();
        BlockPos pos = entity.getBlockPos();
        if (level != null && level.getBlockState(pos).is(entity.getBlockState().getBlock()))
        {
            level.destroyBlock(pos, drop);
        }
    }

    public static BlockBehaviour.Properties properties(String namespace, String name)
    {
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id));
    }
    public static BlockState pickaxeReference(int tier)
    {
        return switch (tier)
        {
            case 0 -> Blocks.STONE.defaultBlockState();
            case 1 -> Blocks.IRON_ORE.defaultBlockState();
            case 2 -> Blocks.DIAMOND_ORE.defaultBlockState();
            case 3 -> Blocks.OBSIDIAN.defaultBlockState();
            default -> throw new IllegalArgumentException("Unsupported pickaxe tier: " + tier);
        };
    }

    public static boolean canHarvestWithPickaxe(Player player, int tier)
    {
        return player.getMainHandItem().isCorrectToolForDrops(pickaxeReference(tier));
    }

    public static float destroyProgress(BlockState state, BlockGetter level, Player player, BlockPos pos, float hardness, BlockState speedReference)
    {
        if (hardness < 0.0F)
        {
            return 0.0F;
        }
        int divisor = state.canHarvestBlock(level, pos, player) ? 30 : 100;
        return player.getDestroySpeed(speedReference, pos) / hardness / divisor;
    }
    public static int miningEnchantment(ServerLevel level, ItemInstance tool, ResourceKey<Enchantment> enchantment)
    {
        if (tool == null)
        {
            return 0;
        }
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
            .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, tool)).orElse(0);
    }

    public static boolean hasSilkTouch(LootParams.Builder loot)
    {
        return miningEnchantment(loot.getLevel(), loot.getOptionalParameter(LootContextParams.TOOL), Enchantments.SILK_TOUCH) > 0;
    }

    public static int fortune(LootParams.Builder loot)
    {
        return miningEnchantment(loot.getLevel(), loot.getOptionalParameter(LootContextParams.TOOL), Enchantments.FORTUNE);
    }

    public static int fortuneBonusOreCount(LootParams.Builder loot)
    {
        int fortune = fortune(loot);
        return fortune > 0 && loot.getLevel().getRandom().nextFloat() < fortune * 0.29F - 0.25F ? 2 : 1;
    }

    public static List<ItemStack> miningDrops(LootParams.Builder loot, ItemLike item, int count, int variant)
    {
        Float radius = loot.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
        if (radius != null && radius > 1.0F)
        {
            int surviving = 0;
            for (int i = 0; i < count; i++)
            {
                if (loot.getLevel().getRandom().nextFloat() <= 1.0F / radius)
                {
                    surviving++;
                }
            }
            count = surviving;
        }

        return count == 0 ? List.of() : List.of(GCItemData.fromLegacyMetadata(item, count, variant));
    }
}
