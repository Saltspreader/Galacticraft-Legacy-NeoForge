/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.event;

import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import net.neoforged.neoforge.common.NeoForge;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import micdoodle8.mods.galacticraft.core.dimension.GCOrbit;
import micdoodle8.mods.galacticraft.core.dimension.GCWorldProperties;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.bus.api.Event;
import micdoodle8.mods.galacticraft.core.GCFluids;
import net.minecraft.world.damagesource.DamageTypes;
import micdoodle8.mods.galacticraft.api.prefab.core.LegacyBlockMetadata;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import micdoodle8.mods.galacticraft.api.entity.IEntityBreathable;
import micdoodle8.mods.galacticraft.api.event.oxygen.GCCoreOxygenSuffocationEvent;
import micdoodle8.mods.galacticraft.api.item.IKeyItem;
import micdoodle8.mods.galacticraft.api.item.IKeyable;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityAutoRocket;
import micdoodle8.mods.galacticraft.api.recipe.ISchematicPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicEvent.FlipPage;
import micdoodle8.mods.galacticraft.api.recipe.SchematicEvent.Unlock;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCBlocks;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.gui.container.GuiPositionedContainer;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.tick.TickHandlerServer;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.DamageSourceGC;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.OxygenUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.world.ChunkLoadingCallback;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;

public class EventHandlerGC
{

    public static boolean          bedActivated;

    public void onWorldSave(LevelEvent.Save event)
    {
        if (event.getLevel() instanceof ServerLevel level)
        {
            ChunkLoadingCallback.save(level);
        }
    }

    public void onWorldLoad(LevelEvent.Load event)
    {
        if (event.getLevel() instanceof ServerLevel level)
        {
            ChunkLoadingCallback.load(level);
        }
    }

