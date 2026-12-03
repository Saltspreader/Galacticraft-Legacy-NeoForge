/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tick;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.client.event.RenderFrameEvent;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import micdoodle8.mods.galacticraft.planets.asteroids.entities.EntityAstroMiner;
import micdoodle8.mods.galacticraft.planets.asteroids.client.sounds.SoundUpdaterMiner;
import micdoodle8.mods.galacticraft.core.client.sounds.SoundUpdaterRocket;
import net.minecraft.world.entity.EquipmentSlot;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.neoforged.api.distmarker.Dist;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

import net.neoforged.api.distmarker.OnlyIn;

import micdoodle8.mods.galacticraft.api.block.IDetectableResource;
import micdoodle8.mods.galacticraft.api.item.ISensorGlassesArmor;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.api.recipe.CompressorRecipes;
import micdoodle8.mods.galacticraft.api.vector.BlockTuple;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.FootprintRenderer;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiCelestialSelection;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiNewSpaceRace;
import micdoodle8.mods.galacticraft.core.client.gui.screen.GuiTeleporting;
import java.util.function.BiConsumer;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.fluid.FluidNetwork;
import micdoodle8.mods.galacticraft.core.network.PacketRotateRocket;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;
import micdoodle8.mods.galacticraft.core.tile.TileEntityScreen;
import micdoodle8.mods.galacticraft.core.util.BlockUtil;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.MapUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.BlockMetaList;
import micdoodle8.mods.galacticraft.core.wrappers.Footprint;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;


public class TickHandlerClient
{

    public static int airRemaining;
    public static int airRemaining2;
    private static boolean lastInvKeyPressed;
    private static long tickCount;
    public static boolean spaceRaceGuiScheduled = false;
    private static Set<FluidNetwork> fluidNetworks = Sets.newHashSet();
    public static GuiTeleporting teleportingGui;
    public static volatile boolean menuReset = true;
    public static volatile boolean updateJEIhiding = false;
    private static BiConsumer<Boolean, Boolean> recipeVisibility;

    public static void registerRecipeVisibility(BiConsumer<Boolean, Boolean> visibility)
    {
        recipeVisibility = visibility;
    }

    public static void resetClient()
    {
        ClientProxyCore.playerItemData.clear();
        ClientProxyCore.overworldTextureRequestSent = false;
        ClientProxyCore.flagRequestsSent.clear();
        TickHandlerClient.clearLiquidNetworks();
        ClientProxyCore.clientSpaceStationID.clear();
        ConfigManagerCore.challengeModeUpdate();

        MapUtil.resetClient();
        GCBlocks.spaceGlassVanilla.resetColor();
        GCBlocks.spaceGlassClear.resetColor();
        GCBlocks.spaceGlassStrong.resetColor();
        GCBlocks.spaceGlassTinVanilla.resetColor();
        GCBlocks.spaceGlassTinClear.resetColor();
        GCBlocks.spaceGlassTinStrong.resetColor();
    }

    public static void addFluidNetwork(FluidNetwork network)
    {
        fluidNetworks.add(network);
    }

    public static void removeFluidNetwork(FluidNetwork network)
    {
        fluidNetworks.remove(network);
    }

    public static void tickFluidNetworks()
    {
        if (Minecraft.getInstance().level != null && !Minecraft.getInstance().isPaused())
        {
            Iterator<FluidNetwork> it = TickHandlerClient.fluidNetworks.iterator();
            while (it.hasNext())
            {
                FluidNetwork network = it.next();

                if (network.getTransmitters().size() == 0)
                {
                    it.remove();
                } else
                {
                    network.clientTick();
                }
            }
        }
    }

    public static void clearLiquidNetworks()
    {
        fluidNetworks.clear();
    }

    public static HashSet<TileEntityScreen> screenConnectionsUpdateList = new HashSet<>();

    static
    {
        registerDetectableBlocks(true);
    }

    public static void registerDetectableBlocks(boolean logging)
    {
        ClientProxyCore.detectableBlocks.clear();

        for (final String s : ConfigManagerCore.detectableIDs)
        {
            //BlockTuple bt = ConfigManagerCore.stringToBlock(s, "External Detectable IDs", logging);
            BlockTuple bt = BlockUtil.getBlockTupleFromString(s);
            if (bt == null)
            {
                continue;
            }

            int meta = bt.meta;
            if (meta == -1)
            {
                meta = 0;
            }

            boolean flag = false;
            for (BlockMetaList blockMetaList : ClientProxyCore.detectableBlocks)
            {
                if (blockMetaList.getBlock() == bt.block)
                {
                    if (!blockMetaList.getMetaList().contains(meta))
                    {
                        blockMetaList.getMetaList().add(meta);
                    }
                    flag = true;
                    break;
                }
            }

            if (!flag)
            {
                List<Integer> metaList = Lists.newArrayList();
                metaList.add(meta);
                ClientProxyCore.detectableBlocks.add(new BlockMetaList(bt.block, metaList));
            }
        }
    }

