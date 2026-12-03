/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.datafix.types;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

public class TileFixer
{
    private final Map<String, Identifier> tileEntityNames = new HashMap<>();
    private final String namespace;

    protected TileFixer(String namespace)
    {
        this.namespace = namespace;
    }

    protected final void putFixEntry(String from)
    {
        putFixEntry(from, from.toLowerCase(Locale.ROOT).replace(' ', '_'));
    }

    protected final void putFixEntry(String from, String path)
    {
        String name = from.toLowerCase(Locale.ROOT);
        Identifier to = Identifier.fromNamespaceAndPath(this.namespace, path);
        this.tileEntityNames.put(name, to);
        this.tileEntityNames.put("minecraft:" + name, to);
        this.tileEntityNames.put(this.namespace + ":" + name.replace(' ', '_'), to);
    }

    public final void fixTagCompound(CompoundTag tag)
    {
        String original = tag.getStringOr("id", "");
        Identifier replacement = this.tileEntityNames.get(original.toLowerCase(Locale.ROOT));
        if (replacement != null && !replacement.toString().equals(original)
            && BuiltInRegistries.BLOCK_ENTITY_TYPE.containsKey(replacement))
        {
            tag.putString("id", replacement.toString());
        }
    }
}
