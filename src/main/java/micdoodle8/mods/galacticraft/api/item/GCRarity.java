/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.item;

import net.minecraft.ChatFormatting;

public interface GCRarity
{
    default ChatFormatting getColor()
    {
        return ChatFormatting.BLUE;
    }
    
    default String getName()
    {
        return "Space";
    }
}
