/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.core.network.GalacticraftChannelHandler.TargetPoint;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.item.ItemEntity;
import micdoodle8.mods.galacticraft.core.util.EntityDrops;
import net.minecraft.network.chat.Component;
import java.util.List;
import net.minecraft.util.RandomSource;

import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.BossEvent;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;


import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.tile.TileEntityDungeonSpawner;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTreasureChest;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

public abstract class EntityBossBase extends Monster implements IBoss
{

    protected TileEntityDungeonSpawner<?> spawner;
    public int deathTicks = 0;

    public int entitiesWithin;
    public int entitiesWithinLast;

    private final ServerBossEvent bossInfo = new ServerBossEvent(this.getUUID(), this.getDisplayName(), getHealthBarColor(), BossEvent.BossBarOverlay.PROGRESS);

    protected EntityBossBase(EntityType<? extends EntityBossBase> type, Level level)
    {
        super(type, level);
    }

    public abstract int getChestTier();

    public abstract ItemStack getGuaranteedLoot(RandomSource rand);

    public abstract void dropKey();

    protected void spawnBossDrop(ItemStack stack, float yOffset)
    {
        ItemEntity drop = EntityDrops.spawn(this, stack, yOffset);
        if (drop != null)
        {
            Vec3 motion = drop.getDeltaMovement();
            drop.setDeltaMovement(motion.x, -2.0D, motion.z);
        }
    }

    public abstract BossEvent.BossBarColor getHealthBarColor();

    @Override
    protected void customServerAiStep(ServerLevel level)
    {
        this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
        super.customServerAiStep(level);
    }

    @Override
    protected void tickDeath()
    {
        ++this.deathTicks;

        if (this.deathTicks >= 180 && this.deathTicks <= 200)
        {
            final float x = (this.getRandom().nextFloat() - 0.5F) * this.getBbWidth();
            final float y = (this.getRandom().nextFloat() - 0.5F) * (this.getBbHeight() / 2.0F);
            final float z = (this.getRandom().nextFloat() - 0.5F) * this.getBbWidth();
            this.level().addParticle(ParticleTypes.EXPLOSION_EMITTER, this.getX() + x, this.getY() + 2.0D + y, this.getZ() + z, 0.0D, 0.0D, 0.0D);
        }

        int i;
        int j;

        if (!this.level().isClientSide())
        {
            if (this.deathTicks >= 180 && this.deathTicks % 5 == 0)
            {
                GalacticraftCore.packetPipeline.sendToAllAround(new PacketSimple(PacketSimple.EnumSimplePacket.C_PLAY_SOUND_EXPLODE, GCCoreUtil.getDimensionID(this.level()), new Object[]
                {}), new TargetPoint(GCCoreUtil.getDimensionID(this.level()), this.getX(), this.getY(), this.getZ(), 40.0D));
            }

            if (this.deathTicks > 150 && this.deathTicks % 5 == 0)
            {
                i = 30;

                while (i > 0)
                {
                    j = ExperienceOrb.getExperienceValue(i);
                    i -= j;
                    this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY(), this.getZ(), j));
                }
            }
        }

        if (this.deathTicks == 200 && !this.level().isClientSide())
        {
            i = 20;

            while (i > 0)
            {
                j = ExperienceOrb.getExperienceValue(i);
                i -= j;
                this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY(), this.getZ(), j));
            }

            TileEntityTreasureChest chest = null;

            if (this.spawner != null && this.spawner.getChestPos() != null)
            {
                BlockEntity chestTest = this.level().getBlockEntity(this.spawner.getChestPos());

                if (chestTest != null && chestTest instanceof TileEntityTreasureChest)
                {
                    chest = (TileEntityTreasureChest) chestTest;
                }
            }

            if (chest == null)
            {
                // Fallback to finding closest chest
                chest = TileEntityTreasureChest.findClosest(this, this.getChestTier());
            }

            if (chest != null)
            {
                double dist = this.distanceToSqr(chest.getBlockPos().getX() + 0.5, chest.getBlockPos().getY() + 0.5, chest.getBlockPos().getZ() + 0.5);
                if (dist < 1000 * 1000)
                {
                    if (!chest.locked)
                    {
                        chest.locked = true;
                    }

                    for (int k = 0; k < chest.getContainerSize(); k++)
                    {
                        chest.setItem(k, ItemStack.EMPTY);
                    }

                    chest.fillWithLoot(null);

//

                    ItemStack schematic = this.getGuaranteedLoot(this.getRandom());
                    int slot = this.getRandom().nextInt(chest.getContainerSize());
                    chest.setItem(slot, schematic);
                }
            }

            this.dropKey();

            super.discard();

            if (this.spawner != null)
            {
                this.spawner.onBossDefeated();
            }
        }
    }

    @Override
    public void aiStep()
    {
        if (this.level().isClientSide())
        {
            this.setHealth(this.getHealth());
        }

        if (this.spawner != null)
        {
            List<Player> playersWithin = this.level().getEntitiesOfClass(Player.class, this.spawner.getRangeBounds());

            this.entitiesWithin = playersWithin.size();

            if (this.entitiesWithin == 0 && this.entitiesWithinLast != 0)
            {
                List<Player> entitiesWithin2 = this.level().getEntitiesOfClass(Player.class, this.spawner.getRangeBoundsPlus11());

                for (Player p : entitiesWithin2)
                {
                    p.sendSystemMessage(Component.literal(GCCoreUtil.translate("gui.skeleton_boss.message")));
                }

                this.discard();
                // Note: spawner.isBossDefeated is false, so the boss will
                // respawn if any player comes back inside the room

                return;
            }

            this.entitiesWithinLast = this.entitiesWithin;
        }

        super.aiStep();
    }

    @Override
    public void remove(RemovalReason reason)
    {
        if (reason != RemovalReason.DISCARDED || this.isRemoved())
        {
            super.remove(reason);
            return;
        }

        if (this.spawner != null)
        {
            this.spawner.onBossDiscarded(this);
        }

        super.remove(reason);
    }

    @Override
    public void onBossSpawned(TileEntityDungeonSpawner spawner)
    {
        this.spawner = spawner;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player)
    {
        super.startSeenByPlayer(player);
        this.bossInfo.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player)
    {
        super.stopSeenByPlayer(player);
        this.bossInfo.removePlayer(player);
    }
}
