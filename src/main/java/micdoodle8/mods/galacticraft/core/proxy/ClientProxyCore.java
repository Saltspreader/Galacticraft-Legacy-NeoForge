/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.proxy;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.api.event.client.CelestialBodyRenderEvent;
import micdoodle8.mods.galacticraft.core.event.EventHandlerGC;
import net.neoforged.fml.LogicalSide;
import net.neoforged.api.distmarker.Dist;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;


import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import net.neoforged.neoforge.event.level.LevelEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.Event;
import net.neoforged.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GCItems;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.blocks.BlockConcealedRepeater;
import micdoodle8.mods.galacticraft.core.blocks.BlockEnclosed;
import micdoodle8.mods.galacticraft.core.blocks.BlockPanelLighting;
import micdoodle8.mods.galacticraft.core.blocks.BlockSpaceGlass;
import micdoodle8.mods.galacticraft.core.client.DynamicTextureProper;
import micdoodle8.mods.galacticraft.core.client.EventHandlerClient;
import micdoodle8.mods.galacticraft.core.client.fx.EffectHandler;
import micdoodle8.mods.galacticraft.core.entities.EntityCelestialFake;
import micdoodle8.mods.galacticraft.core.entities.EntityLander;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;
import micdoodle8.mods.galacticraft.core.entities.EntityTier1Rocket;
import micdoodle8.mods.galacticraft.core.entities.player.PlayerClient;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.items.ItemFood;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerClient;
import micdoodle8.mods.galacticraft.core.tile.TileEntityArclamp;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDish;
import micdoodle8.mods.galacticraft.core.tile.TileEntityEmergencyBox;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidPipe;
import micdoodle8.mods.galacticraft.core.tile.TileEntityFluidTank;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPanelLight;
import micdoodle8.mods.galacticraft.core.tile.TileEntityPlatform;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import micdoodle8.mods.galacticraft.core.tile.TileEntitySolar;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.core.util.ClientUtil;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.wrappers.BlockMetaList;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import micdoodle8.mods.galacticraft.planets.GalacticraftPlanets;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;


public class ClientProxyCore extends CommonProxyCore
{

    public static List<String>                  flagRequestsSent     = new ArrayList<>();
    public static Set<BlockVec3>                valueableBlocks      = Sets.newHashSet();
    public static HashSet<BlockMetaList>        detectableBlocks     = Sets.newHashSet();
    public static List<BlockVec3>               leakTrace            = null;
    public static Map<String, PlayerGearData>   playerItemData       = Maps.newHashMap();
    public static double                        playerPosX;
    public static double                        playerPosY;
    public static double                        playerPosZ;
    public static float                         playerRotationYaw;
    public static float                         playerRotationPitch;
    public static boolean                       lastSpacebarDown;

