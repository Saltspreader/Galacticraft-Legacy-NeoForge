package micdoodle8.mods.galacticraft.core.util;

import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

@ParametersAreNonnullByDefault
public final class I18nUtil
{

    public static final I18nUtil instance = new I18nUtil();

    public String getKey(String prefix, Identifier name)
    {
        return prefix + "." + name.getNamespace() + "." + name.getPath();
    }

    public String getKey(Block block, String key)
    {
        return getKey("tile", Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(block))) + "." + key;
    }

    public String getKey(Item item, String key)
    {
        return getKey("item", Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item))) + "." + key;
    }

    /**
     * Check whether or not the key is in the translation file. You do not need to call this in most
     * cases, translation attempts just return the key if it is not found.
     *
     * @param key The key, checked as-is
     * @return If the key exists
     */
    public boolean hasKey(String key)
    {
        return Language.getInstance().has(key);
    }

    public String translate(String key, Object... params)
    {
        return Component.translatable(key, params).getString();
    }

    public String translatedName(Block block)
    {
        return block.getName().getString();
    }

    public String translatedName(Item item)
    {
        return translatedName(item.getDefaultInstance());
    }

    public String translatedName(ItemStack stack)
    {
        return stack.getHoverName().getString();
    }

    /**
     * Translates a key under the block's registry name.
     */
    public String subText(Block block, String key, Object... params)
    {
        return translate(getKey(block, key), params);
    }

    public String subText(Item item, String key, Object... params)
    {
        return translate(getKey(item, key), params);
    }

    public String miscText(String key, Object... params)
    {
        return translate("misc." + key, params);
    }
}
