/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */
package micdoodle8.mods.galacticraft.core.util;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import javax.annotation.Nullable;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.entity.Entity;
//import cpw.mods.fml.common.Loader;
//import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import net.neoforged.fml.ModList;
import net.minecraft.core.registries.BuiltInRegistries;
import micdoodle8.mods.galacticraft.core.recipe.RecipeItemTags;

import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;

@SuppressWarnings({"rawtypes", "unchecked"})
public class CompatibilityManager
{
    public final static String modidIC2               = "ic2";
    public final static String modidMekanism          = "mekanism";
    public final static String modidBuildcraft        = "buildcraftcore";
    public final static String modBCraftTransport     = "buildcrafttransport";
    public final static String modBCraftEnergy        = "buildcraftenergy";
    public static boolean      PlayerAPILoaded        = ModList.get().isLoaded("PlayerAPI");
    public static boolean      RenderPlayerAPILoaded  = ModList.get().isLoaded("RenderPlayerAPI");
    public static boolean      modJEILoaded           = ModList.get().isLoaded("jei");
    private static boolean     modIc2Loaded           = ModList.get().isLoaded(modidIC2);
    private static boolean     modICClassicLoaded;
    public static boolean      modBCraftLoaded        = ModList.get().isLoaded(modidBuildcraft);
    private static boolean     modBCraftEnergyLoaded  = ModList.get().isLoaded(modBCraftEnergy);
    private static boolean     modBCraftTransportLoaded;
    private static boolean     modGTLoaded;
    private static boolean     modTELoaded            = ModList.get().isLoaded("thermalexpansion");
    private static boolean     modMekLoaded           = ModList.get().isLoaded(modidMekanism);
    private static boolean     modAetherIILoaded;
    private static boolean     modAppEngLoaded;
    private static boolean     modPneumaticCraftLoaded;
    private static boolean     modBOPLoaded           = ModList.get().isLoaded("biomesoplenty");
    private static boolean     modEIOLoaded           = ModList.get().isLoaded("enderio");
    public static boolean      modAALoaded            = ModList.get().isLoaded("actuallyadditions");
    private static boolean     spongeLoaded;
    private static boolean     modMatterOverdriveLoaded;
    private static boolean     wailaLoaded;
    public static boolean      isSmartMovingLoaded    = ModList.get().isLoaded("smartmoving");
    public static boolean      isTConstructLoaded     = ModList.get().isLoaded("tconstruct");
    public static boolean      isWitcheryLoaded       = ModList.get().isLoaded("witchery");
    public static boolean      isCubicChunksLoaded;
    public static Class<?>     classGTOre             = null;
    private static Method      spongeOverrideSet      = null;
    private static Method      spongeOverrideGet      = null;
    public static Class        classBCTransportPipeTile;
    public static Class        classBOPWorldType      = null;
    public static Class        classBOPws             = null;
    public static Class        classBOPwcm            = null;
    public static Class        classIC2wrench         = null;
    public static Class        classIC2wrenchElectric = null;
    private static Method      androidPlayerGet;
    private static Method      androidPlayerIsAndroid;

