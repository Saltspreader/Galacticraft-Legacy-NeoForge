/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.planets.GCPlanetDimensions;
import micdoodle8.mods.galacticraft.core.dimension.GCDimensions;
import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.GCMachineMenus;
import net.minecraft.resources.ResourceKey;
import micdoodle8.mods.galacticraft.planets.asteroids.ConfigManagerAsteroids;
import micdoodle8.mods.galacticraft.planets.mars.ConfigManagerMars;
import micdoodle8.mods.galacticraft.planets.venus.ConfigManagerVenus;
import net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper;
import java.util.Map;
import java.util.LinkedHashMap;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.fml.LogicalSide;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.world.level.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.fml.loading.FMLEnvironment;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;


import micdoodle8.mods.galacticraft.annotations.ForRemoval;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.entities.EntityBuggy;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;

/**
 * Starting with Release 4.1.0 this class will be removed and all methods moved
 * to a dedicated utility class. At this time all planned utility classes will
 * be internal and non-accessible.
 *
 */
@ForRemoval(deadline = "4.1.0")
public class GCCoreUtil
{

    private static String lastLang = "";
    public static boolean langDisable;
    private static MinecraftServer serverCached;

    public static boolean isDeobfuscated()
    {
        return !FMLEnvironment.isProduction();
    }

    public static void openBuggyInv(ServerPlayer player, Container buggyInv, int type)
    {
        if (buggyInv instanceof EntityBuggy buggy)
        {
            GCMachineMenus.openBuggy(player, buggy, type);
        }
    }

    public static void openParachestInv(ServerPlayer player, EntityLanderBase landerInv)
    {
        GCMachineMenus.openParaChest(player, landerInv, Component.translatable("container.parachest.name"));
    }

    private static final Map<Identifier, Item> ITEMS_TO_REGISTER = new LinkedHashMap<>();
    private static final Map<Identifier, Block> BLOCKS_TO_REGISTER = new LinkedHashMap<>();

    private static final List<Supplier<ItemStack>> ITEM_STACKS_TO_CREATE = new ArrayList<>();