    public static void register()
    {
        TickHandlerClient handler = new TickHandlerClient();
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Pre.class, event -> {
            tickFluidNetworks();
            handler.onClientTick();
        });
        NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Pre.class, handler::onRenderTick);
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post.class, handler::onScreenInitialized);
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> {
            if (event.getLevel() instanceof ClientLevel)
            {
                clearLiquidNetworks();
            }
        });
    }

    private void onScreenInitialized(ScreenEvent.Init.Post event)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getScreen() instanceof PauseScreen screen && minecraft.player != null)
        {
            Component label = Component.translatable("gui.space_race.create.title.name.0").append(" ")
                    .append(Component.translatable("gui.space_race.create.title.name.1"));
            event.addListener(Button.builder(label, button -> minecraft.gui.setScreen(new GuiNewSpaceRace(minecraft.player)))
                    .bounds(Math.max(0, screen.width - 135), Math.max(0, screen.height - 25), 130, 20).build());
        }
    }

    private void onRenderTick(RenderFrameEvent.Pre event)
    {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null)
        {
            return;
        }

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        ClientProxyCore.playerPosX = player.xo + (player.getX() - player.xo) * partialTick;
        ClientProxyCore.playerPosY = player.yo + (player.getY() - player.yo) * partialTick;
        ClientProxyCore.playerPosZ = player.zo + (player.getZ() - player.zo) * partialTick;
        ClientProxyCore.playerRotationYaw = player.yRotO + (player.getYRot() - player.yRotO) * partialTick;
        ClientProxyCore.playerRotationPitch = player.xRotO + (player.getXRot() - player.xRotO) * partialTick;

    }

    private void onClientTick()
    {
        final Minecraft minecraft = Minecraft.getInstance();
        final ClientLevel world = minecraft.level;
        final LocalPlayer player = minecraft.player;

        if (teleportingGui != null)
        {
            if (minecraft.gui.screen() != teleportingGui)
            {
                minecraft.gui.setScreen(teleportingGui);
            }
        }

        if (menuReset)
        {
            TickHandlerClient.resetClient();
            menuReset = false;
        }

        if (player != null && world != null)
        {
            TickHandlerClient.tickCount++;

            if (TickHandlerClient.tickCount % 20 == 0)
            {

                if (updateJEIhiding && recipeVisibility != null)
                {
                    updateJEIhiding = false;
                    // Update JEI to hide the ingot compressor recipe for GC
                    // steel in hard mode
                    // Update JEI to hide adventure mode recipes when not in
                    // adventure mode
                    recipeVisibility.accept(CompressorRecipes.steelIngotsPresent && ConfigManagerCore.hardMode && !ConfigManagerCore.challengeRecipes, !ConfigManagerCore.challengeRecipes);
                }

                FootprintRenderer.age(player.level());

                if (!player.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof ISensorGlassesArmor)
                {
                    ClientProxyCore.valueableBlocks.clear();

                    for (int i = -4; i < 5; i++)
                    {
                        int x = Mth.floor(player.getX() + i);
                        for (int j = -4; j < 5; j++)
                        {
                            int y = Mth.floor(player.getY() + j);
                            for (int k = -4; k < 5; k++)
                            {
                                int z = Mth.floor(player.getZ() + k);
                                BlockPos pos = new BlockPos(x, y, z);

                                BlockState state = player.level().getBlockState(pos);
                                final Block block = state.getBlock();

                                if (!state.isAir())
                                {
                                    int metadata = LegacyBlockMetadata.metadata(block, state);
                                    boolean isDetectable = false;

                                    for (BlockMetaList blockMetaList : ClientProxyCore.detectableBlocks)
                                    {
                                        if (blockMetaList.getBlock() == block && blockMetaList.getMetaList().contains(metadata))
                                        {
                                            isDetectable = true;
                                            break;
                                        }
                                    }

                                    if (isDetectable || (block instanceof IDetectableResource && ((IDetectableResource) block).isValueable(state)))
                                    {
                                        ClientProxyCore.valueableBlocks.add(new BlockVec3(x, y, z));
                                    }
                                }
                            }
                        }
                    }

                    TileEntityOxygenSealer nearestSealer = TileEntityOxygenSealer.getNearestSealer(world, Mth.floor(player.getX()), Mth.floor(player.getY()), Mth.floor(player.getZ()));
                    if (nearestSealer != null && !nearestSealer.sealed)
                    {
                        ClientProxyCore.leakTrace = nearestSealer.getLeakTraceClient();
                    } else
                    {
                        ClientProxyCore.leakTrace = null;
                    }
                } else
                {
                    ClientProxyCore.leakTrace = null;
                }

                if (world != null)
                {
                    if (MapUtil.resetClientFlag.getAndSet(false))
                    {
                        MapUtil.resetClientBody();
                    }
                }
            }

            if (ClientProxyCore.leakTrace != null)
                this.spawnLeakParticles();

            if (world != null && TickHandlerClient.spaceRaceGuiScheduled && minecraft.gui.screen() == null && ConfigManagerCore.enableSpaceRaceManagerPopup)
            {
                minecraft.gui.setScreen(new GuiNewSpaceRace(player));
                TickHandlerClient.spaceRaceGuiScheduled = false;
            }

            boolean flightControlsActive = minecraft.gui.screen() == null && !minecraft.isPaused();
            if (flightControlsActive && player.getVehicle() instanceof EntitySpaceshipBase ship)
            {
                float yawDelta = (minecraft.options.keyRight.isDown() ? 1.0F : 0F) - (minecraft.options.keyLeft.isDown() ? 1.0F : 0F);
                float pitchDelta = 0F;
                if (ship.getLaunched())
                {
                    pitchDelta = (minecraft.options.keyDown.isDown() ? 0.7F : 0F) - (minecraft.options.keyUp.isDown() ? 0.7F : 0F);
                }
                if (yawDelta != 0F || pitchDelta != 0F)
                {
                    GalacticraftCore.packetPipeline.sendToServer(new PacketRotateRocket(ship, pitchDelta, yawDelta));
                }
            }

            if (world != null)
            {
                for (Entity e : world.entitiesForRendering())
                {
                    if (e instanceof EntityAutoRocket rocket && !rocket.hasSoundUpdater())
                    {
                        var noise = new SoundUpdaterRocket(Minecraft.getInstance().player, rocket);
                        rocket.setSoundUpdater(noise::stopRocketSound);
                        Minecraft.getInstance().getSoundManager().play(noise);
                    }
                    else if (e instanceof EntityAstroMiner miner && !miner.hasSoundUpdater())
                    {
                        var noise = new SoundUpdaterMiner(Minecraft.getInstance().player, miner);
                        miner.setSoundUpdater(noise::stopRocketSound);
                        Minecraft.getInstance().getSoundManager().play(noise);
                    }
                }
            }

            if (Minecraft.getInstance().gui.screen() instanceof GuiCelestialSelection)
            {
                player.setDeltaMovement(player.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0));
            }

            var body = WorldUtil.getReachableCelestialBodiesForDimensionID(GCCoreUtil.getDimensionID(world));
            if (!world.dimension().equals(Level.OVERWORLD) && body != null
                && OxygenUtil.noAtmosphericCombustion(world) && !body.atmosphere.hasPrecipitation())
            {
                world.setRainLevel(0.0F);
                world.setThunderLevel(0.0F);
            }

            boolean isPressed = flightControlsActive && minecraft.options.keyJump.isDown();

            if (!isPressed)
            {
                ClientProxyCore.lastSpacebarDown = false;
            }

            if (player.getVehicle() != null && isPressed && !ClientProxyCore.lastSpacebarDown)
            {
                GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_IGNITE_ROCKET, GCCoreUtil.getDimensionID(player.level()), new Object[]
                {}));
                ClientProxyCore.lastSpacebarDown = true;
            }

            if (!(TickHandlerClient.screenConnectionsUpdateList.isEmpty()))
            {
                HashSet<TileEntityScreen> updateListCopy = (HashSet<TileEntityScreen>) screenConnectionsUpdateList.clone();
                screenConnectionsUpdateList.clear();
                for (TileEntityScreen te : updateListCopy)
                {
                    if (te.getLevel().getBlockState(te.getBlockPos()).getBlock() == GCBlocks.screen)
                    {
                        if (te.refreshOnUpdate)
                        {
                            te.refreshConnections(true);
                        }
                        BlockUtil.refreshBlockRender(te.getLevel(), te.getBlockPos());
                    }
                }
            }
        }
    }

    private void spawnLeakParticles()
    {
        Random rand = new Random();
        for (int i = ClientProxyCore.leakTrace.size() - 1; i >= 0; i--)
        {
            if (i == 1)
                continue;
            BlockVec3 curr = ClientProxyCore.leakTrace.get(i);
            int nx = i - 2;
            if (i > 2 && rand.nextInt(3) == 0)
                nx--;
            BlockVec3 vec;
            if (i > 1)
                vec = ClientProxyCore.leakTrace.get(nx).clone();
            else
            {
                vec = curr.clone().translate(0, -2, 0);
            }
            Vector3 mot = new Vector3(vec.subtract(curr));
            Vector3 rnd = new Vector3(rand.nextDouble() / 2 - 0.25, rand.nextDouble() / 2 - 0.25, rand.nextDouble() / 2 - 0.25);
            GalacticraftCore.proxy.spawnParticle("oxygen", curr.midPoint().add(rnd), mot, new Object[]
            {new Vector3(0.7D, 0.7D, 1.0D)});
        }
    }

    private boolean alreadyContainsBlock(int x1, int y1, int z1)
    {
        return ClientProxyCore.valueableBlocks.contains(new BlockVec3(x1, y1, z1));
    }

    public static void zoom(float value)
    {
//        Minecraft.getInstance().gameRenderer.thirdPersonDistance = value;
//        Minecraft.getInstance().gameRenderer.thirdPersonDistancePrev = value;
    }
}
