package micdoodle8.mods.galacticraft.core.util;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class GCDyeColors
{
    private GCDyeColors()
    {
    }

    public static int toLegacyDamage(DyeColor color)
    {
        return 15 - color.getId();
    }

    public static DyeColor fromLegacyDamage(int damage)
    {
        return damage < 0 || damage > 15 ? DyeColor.BLACK : DyeColor.byId(15 - damage);
    }

    public static Item dyeItem(DyeColor color)
    {
        return Items.DYE.pick(color);
    }
}
