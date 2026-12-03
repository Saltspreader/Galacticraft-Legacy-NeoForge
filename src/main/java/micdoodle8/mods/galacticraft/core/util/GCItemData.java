package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.core.items.ItemBattery;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import java.util.function.Consumer;
import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;

public final class GCItemData
{
    private GCItemData()
    {
    }

    public static Item.Properties properties(String namespace, String name)
    {
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
    }

    public static String translationKey(ItemStack stack)
    {
        Item item = stack.getItem();
        if (item.getName(stack).getContents() instanceof TranslatableContents contents)
        {
            return contents.getKey();
        }
        return item.getDescriptionId();
    }

    public static String legacyItemKey(Item item)
    {
        return "item." + localDescriptionId(item.getDescriptionId());
    }

    public static String legacyBlockKey(Block block)
    {
        return "tile." + localDescriptionId(block.getDescriptionId());
    }

    private static String localDescriptionId(String id)
    {
        int prefix = id.indexOf('.');
        if (prefix < 0)
        {
            return id;
        }

        int namespaceEnd = id.indexOf('.', prefix + 1);
        if (namespaceEnd > prefix)
        {
            String namespace = id.substring(prefix + 1, namespaceEnd);
            if (namespace.equals(Constants.MOD_ID_CORE) || namespace.equals(Constants.MOD_ID_PLANETS) || namespace.equals("minecraft"))
            {
                return id.substring(namespaceEnd + 1);
            }
        }
        return id.substring(prefix + 1);
    }

    public static DataResult<ItemStack> readSavedStack(CompoundTag tag, HolderLookup.Provider registries, int dataVersion)
    {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        if (!tag.contains("Count"))
        {
            return ItemStack.CODEC.parse(ops, tag);
        }

        int currentVersion = SharedConstants.getCurrentVersion().dataVersion().version();
        var fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, tag), dataVersion, currentVersion);
        return ItemStack.CODEC.parse(ops, fixed.getValue()).map(stack -> {
            String id = tag.getStringOr("id", "");
            if (id.startsWith(Constants.MOD_ID_CORE + ":") || id.startsWith(Constants.MOD_ID_PLANETS + ":"))
            {
                int damage = tag.getIntOr("Damage", 0);
                setLegacyMetadata(stack, damage);
                if (stack.getItem() instanceof ItemBattery && damage >= 100 && !read(stack).contains("electricity"))
                {
                    stack.set(DataComponents.MAX_STACK_SIZE, 4);
                }
            }
            return stack;
        });
    }

    public static CompoundTag read(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> change)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
    }

    public static void setData(ItemStack stack, CompoundTag data)
    {
        if (data == null || data.isEmpty())
        {
            stack.remove(DataComponents.CUSTOM_DATA);
        }
        else
        {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        }
    }

    public static ItemStack variantStack(ItemLike item, int count, int variant)
    {
        ItemStack stack = new ItemStack(item, count);
        if (variant != 0)
        {
            setInt(stack, "GalacticraftVariant", variant);
        }
        return stack;
    }

    public static ItemStack fromLegacyMetadata(ItemLike item, int count, int metadata)
    {
        ItemStack stack = new ItemStack(item, count);
        if (metadata != 0)
        {
            setLegacyMetadata(stack, metadata);
        }
        return stack;
    }

    public static void setLegacyMetadata(ItemStack stack, int metadata)
    {
        if (stack.isEmpty())
        {
            return;
        }

        if (stack.isDamageableItem() && metadata != Short.MAX_VALUE)
        {
            stack.setDamageValue(metadata);
            CompoundTag data = read(stack);
            if (data.contains("GalacticraftVariant") || data.contains("Damage"))
            {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
                    tag.remove("GalacticraftVariant");
                    tag.remove("Damage");
                });
            }
        }
        else
        {
            setInt(stack, "GalacticraftVariant", metadata);
        }
    }

    public static int variant(ItemStack stack)
    {
        CompoundTag data = read(stack);
        return data.getIntOr("GalacticraftVariant", data.getIntOr("Damage", stack.getDamageValue()));
    }

    public static boolean sameItemAndMetadata(ItemStack first, ItemStack second)
    {
        return ItemStack.isSameItem(first, second) && variant(first) == variant(second);
    }

    public static void setInt(ItemStack stack, String key, int value)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putInt(key, value));
    }

    public static Optional<Integer> rocketFuel(ItemStack stack)
    {
        CompoundTag data = read(stack);
        return data.contains("RocketFuel") ? Optional.of(data.getIntOr("RocketFuel", 0)) : Optional.empty();
    }

    public static void setElectricity(ItemStack stack, float electricity)
    {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, data -> data.putFloat("electricity", electricity));
    }
}