    public static void registerGalacticraftItem(String key, Item item)
    {
        registerGalacticraftItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, key), item);
    }

    public static void registerGalacticraftItem(String key, Item item, int metadata)
    {
        queueItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, key), item,
            () -> GCItemData.fromLegacyMetadata(item, 1, metadata));
    }

    public static void registerGalacticraftItem(String key, ItemStack stack)
    {
        queueItem(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, key), stack.getItem(), () -> stack);
    }

    public static void registerGalacticraftItem(Identifier id, Item item)
    {
        queueItem(id, item, () -> new ItemStack(item));
    }

    private static void queueItem(Identifier id, Item item, Supplier<ItemStack> stack)
    {
        Item existing = ITEMS_TO_REGISTER.putIfAbsent(id, item);
        if (existing != null && existing != item)
        {
            throw new IllegalStateException("Duplicate Galacticraft item ID " + id);
        }
        ITEM_STACKS_TO_CREATE.add(stack);
    }

    public static void createQueuedItemStacks()
    {
        ITEM_STACKS_TO_CREATE.forEach(stack -> GalacticraftCore.itemList.add(stack.get()));
        ITEM_STACKS_TO_CREATE.clear();
    }

    public static void registerGalacticraftBlock(String key, Block block)
    {
        registerGalacticraftBlock(Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, key), block);
    }

    public static void registerGalacticraftBlock(Identifier id, Block block)
    {
        Block existing = BLOCKS_TO_REGISTER.putIfAbsent(id, block);
        if (existing != null && existing != block)
        {
            throw new IllegalStateException("Duplicate Galacticraft block ID " + id);
        }
        if (existing == null)
        {
            GalacticraftCore.blocksList.add(block);
        }
    }

    public static void registerQueuedItems(RegisterHelper<Item> registry)
    {
        ITEMS_TO_REGISTER.forEach(registry::register);
    }

    public static void registerQueuedBlocks(RegisterHelper<Block> registry)
    {
        BLOCKS_TO_REGISTER.forEach(registry::register);
    }

    public static String translate(String key)
    {
        String result = Language.getInstance().getOrDefault(key);
        int comment = result.indexOf('#');
        String ret = (comment > 0) ? result.substring(0, comment).trim() : result;
        for (int i = 0; i < key.length(); ++i)
        {
            Character c = key.charAt(i);
            if (Character.isUpperCase(c))
            {
                System.err.println(ret);
            }
        }
        return ret;
    }

    public static List<String> translateWithSplit(String key)
    {
        String translated = translate(key);
        int comment = translated.indexOf('#');
        translated = (comment > 0) ? translated.substring(0, comment).trim() : translated;
        return Arrays.asList(translated.split("\\$"));
    }

    public static String translateWithFormat(String key, Object... values)
    {
        String result = Component.translatable(key, values).getString();
        int comment = result.indexOf('#');
        String ret = (comment > 0) ? result.substring(0, comment).trim() : result;
        for (int i = 0; i < key.length(); ++i)
        {
            Character c = key.charAt(i);
            if (Character.isUpperCase(c))
            {
                System.err.println(ret);
            }
        }
        return ret;
    }

    public static void drawStringCentered(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color)
    {
        graphics.text(font, text, x - font.width(text) / 2, y, color, false);
    }

    public static String lowerCaseNoun(String string)
    {
        if ("de_de".equalsIgnoreCase(Minecraft.getInstance().getLanguageManager().getSelected()))
        {
            return string;
        }
        return GCCoreUtil.translate(string).toLowerCase();
    }

    public static int getDimensionID(Level world)
    {
        return getLegacyDimensionId(world.dimension());
    }

    private static int getLegacyDimensionId(ResourceKey<Level> key)
    {
        if (key.equals(Level.OVERWORLD))
        {
            return ConfigManagerCore.idDimensionOverworld;
        }
        if (key.equals(Level.NETHER))
        {
            return -1;
        }
        if (key.equals(Level.END))
        {
            return 1;
        }

        if (key.equals(GCDimensions.MOON))
        {
            return ConfigManagerCore.idDimensionMoon;
        }
        if (key.equals(GCPlanetDimensions.MARS))
        {
            return ConfigManagerMars.dimensionIDMars;
        }
        if (key.equals(GCPlanetDimensions.ASTEROIDS))
        {
            return ConfigManagerAsteroids.dimensionIDAsteroids;
        }
        if (key.equals(GCPlanetDimensions.VENUS))
        {
            return ConfigManagerVenus.dimensionIDVenus;
        }

        Identifier name = key.identifier();
        var station = GCOrbit.stationId(name);
        if (station.isPresent())
        {
            return station.getAsInt();
        }

        var celestialBody = GalaxyRegistry.getCelestialBodyForDimension(key);
        if (celestialBody != null)
        {
            return celestialBody.getDimensionID();
        }

        // Keep namespaced dimensions outside the small IDs used by legacy saves and packets.
        return 0x40000000 | (name.toString().hashCode() & 0x3fffffff);
    }

    public static int getDimensionID(BlockEntity tileEntity)
    {
        return getDimensionID(tileEntity.getLevel());
    }

    public static ServerLevel[] getWorldServerList()
    {
        return getWorldServerList(null);
    }

    public static ServerLevel[] getWorldServerList(Level world)
    {
        MinecraftServer server = world instanceof ServerLevel serverLevel ? serverLevel.getServer() : getServer();
        if (server == null)
        {
            return new ServerLevel[0];
        }

        List<ServerLevel> levels = new ArrayList<>();
        server.getAllLevels().forEach(levels::add);
        return levels.toArray(ServerLevel[]::new);
    }

    public static void sendToAllDimensions(EnumSimplePacket packetType, Object[] data)
    {
        for (ServerLevel world : GCCoreUtil.getWorldServerList())
        {
            int id = getDimensionID(world);
            GalacticraftCore.packetPipeline.sendToDimension(new PacketSimple(packetType, id, data), id);
        }
    }

    public static void sendToAllAround(PacketSimple packet, Level world, int dimID, BlockPos pos, double radius)
    {
        if (!(world instanceof ServerLevel serverLevel) || getDimensionID(world) != dimID)
        {
            return;
        }

        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.5D;
        double z = pos.getZ() + 0.5D;
        double radiusSquared = radius * radius;
        for (ServerPlayer player : serverLevel.players())
        {
            if (player.distanceToSqr(x, y, z) < radiusSquared)
            {
                GalacticraftCore.packetPipeline.sendTo(packet, player);
            }
        }
    }

    /**
     * Call this to obtain a seeded random which will be the SAME on client and
     * server. This means EntityItems won't jump position, for example.
     */
    public static Random getRandom(BlockPos pos)
    {
        long blockSeed = ((pos.getY() << 28) + pos.getX() + 30000000 << 28) + pos.getZ() + 30000000;
        return new Random(blockSeed);
    }

    /**
     * Returns the angle of the compass (0 - 360 degrees) needed to reach the
     * given position offset
     */
    public static float getAngleForRelativePosition(double nearestX, double nearestZ)
    {
        return ((float) Mth.atan2(nearestX, -nearestZ) * Constants.RADIANS_TO_DEGREES + 360F) % 360F;
    }

    /**
     * Resolves the logical side, including server network threads.
     */
    public static LogicalSide getEffectiveSide()
    {
        if (EffectiveSide.get().isServer() || Thread.currentThread().getName().startsWith("Netty Epoll Server IO"))
        {
            return LogicalSide.SERVER;
        }

        return LogicalSide.CLIENT;
    }

    public static MinecraftServer getServer()
    {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null)
        {
            return serverCached;
        }
        return server;
    }

    public static ItemStack getMatchingItemEitherHand(Player player, Item item)
    {
        ItemStack stack = player.getInventory().getItem(player.getInventory().getSelectedSlot());
        if (stack != null && stack.getItem() == item)
        {
            return stack;
        }
        stack = player.getInventory().getItem(net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND);
        if (stack != null && stack.getItem() == item)
        {
            return stack;
        }
        return null;
    }

    // For performance
    public static List<BlockPos> getPositionsAdjoining(BlockPos pos)
    {
        LinkedList<BlockPos> result = new LinkedList<>();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (y > 0)
            result.add(new BlockPos(x, y - 1, z));
        if (y < 255)
            result.add(new BlockPos(x, y + 1, z));
        result.add(new BlockPos(x, y, z - 1));
        result.add(new BlockPos(x, y, z + 1));
        result.add(new BlockPos(x - 1, y, z));
        result.add(new BlockPos(x + 1, y, z));
        return result;
    }

    // For performance
    public static void getPositionsAdjoining(int x, int y, int z, List<BlockPos> result)
    {
        result.clear();
        if (y > 0)
            result.add(new BlockPos(x, y - 1, z));
        if (y < 255)
            result.add(new BlockPos(x, y + 1, z));
        result.add(new BlockPos(x, y, z - 1));
        result.add(new BlockPos(x, y, z + 1));
        result.add(new BlockPos(x - 1, y, z));
        result.add(new BlockPos(x + 1, y, z));
    }

    public static void getPositionsAdjoiningLoaded(int x, int y, int z, List<BlockPos> result, Level world)
    {
        result.clear();
        if (y > 0)
            result.add(new BlockPos(x, y - 1, z));
        if (y < 255)
            result.add(new BlockPos(x, y + 1, z));
        BlockPos pos = new BlockPos(x, y, z - 1);
        if ((z & 15) > 0 || world.hasChunkAt(pos))
            result.add(pos);
        pos = new BlockPos(x, y, z + 1);
        if ((z & 15) < 15 || world.hasChunkAt(pos))
            result.add(pos);
        pos = new BlockPos(x - 1, y, z);
        if ((x & 15) > 0 || world.hasChunkAt(pos))
            result.add(pos);
        pos = new BlockPos(x + 1, y, z);
        if ((x & 15) < 15 || world.hasChunkAt(pos))
            result.add(pos);
    }

    // For performance
    public static void getPositionsAdjoining(BlockPos pos, List<BlockPos> result)
    {
        result.clear();
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (y > 0)
            result.add(new BlockPos(x, y - 1, z));
        if (y < 255)
            result.add(new BlockPos(x, y + 1, z));
        result.add(new BlockPos(x, y, z - 1));
        result.add(new BlockPos(x, y, z + 1));
        result.add(new BlockPos(x - 1, y, z));
        result.add(new BlockPos(x + 1, y, z));
    }

    public static void spawnItem(Level world, BlockPos pos, ItemStack stack)
    {
        float var = 0.7F;
        while (!stack.isEmpty())
        {
            double dx = world.getRandom().nextFloat() * var + (1.0F - var) * 0.5D;
            double dy = world.getRandom().nextFloat() * var + (1.0F - var) * 0.5D;
            double dz = world.getRandom().nextFloat() * var + (1.0F - var) * 0.5D;
            ItemEntity entityitem = new ItemEntity(world, pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz, stack.split(world.getRandom().nextInt(21) + 10));

            entityitem.setPickUpDelay(10);

            world.addFreshEntity(entityitem);
        }
    }

    public static void notifyStarted(MinecraftServer server)
    {
        serverCached = server;
    }
}
