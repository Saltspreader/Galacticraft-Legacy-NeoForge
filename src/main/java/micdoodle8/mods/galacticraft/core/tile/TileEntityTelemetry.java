/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.tile;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import micdoodle8.mods.galacticraft.api.entity.ITelemetry;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import micdoodle8.mods.galacticraft.core.GCBlockEntities;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStats;
import micdoodle8.mods.galacticraft.core.util.GCItemData;
import micdoodle8.mods.galacticraft.core.util.GCMath;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.resources.Identifier;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class TileEntityTelemetry extends BlockEntity
{
    public int[] clientData = {-1, -1, -1, -1, -1};
    public String clientName = "";
    public boolean clientLiving;
    public boolean clientPlayer;
    public int clientSubjectId = -1;
    public EntityType<?> clientSubjectType;
    public UUID clientSubjectUuid;

    private static final Set<TileEntityTelemetry> CLIENT_UNITS = new HashSet<>();
    private static final Set<TileEntityTelemetry> SERVER_UNITS = new HashSet<>();
    private String sampleName = "";
    private int[] samples = {-1, -1, -1, -1, -1};
    private boolean sampleLiving;
    private boolean samplePlayer;
    private int sampleSubjectId = -1;
    private EntityType<?> sampleSubjectType;
    private UUID sampleSubjectUuid;
    public Entity linkedEntity;
    private UUID toUpdate = null;
    private int pulseRate = 400;
    private int lastHurttime = 0;
    private int ticks = 0;

    public TileEntityTelemetry(BlockPos pos, BlockState state)
    {
        super(GCBlockEntities.TELEMETRY.get(), pos, state);
    }

    @Override
    public void onLoad()
    {
        super.onLoad();
        if (this.getLevel() != null)
        {
            (this.getLevel().isClientSide() ? CLIENT_UNITS : SERVER_UNITS).add(this);
        }
    }

    @Override
    public void setRemoved()
    {
        super.setRemoved();
        if (this.getLevel() != null)
        {
            (this.getLevel().isClientSide() ? CLIENT_UNITS : SERVER_UNITS).remove(this);
        }
    }

    public void update()
    {
        if (++this.ticks % 2 != 0)
        {
            return;
        }
        if (this.linkedEntity != null && this.linkedEntity.isRemoved())
        {
            this.toUpdate = this.linkedEntity.getUUID();
            this.linkedEntity = null;
        }
        if (this.toUpdate != null && this.getLevel() instanceof ServerLevel server)
        {
            Entity entity = server.getEntity(this.toUpdate);
            if (entity == null)
            {
                entity = server.getServer().getPlayerList().getPlayer(this.toUpdate);
            }
            if (entity != null)
            {
                this.addTrackedEntity(entity);
            }
        }

        int[] data = {-1, -1, -1, -1, -1};
        if (this.linkedEntity != null)
        {
            double xmotion = linkedEntity.getDeltaMovement().x;
            double ymotion = linkedEntity instanceof LivingEntity ? linkedEntity.getDeltaMovement().y + 0.078D : linkedEntity.getDeltaMovement().y;
            double zmotion = linkedEntity.getDeltaMovement().z;
            data[2] = (int) (GCMath.sqrt(xmotion * xmotion + ymotion * ymotion + zmotion * zmotion) * 2000D);

            if (linkedEntity instanceof ITelemetry)
            {
                ((ITelemetry) linkedEntity).transmitData(data);
            } else if (linkedEntity instanceof LivingEntity)
            {
                LivingEntity eLiving = (LivingEntity) linkedEntity;
                data[0] = eLiving.hurtTime;

                // Calculate a "pulse rate" based on motion and taking
                // damage
                this.pulseRate--;
                if (eLiving.hurtTime > this.lastHurttime)
                {
                    this.pulseRate += 100;
                }
                this.lastHurttime = eLiving.hurtTime;
                if (eLiving.getVehicle() != null)
                {
                    data[2] /= 4; // reduced pulse effect if riding a
                                  // vehicle
                } else if (data[2] > 1)
                {
                    this.pulseRate += 2;
                }
                this.pulseRate += Math.max(data[2] - pulseRate, 0) / 4;
                if (this.pulseRate > 2000)
                {
                    this.pulseRate = 2000;
                }
                if (this.pulseRate < 400)
                {
                    this.pulseRate = 400;
                }
                data[2] = this.pulseRate / 10;

                data[1] = (int) (eLiving.getHealth() * 100 / eLiving.getMaxHealth());
                if (eLiving instanceof ServerPlayer)
                {
                    data[3] = ((ServerPlayer) eLiving).getFoodData().getFoodLevel() * 5;
                    GCPlayerStats stats = GCPlayerStats.get(eLiving);
                    data[4] = stats.getAirRemaining() * 4096 + stats.getAirRemaining2();
                }
            }
        }

        Entity subject = this.linkedEntity;
        String name = subject == null ? "" : subject.getName().getString();
        int id = subject == null || subject.level() != this.getLevel() ? -1 : subject.getId();
        EntityType<?> subjectType = subject == null ? null : subject.getType();
        UUID subjectUuid = subject == null ? null : subject.getUUID();
        boolean living = subject instanceof LivingEntity && !(subject instanceof ITelemetry);
        boolean player = subject instanceof ServerPlayer;
        if (!name.equals(this.sampleName) || !Arrays.equals(data, this.samples) || id != this.sampleSubjectId
            || living != this.sampleLiving || player != this.samplePlayer
            || !Objects.equals(subjectUuid, this.sampleSubjectUuid))
        {
            this.sampleName = name;
            this.samples = data;
            this.sampleSubjectId = id;
            this.sampleSubjectType = subjectType;
            this.sampleSubjectUuid = subjectUuid;
            this.sampleLiving = living;
            this.samplePlayer = player;
            BlockState state = this.getBlockState();
            this.getLevel().sendBlockUpdated(this.getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        CompoundTag tag = new CompoundTag();
        tag.putString("Name", this.sampleName);
        tag.putInt("Subject", this.sampleSubjectId);
        tag.putBoolean("Living", this.sampleLiving);
        tag.putBoolean("Player", this.samplePlayer);
        if (this.sampleSubjectType != null)
        {
            tag.putString("EntityType", BuiltInRegistries.ENTITY_TYPE.getKey(this.sampleSubjectType).toString());
        }
        if (this.sampleSubjectUuid != null)
        {
            tag.store("EntityUuid", UUIDUtil.CODEC, this.sampleSubjectUuid);
        }
        for (int i = 0; i < this.samples.length; i++)
        {
            tag.putInt("Sample" + i, this.samples[i]);
        }
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(ValueInput input, HolderLookup.Provider registries)
    {
        this.clientName = input.getStringOr("Name", "");
        this.clientSubjectId = input.getIntOr("Subject", -1);
        this.clientLiving = input.getBooleanOr("Living", false);
        this.clientPlayer = input.getBooleanOr("Player", false);
        this.clientSubjectType = input.getString("EntityType").map(Identifier::tryParse)
            .map(BuiltInRegistries.ENTITY_TYPE::getValue).orElse(null);
        this.clientSubjectUuid = input.read("EntityUuid", UUIDUtil.CODEC).orElse(null);
        for (int i = 0; i < this.clientData.length; i++)
        {
            this.clientData[i] = input.getIntOr("Sample" + i, -1);
        }
    }

    @Override
    public void onDataPacket(Connection connection, ValueInput input, HolderLookup.Provider registries)
    {
        this.handleUpdateTag(input, registries);
    }

    public void receiveUpdate(List<Object> data, int dimID)
    {
        String name = (String) data.get(1);
        this.clientPlayer = name.startsWith("$");
        this.clientName = this.clientPlayer ? name.substring(1) : name;
        this.clientLiving = this.clientPlayer || (Integer) data.get(3) >= 0;
        this.clientSubjectId = -1;
        Identifier entityId = this.clientPlayer ? null : Identifier.tryParse(name);
        this.clientSubjectType = entityId == null ? null : BuiltInRegistries.ENTITY_TYPE.getValue(entityId);
        this.clientSubjectUuid = null;
        for (int i = 0; i < this.clientData.length; i++)
        {
            this.clientData[i] = (Integer) data.get(i + 2);
        }
    }

    @Override
    public void loadAdditional(ValueInput nbt)
    {
        super.loadAdditional(nbt);
        long msb = nbt.getLongOr("entityUUIDMost", 0L);
        long lsb = nbt.getLongOr("entityUUIDLeast", 0L);
        this.toUpdate = msb == 0L && lsb == 0L ? null : new UUID(msb, lsb);
    }

    @Override
    public void saveAdditional(ValueOutput nbt)
    {
        super.saveAdditional(nbt);
        UUID uuid = this.linkedEntity == null ? this.toUpdate : this.linkedEntity.getUUID();
        if (uuid != null)
        {
            nbt.putLong("entityUUIDMost", uuid.getMostSignificantBits());
            nbt.putLong("entityUUIDLeast", uuid.getLeastSignificantBits());
        }
    }

    public void addTrackedEntity(UUID uuid)
    {
        this.removeTrackedEntity();
        this.toUpdate = uuid;
        this.setChanged();
    }

    public void addTrackedEntity(Entity entity)
    {
        if (this.linkedEntity == entity)
        {
            return;
        }
        this.removeTrackedEntity();
        this.linkedEntity = entity;
        if (entity instanceof EntitySpaceshipBase spaceship)
        {
            spaceship.addTelemetry(this);
        }
        this.setChanged();
    }

    public void removeTrackedEntity()
    {
        this.pulseRate = 400;
        this.lastHurttime = 0;
        this.linkedEntity = null;
        this.toUpdate = null;
        this.setChanged();
    }

    public static TileEntityTelemetry getNearest(BlockEntity screen)
    {
        if (screen == null || screen.getLevel() == null)
        {
            return null;
        }
        double closest = 1025;
        TileEntityTelemetry nearest = null;
        for (TileEntityTelemetry unit : CLIENT_UNITS)
        {
            if (unit.getLevel() == screen.getLevel())
            {
                double distance = unit.getBlockPos().distSqr(screen.getBlockPos());
                if (distance < closest)
                {
                    closest = distance;
                    nearest = unit;
                }
            }
        }
        return nearest;
    }

    /**
     * Call this when a player wears a frequency module to check whether it has
     * been linked with a Telemetry Unit.
     *
     * @param held The frequency module
     * @param player
     */
    public static void frequencyModulePlayer(ItemStack held, ServerPlayer player, boolean remove)
    {
        if (held == null)
        {
            return;
        }
        CompoundTag fmData = GCItemData.read(held);
        if (fmData.contains("teDim"))
        {
            int dim = fmData.getIntOr("teDim", 0);
            int x = fmData.getIntOr("teCoordX", 0);
            int y = fmData.getIntOr("teCoordY", 0);
            int z = fmData.getIntOr("teCoordZ", 0);
            ServerLevel level = WorldUtil.getWorldForDimensionServer(player.level().getServer(), dim);
            BlockPos pos = new BlockPos(x, y, z);
            if (level != null && level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof TileEntityTelemetry telemetry)
            {
                if (!remove)
                {
                    telemetry.addTrackedEntity(player);
                }
                else if (telemetry.linkedEntity == player || player.getUUID().equals(telemetry.toUpdate))
                {
                    telemetry.removeTrackedEntity();
                }
            }
        }
    }

    public static void updateLinkedPlayer(ServerPlayer playerOld, ServerPlayer playerNew)
    {
        for (TileEntityTelemetry unit : SERVER_UNITS)
        {
            if (unit.linkedEntity == playerOld)
            {
                unit.addTrackedEntity(playerNew);
            }
        }
    }
}