    public static void checkForCompatibleMods()
    {
        if (ModList.get().isLoaded("gregtech") || ModList.get().isLoaded("gregtech_addon"))
        {
            CompatibilityManager.modGTLoaded = true;
        }
        if (CompatibilityManager.modMekLoaded)
        {
            GalacticraftCore.logger.info("Activating Mekanism compatibility.");
        }
        if (CompatibilityManager.modTELoaded)
        {
            GalacticraftCore.logger.info("Activating ThermalExpansion compatibility features.");
        }
        if (CompatibilityManager.isTConstructLoaded)
        {
            GalacticraftCore.logger.info("Activating Tinker's Construct compatibility features.");
        }
        if (CompatibilityManager.modIc2Loaded)
        {
            if (tryClass("ic2.api.classic.addon.IC2Plugin") != null)
            {
                modICClassicLoaded = true;
            }
            try
            {
                classIC2wrench = tryClass("ic2.core.item.tool.ItemToolWrench");
                classIC2wrenchElectric = tryClass("ic2.core.item.tool.ItemToolWrenchElectric");
                GalacticraftCore.logger.info("Activating IndustrialCraft2 compatibility features.");
            } catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        if (ModList.get().isLoaded(modBCraftTransport))
        {
            CompatibilityManager.modBCraftTransportLoaded = true;
            try
            {
                classBCTransportPipeTile = Class.forName("buildcraft.transport.tile.TilePipeHolder");
            } catch (Exception e)
            {
                e.printStackTrace();
            }
            if (CompatibilityManager.classBCTransportPipeTile == null)
            {
                CompatibilityManager.modBCraftTransportLoaded = false;
            } else
            {
                GalacticraftCore.logger.info("Activating BuildCraft Transport (Pipes) compatibility features.");
            }
        }
        if (CompatibilityManager.modBOPLoaded)
        {
            try
            {
                classBOPWorldType = Class.forName("biomesoplenty.common.world.WorldTypeBOP");
                classBOPws = Class.forName("biomesoplenty.common.world.BOPWorldSettings");
                classBOPwcm = Class.forName("biomesoplenty.common.world.BiomeProviderBOP");
                GalacticraftCore.logger.info("Activating Biomes O'Plenty compatibility feature.");
            } catch (Exception e)
            {
                e.printStackTrace();
            }
        }
        if (ModList.get().isLoaded("aetherii"))
        {
            CompatibilityManager.modAetherIILoaded = true;
            GalacticraftCore.logger.info("Activating AetherII compatibility feature.");
        }
        if (ModList.get().isLoaded("appliedenergistics2"))
        {
            CompatibilityManager.modAppEngLoaded = true;
            GalacticraftCore.logger.info("Activating AppliedEnergistics2 compatibility features.");
        }
        if (ModList.get().isLoaded("pneumaticcraft"))
        {
            CompatibilityManager.modPneumaticCraftLoaded = true;
            GalacticraftCore.logger.info("Activating PneumaticCraft compatibility features.");
        }
        if (ModList.get().isLoaded("waila"))
        {
            CompatibilityManager.wailaLoaded = true;
            GalacticraftCore.logger.info("Activating WAILA compatibility features.");
        }
        if (ModList.get().isLoaded("sponge"))
        {
            try
            {
                Class clazz = Class.forName("org.spongepowered.common.interfaces.world.gen.IMixinChunkProviderServer");
                spongeOverrideSet = clazz.getMethod("setForceChunkRequests", boolean.class);
                spongeOverrideGet = clazz.getMethod("getForceChunkRequests");
                spongeLoaded = true;
            } catch (Exception e)
            {
                try
                {
                    Class clazz = Class.forName("org.spongepowered.common.bridge.world.chunk.ChunkProviderServerBridge");
                    spongeOverrideSet = clazz.getMethod("bridge$setForceChunkRequests", boolean.class);
                    spongeOverrideGet = clazz.getMethod("bridge$getForceChunkRequests");
                    spongeLoaded = true;
                } catch (Exception enew)
                {
                    enew.printStackTrace();
                }
            }
        }
        if (ModList.get().isLoaded("cubicchunks"))
        {
            CompatibilityManager.isCubicChunksLoaded = true;
        }
        if (ModList.get().isLoaded("matteroverdrive"))
        {
            try
            {
                Class<?> androidPlayer     = Class.forName("matteroverdrive.entity.android_player.AndroidPlayer");
                Class<?> androidCapability = Class.forName("matteroverdrive.entity.player.MOPlayerCapabilityProvider");
                CompatibilityManager.androidPlayerGet = androidCapability.getMethod("GetAndroidCapability", Entity.class);
                CompatibilityManager.androidPlayerIsAndroid = androidPlayer.getMethod("isAndroid");
                CompatibilityManager.modMatterOverdriveLoaded = true;
            } catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }

    public static void registerLegacyCoalTags()
    {
        if (CompatibilityManager.isIc2ClassicLoaded())
        {
            Item ic2Coal = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("ic2", "itemmisc")).orElse(null);
            // Coal Chunk
            RecipeItemTags.registerOre("coal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 252));
            // Coal Ball
            RecipeItemTags.registerOre("coal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 250));
            // Compressed Coal Ball
            RecipeItemTags.registerOre("compressedCoal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 251));
            // Charcoal Block
            RecipeItemTags.registerOre("blockCharcoal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 250));
        } else if (CompatibilityManager.isIc2Loaded())
        {
            Item ic2Coal = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("ic2", "crafting")).orElse(null);
            // Coal Chunk
            RecipeItemTags.registerOre("coal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 18));
            // Coal Ball
            RecipeItemTags.registerOre("coal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 16));
            // Compressed Coal Ball
            RecipeItemTags.registerOre("compressedCoal", GCItemData.fromLegacyMetadata(ic2Coal, 1, 17));
        }
        RecipeItemTags.registerOre("charcoal", new ItemStack(Items.CHARCOAL));
    }

    @Nullable
    private static Class<?> tryClass(String name)
    {
        try
        {
            return Class.forName(name);
        } catch (ClassNotFoundException e)
        {
            return null;
        }
    }

    public static boolean isIc2Loaded()
    {
        return CompatibilityManager.modIc2Loaded;
    }

    public static boolean isIc2ClassicLoaded()
    {
        return CompatibilityManager.modICClassicLoaded;
    }

    public static boolean isBCraftTransportLoaded()
    {
        return CompatibilityManager.modBCraftTransportLoaded;
    }

    public static boolean isBCraftEnergyLoaded()
    {
        return CompatibilityManager.modBCraftEnergyLoaded;
    }

    public static boolean isTELoaded()
    {
        return CompatibilityManager.modTELoaded;
    }

    public static boolean isMekanismLoaded()
    {
        return CompatibilityManager.modMekLoaded;
    }

    public static boolean isGTLoaded()
    {
        return CompatibilityManager.modGTLoaded;
    }

    public static boolean isAIILoaded()
    {
        return CompatibilityManager.modAetherIILoaded;
    }

    public static boolean isAppEngLoaded()
    {
        return CompatibilityManager.modAppEngLoaded;
    }

    public static boolean isBOPLoaded()
    {
        return CompatibilityManager.modBOPLoaded;
    }

    public static boolean isBOPWorld(Object worldType)
    {
        if (modBOPLoaded && classBOPWorldType != null && classBOPws != null && classBOPwcm != null)
        {
            return classBOPWorldType.isInstance(worldType);
        }
        return false;
    }

    public static boolean isPneumaticCraftLoaded()
    {
        return CompatibilityManager.modPneumaticCraftLoaded;
    }

    public static boolean isWailaLoaded()
    {
        return CompatibilityManager.wailaLoaded;
    }

    public static void spongeOverrideStart(ServerLevel w)
    {
    }

    public static boolean forceLoadChunks(ServerLevel w)
    {
        Boolean spongeForceChunksPrevious = null;
        if (spongeLoaded)
        {
            var chunkSource = w.getChunkSource();
            try
            {
                spongeForceChunksPrevious = (Boolean) spongeOverrideGet.invoke(chunkSource);
                spongeOverrideSet.invoke(chunkSource, true);
            } catch (Exception ignore)
            {
            }
        }
        return Boolean.TRUE.equals(spongeForceChunksPrevious);
    }

    public static void forceLoadChunksEnd(ServerLevel w, boolean previous)
    {
        if (spongeLoaded)
        {
            try
            {
                spongeOverrideSet.invoke(w.getChunkSource(), previous);
            } catch (Exception ignore)
            {
            }
        }
    }

    public static void registerMicroBlocks()
    {
        try
        {
            Class clazz = Class.forName("codechicken.microblock.MicroMaterialRegistry");
            if (clazz != null)
            {
                Method   registerMethod = null;
                Method[] methodz        = clazz.getMethods();
                for (Method m : methodz)
                {
                    if (m.getName().equals("registerMaterial"))
                    {
                        registerMethod = m;
                        break;
                    }
                }
                Class<?> clazzbm = Class.forName("codechicken.microblock.BlockMicroMaterial");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.basicBlock, 3), "tile.gcBlockCore.decoblock1");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.basicBlock, 4), "tile.gcBlockCore.decoblock2");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.basicBlock, 9), "tile.gcBlockCore.copperBlock");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.basicBlock, 10), "tile.gcBlockCore.tinBlock");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.basicBlock, 11), "tile.gcBlockCore.aluminumBlock");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.basicBlock, 12), "tile.gcBlockCore.meteorironBlock");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.blockMoon, 3), "tile.moonBlock.moondirt");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.blockMoon, 4), "tile.moonBlock.moonstone");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.blockMoon, 5), "tile.moonBlock.moongrass");
                registerMethod.invoke(null, clazzbm.getConstructor(Block.class, int.class).newInstance(GCBlocks.blockMoon, 14), "tile.moonBlock.bricks");
                GalacticraftCore.logger.info("Activating CodeChicken Microblocks compatibility.");
            }
        } catch (Exception e)
        {
        }
    }

    public static boolean isAndroid(Player player)
    {
        if (CompatibilityManager.modMatterOverdriveLoaded)
        {
            //          Equivalent to:
            //            AndroidPlayer androidPlayer = AndroidPlayer.get(player);
            //            return (androidPlayer != null && androidPlayer.isAndroid());
            try
            {
                Object androidPlayer = CompatibilityManager.androidPlayerGet.invoke(null, player);
                if (androidPlayer != null)
                {
                    return (Boolean) CompatibilityManager.androidPlayerIsAndroid.invoke(androidPlayer);
                }
            } catch (Exception ignore)
            {
            }
        }
        return false;
    }

    public static boolean useAluDust()
    {
        return modIc2Loaded || modAppEngLoaded || modTELoaded || modEIOLoaded || modAALoaded;
    }
}
