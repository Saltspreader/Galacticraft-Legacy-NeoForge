/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.util.Optional;

import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

public enum Compatibility
{

    ACTUALLYADDITIONS("actuallyadditions"),
    APPLIEDENERGISTICS2("appliedenergistics2"),
    BIOMESOPLENTY("biomesoplenty"),
    BUILDCRAFT("buildcraftcore"),
    BUILDCRAFT_TRANSPORT("buildcrafttransport"),
    BUILDCRAFT_ENERGY("buildcraftenergy"),
    CUBIC_CHUNKS("cubicchunks"),
    ENDERIO("enderio"),
    GRECHTECH("gregtech", "gregtech_addon"),
    INDUSTRIALCRAFT("ic2"),
    JEI("jei"),
    MATTEROVERDRIVE("matteroverdrive"),
    MEKANISM("mekanism"),
    PLAYER_API("PlayerAPI"),
    RENDER_PLAYER_API("RenderPlayerAPI"),
    PNEUMATICCRAFT("pneumaticcraft"),
    SPONGEFORGE("spongeforge"),
    TINKERS_CONSTRUCT("tconstruct"),
    WAILA("waila");


    private final String modid;
    private final String alternateId;

    Compatibility(String modid, String alternateId)
    {
        this.modid = modid;
        this.alternateId = alternateId;
    }

    Compatibility(String modid)
    {
        this(modid, modid);
    }

    public String modid()
    {
        return this.modid;
    }

    private Optional<IModInfo> modInfo(String id)
    {
        return ModList.get().getMods().stream().filter(mod -> mod.getModId().equals(id)).findFirst();
    }

    private Optional<IModInfo> modInfo()
    {
        return this.modInfo(this.modid).or(() -> this.modInfo(this.alternateId));
    }

    public String displayName()
    {
        return this.modInfo().map(IModInfo::getDisplayName).orElse("");
    }

    public boolean isLoaded()
    {
        return ModList.get().isLoaded(this.modid) || ModList.get().isLoaded(this.alternateId);
    }

    public String getVersion()
    {
        return this.modInfo().map(mod -> mod.getVersion().toString()).orElse("unspecified");
    }
}