    public static HashMap<Integer, Integer>     clientSpaceStationID = Maps.newHashMap();
    public static Map<Fluid, Identifier>  submergedTextures    = Maps.newHashMap();
    public static PlayerClient                  playerClientHandler  = new PlayerClient();
    public static List<UUID>                    gearDataRequests     = Lists.newArrayList();
    public static final Identifier OVERWORLD_MAP = Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "dynamic/overworld_map");
    public static DynamicTextureProper          overworldTextureClient;
    public static DynamicTextureProper          overworldTextureWide;
    public static DynamicTextureProper          overworldTextureLarge;
    public static boolean                       overworldTextureRequestSent;
    public static boolean                       overworldTexturesValid;
    public static float                         PLAYER_Y_OFFSET      = 1.6200000047683716F;
    public static final Identifier        saturnRingTexture    = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/saturn_rings.png");
    public static final Identifier        uranusRingTexture    = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialbodies/uranus_rings.png");
    public static Map<String, Identifier> capeMap              = new HashMap<>();

    @Override
    public void preInit()
    {
        playerClientHandler.register();
        ClientProxyCore.registerHandlers();
    }

    @Override
    public void init()
    {
        ClientProxyCore.updateCapeList();
    }

    public static void registerBlockColors()
    {
        GalacticraftCore.modEventBus().addListener(RegisterColorHandlersEvent.BlockTintSources.class, event ->
        {
            BlockTintSource glassTint = state -> 0xFF000000 | ((BlockSpaceGlass) state.getBlock()).color;
            event.register(List.of(glassTint), GCBlocks.spaceGlassVanilla, GCBlocks.spaceGlassClear, GCBlocks.spaceGlassStrong,
                GCBlocks.spaceGlassTinVanilla, GCBlocks.spaceGlassTinClear, GCBlocks.spaceGlassTinStrong);
            event.register(List.of(new BlockTintSource()
            {
                @Override
                public int color(BlockState state)
                {
                    return 0xFFFFFFFF;
                }

                @Override
                public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos)
                {
                    if (level.getBlockEntity(pos) instanceof TileEntityPanelLight panel)
                    {
                        BlockState baseState = panel.getBaseBlock();
                        BlockTintSource tint = baseState == null || baseState.is(GCBlocks.panelLighting) ? null
                            : Minecraft.getInstance().getBlockColors().getTintSource(baseState, 0);
                        if (tint != null)
                        {
                            return tint.colorInWorld(baseState, level, pos);
                        }
                    }
                    return color(state);
                }
            }), GCBlocks.panelLighting);
        });
    }

    @Override
    public Level getClientWorld()
    {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null ? null : minecraft.level;
    }

    @Override
    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object[] otherInfo)
    {
        EffectHandler.spawnParticle(particleID, position, motion, otherInfo);
    }

    @Override
    public Level getWorldForID(int dimensionID)
    {
        if (GCCoreUtil.getEffectiveSide() == LogicalSide.SERVER)
        {
            return WorldUtil.getWorldForDimensionServer(dimensionID);
        }

        Level world = this.getClientWorld();

        if (world != null && GCCoreUtil.getDimensionID(world) == dimensionID)
        {
            return world;
        }

        return null;
    }

    @Override
    public void onConfigurableRecipesUpdated()
    {
        if (GCCoreUtil.getEffectiveSide() == LogicalSide.CLIENT && CompatibilityManager.modJEILoaded)
        {
            TickHandlerClient.updateJEIhiding = true;
        }
    }

    @Override
    public void unregisterNetwork(FluidNetwork fluidNetwork)
    {
        super.unregisterNetwork(fluidNetwork);

        if (!GCCoreUtil.getEffectiveSide().isServer())
        {
            TickHandlerClient.removeFluidNetwork(fluidNetwork);
        }
    }

    @Override
    public void registerNetwork(FluidNetwork fluidNetwork)
    {
        super.registerNetwork(fluidNetwork);

        if (!GCCoreUtil.getEffectiveSide().isServer())
        {
            TickHandlerClient.addFluidNetwork(fluidNetwork);
        }
    }

    @Override
    public boolean isPaused()
    {
        if (Minecraft.getInstance().hasSingleplayerServer() && !Minecraft.getInstance().getSingleplayerServer().isPublished())
        {
            Screen screen = Minecraft.getInstance().gui.screen();

            if (screen != null)
            {
                return screen.isPauseScreen();
            }
        }

        return false;
    }

    private static void registerHandlers()
    {
        EventHandlerClient eventHandler = new EventHandlerClient();
        NeoForge.EVENT_BUS.addListener(CelestialBodyRenderEvent.Pre.class, eventHandler::onRenderPlanetPre);
    }

    @Override
    public void registerFluidTexture(Fluid fluid, Identifier submergedTexture)
    {
        ClientProxyCore.submergedTextures.put(fluid, submergedTexture);
    }

    private static void updateCapeList()
    {
        int timeout = 10000;
        URL capeListUrl;

        try
        {
            capeListUrl = new URL("https://raw.github.com/micdoodle8/Galacticraft/master/capes-uuid.txt");
        } catch (IOException e)
        {
            if (ConfigManagerCore.enableDebug)
            {
                GalacticraftCore.logger.noticableWarning(e, "Error getting capes list URL");
            }
            else
            {
                GalacticraftCore.logger.warn("Error getting capes list URL");
            }
            return;
        }

        URLConnection connection;

        try
        {
            connection = capeListUrl.openConnection();
        } catch (IOException e)
        {
            if (ConfigManagerCore.enableDebug)
                e.printStackTrace();
            return;
        }

        connection.setConnectTimeout(timeout);
        connection.setReadTimeout(timeout);
        InputStream stream;

        try
        {
            stream = connection.getInputStream();
        } catch (IOException e)
        {
            if (ConfigManagerCore.enableDebug)
                e.printStackTrace();
            return;
        }

        InputStreamReader streamReader = new InputStreamReader(stream);
        BufferedReader reader = new BufferedReader(streamReader);

        String line;
        try
        {
            while ((line = reader.readLine()) != null)
            {
                if (line.contains(":"))
                {
                    capeMap.put(line.split(":")[0], Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "textures/misc/capes/cape_" + line.split(":")[1].split(" ")[0].substring(4).toLowerCase() + ".png"));
                }
            }
        } catch (IOException e)
        {
            if (ConfigManagerCore.enableDebug)
                e.printStackTrace();
        } finally
        {
            try
            {
                reader.close();
            } catch (IOException e)
            {
                if (ConfigManagerCore.enableDebug)
                    e.printStackTrace();
            }
        }
    }

    public static class EventSpecialRender extends Event
    {

        public final float partialTicks;

        public EventSpecialRender(float partialTicks)
        {
            this.partialTicks = partialTicks;
        }
    }

    @Override
    public Player getLocalPlayer()
    {
        return Minecraft.getInstance().player;
    }

    @Override
    public PlayerGearData getGearData(Player player)
    {
        return getClientGearData(player);
    }

    public static PlayerGearData getClientGearData(Player player)
    {
        PlayerGearData gearData = ClientProxyCore.playerItemData.get(PlayerUtil.getName(player));

        if (gearData == null)
        {
            UUID id = player.getUUID();

            if (!ClientProxyCore.gearDataRequests.contains(id))
            {
                GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_GEAR_DATA2, GCCoreUtil.getDimensionID(player.level()), new Object[] {id}));
                ClientProxyCore.gearDataRequests.add(id);
            }
        }

        return gearData;
    }
}
