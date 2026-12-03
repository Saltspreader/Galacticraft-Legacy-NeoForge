/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities;

import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.core.GCEntityTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EntityHangingSchematic extends HangingEntity
{
    private static final EntityDataAccessor<Integer> SCHEMATIC =
        SynchedEntityData.defineId(EntityHangingSchematic.class, EntityDataSerializers.INT);

    public EntityHangingSchematic(EntityType<? extends EntityHangingSchematic> type, Level level)
    {
        super(type, level);
    }

    public EntityHangingSchematic(Level level, BlockPos pos, Direction facing, int schematic)
    {
        super(GCEntityTypes.HANGING_SCHEMATIC.get(), level, pos);
        this.setDirection(facing);
        this.entityData.set(SCHEMATIC, schematic);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
        super.defineSynchedData(builder);
        builder.define(SCHEMATIC, 0);
    }

    public int getSchematic()
    {
        return this.entityData.get(SCHEMATIC);
    }

    @Override
    protected AABB calculateBoundingBox(BlockPos pos, Direction facing)
    {
        Vec3 center = Vec3.atCenterOf(pos).relative(facing, -0.46875D)
            .relative(facing.getCounterClockWise(), 0.5D).add(0, 0.5D, 0);
        return AABB.ofSize(center, facing.getAxis() == Direction.Axis.X ? 0.0625D : 2D, 2D,
            facing.getAxis() == Direction.Axis.Z ? 0.0625D : 2D);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity tracker)
    {
        return new ClientboundAddEntityPacket(this, this.getDirection().get3DDataValue(), this.getPos());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet)
    {
        super.recreateFromPacket(packet);
        this.setDirection(Direction.from3DDataValue(packet.getData()));
    }

    @Override
    protected void tickAtCheckInterval()
    {
        // Support is checked below at the original schematic's shorter interval.
    }

    @Override
    public void tick()
    {
        super.tick();
        if (this.level() instanceof ServerLevel server && !this.isRemoved() && this.tickCount % 11 == 0 && !this.survives())
        {
            this.discard();
            this.dropItem(server, null);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output)
    {
        super.addAdditionalSaveData(output);
        output.putInt("schem", this.getSchematic());
        output.store("facing", Direction.CODEC, this.getDirection());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input)
    {
        if (input.read(TAG_BLOCK_POS, BlockPos.CODEC).isEmpty()
            && input.getInt("TileX").isPresent() && input.getInt("TileY").isPresent()
            && input.getInt("TileZ").isPresent())
        {
            BlockPos legacyAnchor = new BlockPos(input.getIntOr("TileX", 0), input.getIntOr("TileY", 0),
                input.getIntOr("TileZ", 0));
            this.pos = legacyAnchor.closerThan(this.blockPosition(), 16) ? legacyAnchor : this.blockPosition();
        }
        else
        {
            super.readAdditionalSaveData(input);
        }
        this.entityData.set(SCHEMATIC, input.getIntOr("schem", 0));
        Direction facing = input.read("facing", Direction.CODEC)
            .orElseGet(() -> Direction.from2DDataValue(input.getIntOr("Facing", 0)));
        this.setDirection(facing.getAxis().isHorizontal() ? facing : Direction.SOUTH);
    }

    @Override
    public void dropItem(ServerLevel level, Entity breaker)
    {
        if (level.getGameRules().get(GameRules.ENTITY_DROPS) && !(breaker instanceof Player player && player.isCreative()))
        {
            this.spawnAtLocation(level, this.getPickResult(), 0);
        }
    }

    @Override
    public ItemStack getPickResult()
    {
        return SchematicRegistry.getSchematicItem(this.getSchematic()).copy();
    }

    @Override
    public void playPlacementSound()
    {
        this.playSound(SoundEvents.PAINTING_PLACE, 1, 1);
    }
}
