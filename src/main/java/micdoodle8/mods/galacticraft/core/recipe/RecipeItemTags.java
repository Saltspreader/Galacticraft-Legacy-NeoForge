/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.base.CaseFormat;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Resolves recipe names from legacy saves and configuration against current item tags. */
public final class RecipeItemTags
{
    public static final int WILDCARD_VALUE = Short.MAX_VALUE;

    private static final Map<String, String> TAG_FOLDERS = Map.ofEntries(
        Map.entry("ore", "ores"),
        Map.entry("ingot", "ingots"),
        Map.entry("block", "storage_blocks"),
        Map.entry("dust", "dusts"),
        Map.entry("nugget", "nuggets"),
        Map.entry("plate", "plates"),
        Map.entry("compressed", "plates"),
        Map.entry("gem", "gems"),
        Map.entry("rod", "rods"),
        Map.entry("shard", "shards"),
        Map.entry("dye", "dyes")
    );

    // Tags contain items only. The local entries retain each Galacticraft stack's variant.
    private static final Map<String, NonNullList<ItemStack>> LOCAL_INGREDIENTS = new LinkedHashMap<>();
    private static final Map<String, Integer> ORE_IDS = new LinkedHashMap<>();

    private RecipeItemTags()
    {
    }

    public static synchronized void registerOre(String name, ItemStack stack)
    {
        if (!stack.isEmpty())
        {
            getOreID(name);
            NonNullList<ItemStack> entries = LOCAL_INGREDIENTS.computeIfAbsent(name, unused -> NonNullList.create());
            if (entries.stream().noneMatch(entry -> ItemStack.isSameItemSameComponents(entry, stack)))
            {
                entries.add(stack.copy());
            }
        }
    }

    public static synchronized NonNullList<ItemStack> getOres(String name)
    {
        NonNullList<ItemStack> result = NonNullList.create();
        List<ItemStack> local = LOCAL_INGREDIENTS.get(name);
        if (local != null)
        {
            local.forEach(stack -> result.add(stack.copy()));
        }

        if (name.contains(":"))
        {
            addTag(result, Identifier.tryParse(name));
        }
        else
        {
            String path = commonTagPath(name);
            if (path != null)
            {
                addTag(result, Identifier.tryBuild("c", path));
                addTag(result, Identifier.tryBuild("forge", path));
            }
        }

        // These vanilla ingredients are also queried during recipe setup, before tags are loaded.
        switch (name)
        {
        case "chestWood" ->
        {
            addItem(result, Items.CHEST);
            addItem(result, Items.TRAPPED_CHEST);
        }
        case "blockIron" -> addItem(result, Items.IRON_BLOCK);
        case "dustGlowstone" -> addItem(result, Items.GLOWSTONE_DUST);
        case "dustRedstone" -> addItem(result, Items.REDSTONE);
        case "dyeBlue" -> addItem(result, Items.DYE.pick(DyeColor.BLUE));
        case "dyeCyan" -> addItem(result, Items.DYE.pick(DyeColor.CYAN));
        case "dyeGreen" -> addItem(result, Items.DYE.pick(DyeColor.GREEN));
        case "dyeLime" -> addItem(result, Items.DYE.pick(DyeColor.LIME));
        case "dyeMagenta" -> addItem(result, Items.DYE.pick(DyeColor.MAGENTA));
        case "dyeOrange" -> addItem(result, Items.DYE.pick(DyeColor.ORANGE));
        case "dyeRed" -> addItem(result, Items.DYE.pick(DyeColor.RED));
        case "dyeYellow" -> addItem(result, Items.DYE.pick(DyeColor.YELLOW));
        case "leather" -> addItem(result, Items.LEATHER);
        case "oreCoal" -> { addItem(result, Items.COAL_ORE); addItem(result, Items.DEEPSLATE_COAL_ORE); }
        case "oreDiamond" -> { addItem(result, Items.DIAMOND_ORE); addItem(result, Items.DEEPSLATE_DIAMOND_ORE); }
        case "oreGold" -> { addItem(result, Items.GOLD_ORE); addItem(result, Items.DEEPSLATE_GOLD_ORE); }
        case "oreLapis" -> { addItem(result, Items.LAPIS_ORE); addItem(result, Items.DEEPSLATE_LAPIS_ORE); }
        case "oreRedstone" -> { addItem(result, Items.REDSTONE_ORE); addItem(result, Items.DEEPSLATE_REDSTONE_ORE); }
        case "slimeball" -> addItem(result, Items.SLIME_BALL);
        case "stickWood" -> addItem(result, Items.STICK);
        case "stone" -> addItem(result, Items.STONE);
        case "string" -> addItem(result, Items.STRING);
        case "coal", "itemCoal" -> addItem(result, Items.COAL);
        case "charcoal", "itemCharcoal" -> addItem(result, Items.CHARCOAL);
        default -> { }
        }
        if (isCopperIngotName(name))
        {
            if (ConfigManagerCore.canUseVanillaCopper)
            {
                addItem(result, Items.COPPER_INGOT);
            }
            else
            {
                result.removeIf(stack -> stack.is(Items.COPPER_INGOT));
            }
        }
        return result;
    }