    public void register()
    {
        NeoForge.EVENT_BUS.addListener(LevelEvent.Load.class, this::onWorldLoad);
        NeoForge.EVENT_BUS.addListener(LevelEvent.Save.class, this::onWorldSave);
        NeoForge.EVENT_BUS.addListener(LivingIncomingDamageEvent.class, this::onEntityDamaged);
        NeoForge.EVENT_BUS.addListener(LivingDropsEvent.class, this::onPlayerDeath);
        NeoForge.EVENT_BUS.addListener(BlockEvent.PortalSpawnEvent.class, event -> event.setCanceled(this.onPortalSpawn(event)));
        NeoForge.EVENT_BUS.addListener(LivingFallEvent.class, event -> event.setCanceled(this.onEntityFall(event)));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.BreakSpeed.class, this::blockBreakSpeed);
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.LeftClickBlock.class, event -> event.setCanceled(this.onPlayerLeftClickedBlock(event)));
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, event -> event.setCanceled(this.onPlayerRightClickedBlock(event)));
        NeoForge.EVENT_BUS.addListener(EntityTickEvent.Post.class, event -> {
            if (event.getEntity() instanceof LivingEntity entity)
            {
                this.entityLivingEvent(entity);
            }
        });
    }

    private boolean onPortalSpawn(BlockEvent.PortalSpawnEvent event)
    {
        return event.getLevel() instanceof Level level && GCWorldProperties.isSpace(level);
    }

    public void onEntityDamaged(LivingIncomingDamageEvent event)
    {
        LivingEntity burning = event.getEntity();
        if (!event.getSource().is(DamageTypes.ON_FIRE) || !(burning.level() instanceof ServerLevel level)
            || !OxygenUtil.noAtmosphericCombustion(level)
            || OxygenUtil.isAABBInBreathableAirBlock(level, burning.getBoundingBox()))
        {
            return;
        }

        level.sendParticles(ParticleTypes.SMOKE, burning.getX(), burning.getY() + burning.getBbHeight(),
            burning.getZ(), 50, 0.0, 0.05, 0.0, 0.001);
        burning.extinguishFire();
    }

    private boolean onEntityFall(LivingFallEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (entity instanceof Player && (entity.getVehicle() instanceof EntityAutoRocket || entity.getVehicle() instanceof EntityLanderBase))
        {
            event.setDistance(0D);
            return true;
        }

        event.setDistance(event.getDistance() * GCWorldProperties.fallDamageModifier(entity.level()));
        return false;
    }

    private void blockBreakSpeed(PlayerEvent.BreakSpeed event)
    {
        Player player = event.getEntity();
        if (!player.onGround() && GCOrbit.isZeroGravity(player.level()) && !ConfigManagerCore.hardMode && event.getOriginalSpeed() < 5F)
        {
            event.setNewSpeed(event.getOriginalSpeed() * 5F);
        }
    }

    private boolean onPlayerLeftClickedBlock(PlayerInteractEvent.LeftClickBlock event)
    {
        return !event.getEntity().isCreative()
            && event.getLevel().getBlockEntity(event.getPos()) instanceof IKeyable lock && !lock.canBreak();
    }

    private boolean onPlayerRightClickedBlock(PlayerInteractEvent.RightClickBlock event)
    {
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BedBlock && GCWorldProperties.isSpace(level))
        {
            if (player instanceof ServerPlayer serverPlayer)
            {
                GCPlayerStats stats = GCPlayerStats.get(serverPlayer);
                if (stats != null && !stats.hasReceivedBedWarning())
                {
                    serverPlayer.sendSystemMessage(Component.translatable("gui.bed_fail.message"));
                    stats.setReceivedBedWarning(true);
                }
            }
            if (GCOrbit.isOrbit(level))
            {
                return true;
            }
        }

        ItemStack stack = event.getItemStack();
        if (level.getBlockEntity(pos) instanceof IKeyable lock
            && !(lock instanceof TileEntityTreasureChest))
        {
            if (stack.getItem() instanceof IKeyItem key)
            {
                int keyTier = key.getTier(stack);
                int required = lock.getTierOfKeyRequired();
                return keyTier == -1 || required == -1 || keyTier == required
                    ? lock.onValidKeyActivated(player, stack, event.getFace())
                    : !player.isShiftKeyDown() && lock.onActivatedWithoutKey(player, event.getFace());
            }
            return lock.onActivatedWithoutKey(player, event.getFace());
        }
        if (stack.getItem() instanceof FlintAndSteelItem || stack.getItem() instanceof FireChargeItem)
        {
            return !state.is(Blocks.TNT) && OxygenUtil.noAtmosphericCombustion(level)
                && !OxygenUtil.isAABBInBreathableAirBlock(level, new AABB(pos).expandTowards(0D, 1D, 0D));
        }
        return false;
    }

    private void entityLivingEvent(LivingEntity entity)
    {
        if (!(entity.level() instanceof ServerLevel level))
        {
            return;
        }
        if (entity instanceof ServerPlayer player)
        {
            GalacticraftCore.handler.onPlayerUpdate(player);
            return;
        }

        if (entity.tickCount % Math.max(1, ConfigManagerCore.suffocationCooldown) != 0
            || !GCWorldProperties.isSpace(level)
            || (entity instanceof IEntityBreathable breathable && breathable.canBreath())
            || OxygenUtil.isAABBInBreathableAirBlock(entity))
        {
            return;
        }
        if (!NeoForge.EVENT_BUS.post(new GCCoreOxygenSuffocationEvent.Pre(entity)).isCanceled())
        {
            entity.hurtServer(level, DamageSourceGC.source(level, DamageSourceGC.OXYGEN_SUFFOCATION),
                Math.max(ConfigManagerCore.suffocationDamage / 2, 1));
            NeoForge.EVENT_BUS.post(new GCCoreOxygenSuffocationEvent.Post(entity));
        }
    }

    public static boolean oilPresent(WorldGenLevel world, Random rand, int x, int z, BlockVec3 pos)
    {
        boolean doGen2 = false;

        for (Integer dim : ConfigManagerCore.externalOilGen)
        {
            if (dim == GCCoreUtil.getDimensionID(world.getLevel()))
            {
                doGen2 = true;
                break;
            }
        }

        if (!doGen2)
        {
            return false;
        }

        final var biome = world.getBiome(new BlockPos(x + 8, 0, z + 8));

        if (world.getLevel().dimension().equals(Level.END) || biome.is(BiomeTags.IS_NETHER))
        {
            return false;
        }

        rand.setSeed(world.getSeed());
        long i1 = rand.nextInt() / 2L * 2L + 1L;
        long j1 = rand.nextInt() / 2L * 2L + 1L;
        rand.setSeed(x * i1 + z * j1 ^ world.getSeed());

        double randMod = Math.min(0.2D, 0.05D * ConfigManagerCore.oilGenFactor);

        if (biome.is(BiomeTags.IS_MOUNTAIN))
        {
            randMod /= 2;
        }
        if (biome.is(BiomeTags.IS_OCEAN))
        {
            randMod *= 1.8;
        }
        if (biome.is(Biomes.DESERT))
        {
            randMod *= 1.8;
        }

        final boolean flag1 = rand.nextDouble() <= randMod;
        final boolean flag2 = rand.nextDouble() <= randMod;

        if (flag1 || flag2)
        {
            pos.y = 17 + rand.nextInt(10) + rand.nextInt(5);
            pos.x = x + 8 - rand.nextInt(16); // do not change without thinking
                                              // about chunk loading, see notes
                                              // in generateOil()
            pos.z = z + 8 - rand.nextInt(16); // do not change without thinking
                                              // about chunk loading, see notes
                                              // in generateOil()
            return true;
        }

        return false;
    }

    /**
     * xx, zz are the central position of 4 chunks: the chunk currently being
     * populated + 1 in the x,z plane We must not stray more than 1 chunk away
     * from this position, that's 16 blocks
     */
    public static boolean generateOil(WorldGenLevel world, Random rand, int xx, int zz, boolean testFirst)
    {
        boolean generated = false;
        BlockVec3 pos = new BlockVec3();
        if (world instanceof ServerLevel live &&
            (!live.hasChunkAt(new BlockPos(xx - 15, 0, zz - 15)) || !live.hasChunkAt(new BlockPos(xx + 16, 0, zz - 15))
                || !live.hasChunkAt(new BlockPos(xx - 15, 0, zz + 16)) || !live.hasChunkAt(new BlockPos(xx + 16, 0, zz + 16))))
        {
            return false;
        }
        if (oilPresent(world, rand, xx, zz, pos))
        {
            int x = pos.x;
            int cy = pos.y;
            int z = pos.z;
            int r = 3 + rand.nextInt(5);

            // The method loads blocks in the range (x - r - 1) to (x + r + 1) -
            // whatever the randoms, all these positions must be inside the +/-1
            // chunk range
            // This can be minimum xx - 7 - 7 - 1, that's OK!
            // This can be maximum xx + 8 + 7 + 1, that's also OK!

            if (testFirst && checkOilPresent(world, x, cy, z, r))
            {
                return false;
            }

            final int r2 = r * r;

            BlockState crudeOil = GCFluids.OIL.block.get().defaultBlockState();
            for (int bx = -r; bx <= r; bx++)
            {
                for (int by = -r + 2; by <= r - 2; by++)
                {
                    int xySquared = bx * bx + by * by * 3;
                    for (int bz = -r; bz <= r; bz++)
                    {
                        if (xySquared + bz * bz <= r2)
                        {
                            if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x - 1, by + cy, bz + z)))
                            {
                                continue;
                            }
                            if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x + 1, by + cy, bz + z)))
                            {
                                continue;
                            }
                            if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x, by + cy - 1, bz + z)))
                            {
                                continue;
                            }
                            if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x, by + cy, bz + z - 1)))
                            {
                                continue;
                            }
                            if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x, by + cy, bz + z + 1)))
                            {
                                continue;
                            }
                            if (EventHandlerGC.checkBlockAbove(world, new BlockPos(bx + x, by + cy + 1, bz + z)))
                            {
                                continue;
                            }

                            BlockPos target = new BlockPos(bx + x, by + cy, bz + z);
                            if (world.ensureCanWrite(target))
                            {
                                generated |= world.setBlock(target, crudeOil, Block.UPDATE_CLIENTS);
                            }
                        }
                    }
                }
            }
        }
        return generated;
    }

    private static boolean checkOilPresent(WorldGenLevel world, int x, int cy, int z, int r)
    {
        final int r2 = r * r;

        for (int bx = -r; bx <= r; bx++)
        {
            for (int by = -r + 2; by <= r - 2; by++)
            {
                int xySquared = bx * bx + by * by * 3;
                for (int bz = -r; bz <= r; bz++)
                {
                    if (xySquared + bz * bz <= r2)
                    {
                        if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x - 1, by + cy, bz + z)))
                        {
                            continue;
                        }
                        if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x + 1, by + cy, bz + z)))
                        {
                            continue;
                        }
                        if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x, by + cy - 1, bz + z)))
                        {
                            continue;
                        }
                        if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x, by + cy, bz + z - 1)))
                        {
                            continue;
                        }
                        if (EventHandlerGC.checkBlock(world, new BlockPos(bx + x, by + cy, bz + z + 1)))
                        {
                            continue;
                        }
                        if (EventHandlerGC.checkBlockAbove(world, new BlockPos(bx + x, by + cy + 1, bz + z)))
                        {
                            continue;
                        }

                        if (world.getBlockState(new BlockPos(bx + x, by + cy, bz + z)).getBlock() == GCFluids.OIL.block.get())
                        {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public static void retrogenOil(WorldGenLevel world, LevelChunk chunk)
    {
        var pos = chunk.getPos();
        generateOil(world, new Random(), pos.getMinBlockX(), pos.getMinBlockZ(), true);
    }

    private static boolean checkBlock(WorldGenLevel w, BlockPos pos)
    {
        BlockState state = w.getBlockState(pos);
        Block b = state.getBlock();
        if (state.isAir())
        {
            return true;
        }
        return b instanceof LiquidBlock && b != GCFluids.OIL.block.get();
    }

    private static boolean checkBlockAbove(WorldGenLevel w, BlockPos pos)
    {
        Block b = w.getBlockState(pos).getBlock();
        if (b instanceof SandBlock)
        {
            return true;
        }
        if (b == Blocks.GRAVEL)
        {
            return true;
        }
        return false;
    }

    public static void schematicUnlocked(Unlock event)
    {
        GCPlayerStats stats = GCPlayerStats.get(event.player);

        if (stats != null && !stats.getUnlockedSchematics().contains(event.page))
        {
            stats.getUnlockedSchematics().add(event.page);
            Collections.sort(stats.getUnlockedSchematics());

            if (event.player != null && event.player.connection != null)
            {
                Integer[] iArray = new Integer[stats.getUnlockedSchematics().size()];

                for (int i = 0; i < iArray.length; i++)
                {
                    ISchematicPage page = stats.getUnlockedSchematics().get(i);
                    iArray[i] = page == null ? -2 : page.getPageID();
                }

                List<Object> objList = new ArrayList<>();
                objList.add(iArray);

                GalacticraftCore.packetPipeline.sendTo(new PacketSimple(EnumSimplePacket.C_UPDATE_SCHEMATIC_LIST, GCCoreUtil.getDimensionID(event.player.level()), objList), event.player);
            }
        }
    }

    public void onPlayerDeath(LivingDropsEvent event)
    {
        if (!(event.getEntity() instanceof ServerPlayer player)
            || player.level().getGameRules().get(GameRules.KEEP_INVENTORY))
        {
            return;
        }

        var inventory = GCPlayerStats.get(player).getExtendedInventory();
        for (int slot = inventory.getContainerSize() - 1; slot >= 0; slot--)
        {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty())
            {
                ItemEntity drop = new ItemEntity(player.level(), player.getX(), player.getEyeY() - 0.3D, player.getZ(), stack);
                drop.setDefaultPickUpDelay();
                event.getDrops().add(drop);
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
    }

    public static final class Client
    {
        public static void registerItemDataInitialization()
        {
            NeoForge.EVENT_BUS.addListener(RecipesReceivedEvent.class, event -> GalacticraftCore.initializeItemData());
        }

        public static void register()
        {
            NeoForge.EVENT_BUS.addListener(FlipPage.class, Client::schematicFlipEvent);
            NeoForge.EVENT_BUS.addListener(ViewportEvent.ComputeFogColor.class, event -> {
                if (event.getCamera().entity() instanceof LivingEntity entity && entity.hasEffect(MobEffects.NIGHT_VISION)
                    && event.getCamera().getFluidInCamera() == FogType.NONE && GCWorldProperties.isVacuum(entity.level()))
                {
                    var fog = entity.level().environmentAttributes().getDimensionValue(EnvironmentAttributes.FOG_COLOR);
                    event.setRed(fog.x());
                    event.setGreen(fog.y());
                    event.setBlue(fog.z());
                }
            });
        }

        public static void schematicFlipEvent(FlipPage event)
        {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null
                || !(event.currentGui instanceof GuiPositionedContainer<?> screen))
            {
                return;
            }
            var stats = GCPlayerStatsClient.get(minecraft.player);
            var pages = new TreeSet<Integer>();
            pages.add(ConfigManagerCore.idSchematicRocketT1);
            pages.add(ConfigManagerCore.idSchematicAddSchematic);
            if (stats != null)
            {
                for (ISchematicPage page : stats.getUnlockedSchematics())
                {
                    if (page != null)
                    {
                        pages.add(page.getPageID());
                    }
                }
            }
            Integer destination = event.direction > 0 ? pages.higher(event.index) : pages.lower(event.index);
            if (destination != null)
            {
                GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_OPEN_SCHEMATIC_PAGE,
                    GCCoreUtil.getDimensionID(minecraft.level), new Object[] {destination, screen.getX(), screen.getY(), screen.getZ()}));
            }
        }
    }

    public final class SleepCancelledEvent extends Event
    {
    }

    public final class OrientCameraEvent extends Event
    {
    }
}