    public static boolean isCopperIngotName(String name)
    {
        return name.equals("ingotCopper") || name.equals("c:ingots/copper") || name.equals("forge:ingots/copper");
    }

    private static void addTag(NonNullList<ItemStack> entries, Identifier id)
    {
        if (id != null)
        {
            TagKey<Item> key = TagKey.create(Registries.ITEM, id);
            BuiltInRegistries.ITEM.getTagOrEmpty(key).forEach(holder -> addItem(entries, holder.value()));
        }
    }

    private static void addItem(NonNullList<ItemStack> entries, Item item)
    {
        ItemStack stack = new ItemStack(item);
        if (entries.stream().noneMatch(entry -> ItemStack.isSameItemSameComponents(entry, stack)))
        {
            entries.add(stack);
        }
    }

    private static String commonTagPath(String name)
    {
        if (name.equals("chestWood"))
        {
            return "chests/wooden";
        }
        if (name.equals("string"))
        {
            return "strings";
        }
        for (var folder : TAG_FOLDERS.entrySet())
        {
            String prefix = folder.getKey();
            if (name.startsWith(prefix) && name.length() > prefix.length()
                    && Character.isUpperCase(name.charAt(prefix.length())))
            {
                String material = name.substring(prefix.length());
                if (material.equals("Aluminium") || material.equals("NaturalAluminum"))
                {
                    material = "Aluminum";
                }
                return folder.getValue() + "/" + CaseFormat.UPPER_CAMEL.to(CaseFormat.LOWER_UNDERSCORE, material);
            }
        }
        return null;
    }

    public static synchronized int getOreID(String name)
    {
        return ORE_IDS.computeIfAbsent(name, unused -> ORE_IDS.size());
    }

    public static synchronized String getOreName(int id)
    {
        return ORE_IDS.entrySet().stream()
            .filter(entry -> entry.getValue() == id)
            .map(Map.Entry::getKey)
            .findFirst().orElse("Unknown");
    }

    public static synchronized int[] getOreIDs(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return new int[0];
        }

        Set<String> names = new LinkedHashSet<>();
        LOCAL_INGREDIENTS.forEach((name, entries) ->
        {
            if (containsMatch(false, entries, stack))
            {
                names.add(name);
            }
        });
        stack.typeHolder().tags().forEach(key ->
        {
            Identifier id = key.location();
            if (!id.getNamespace().equals("c") && !id.getNamespace().equals("forge"))
            {
                return;
            }
            String path = id.getPath();
            switch (path)
            {
            case "chests/wooden" -> names.add("chestWood");
            case "strings" -> names.add("string");
            default -> TAG_FOLDERS.forEach((prefix, folder) ->
            {
                if (path.startsWith(folder + "/"))
                {
                    String material = path.substring(folder.length() + 1);
                    names.add(prefix + CaseFormat.LOWER_UNDERSCORE.to(CaseFormat.UPPER_CAMEL, material));
                }
            });
            }
        });
        if (stack.is(Items.COAL))
        {
            names.add("itemCoal");
            names.add("coal");
        }
        else if (stack.is(Items.CHARCOAL))
        {
            names.add("itemCharcoal");
            names.add("charcoal");
        }

        return names.stream().mapToInt(RecipeItemTags::getOreID).toArray();
    }

    public static boolean containsMatch(boolean strict, Iterable<ItemStack> targets, ItemStack... inputs)
    {
        for (ItemStack target : targets)
        {
            for (ItemStack input : inputs)
            {
                if (itemMatches(target, input, strict))
                {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean itemMatches(ItemStack target, ItemStack input, boolean strict)
    {
        if (target.isEmpty() || input.isEmpty())
        {
            return target.isEmpty() && input.isEmpty();
        }
        int variant = GCItemData.variant(target);
        return target.getItem() == input.getItem()
            && ((!strict && variant == WILDCARD_VALUE) || variant == GCItemData.variant(input));
    }
}
