/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import java.util.UUID;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import micdoodle8.mods.galacticraft.api.vector.Vector2;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.entities.EntityLanderBase;

import io.netty.buffer.ByteBuf;

public class PacketEntityUpdate extends PacketBase
{

    private int entityID;
    private Vector3 position;
    private float rotationYaw;
    private float rotationPitch;
    private Vector3 motion;
    private boolean onGround;

    public PacketEntityUpdate()
    {
        super();
    }

    public PacketEntityUpdate(int entityID, Vector3 position, Vector2 rotation, Vector3 motion, boolean onGround, int dimID)
    {
        super(dimID);
        this.entityID = entityID;
        this.position = position;
        this.rotationYaw = (float) rotation.x;
        this.rotationPitch = (float) rotation.y;
        this.motion = motion;
        this.onGround = onGround;
    }

    public PacketEntityUpdate(Entity entity)
    {
        this(entity.getId(), new Vector3(entity.getX(), entity.getY(), entity.getZ()), new Vector2(entity.getYRot(), entity.getXRot()),
            new Vector3(entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z), entity.onGround(), GCCoreUtil.getDimensionID(entity.level()));
    }

    @Override
    public void encodeInto(ByteBuf buffer)
    {
        super.encodeInto(buffer);
        buffer.writeInt(this.entityID);
        buffer.writeDouble(this.position.x);
        buffer.writeDouble(this.position.y);
        buffer.writeDouble(this.position.z);
        buffer.writeFloat(this.rotationYaw);
        buffer.writeFloat(this.rotationPitch);
        buffer.writeDouble(this.motion.x);
        buffer.writeDouble(this.motion.y);
        buffer.writeDouble(this.motion.z);
        buffer.writeBoolean(this.onGround);
    }

    @Override
    public void decodeInto(ByteBuf buffer)
    {
        super.decodeInto(buffer);
        this.entityID = buffer.readInt();
        this.position = new Vector3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        this.rotationYaw = buffer.readFloat();
        this.rotationPitch = buffer.readFloat();
        this.motion = new Vector3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
        this.onGround = buffer.readBoolean();
    }

    @Override
    public void handleClientSide(Player player)
    {
        this.setEntityData(player);
    }

    @Override
    public void handleServerSide(Player player)
    {
        this.setEntityData(player);
    }

    private void setEntityData(Player player)
    {
        Entity entity = player.level().getEntity(this.entityID);

        if (entity instanceof IEntityFullSync && !(entity instanceof EntityLanderBase))
        {
            if (player.level().isClientSide() || player.getUUID().equals(((IEntityFullSync) entity).getOwnerUUID()) || ((IEntityFullSync) entity).getOwnerUUID() == null)
            {
                IEntityFullSync controllable = (IEntityFullSync) entity;
                controllable.setPositionRotationAndMotion(this.position.x, this.position.y, this.position.z, this.rotationYaw, this.rotationPitch, this.motion.x, this.motion.y, this.motion.z,
                    this.onGround);
            }
        }
    }

    public interface IEntityFullSync
    {

        void setPositionRotationAndMotion(double x, double y, double z, float yaw, float pitch, double motX, double motY, double motZ, boolean onGround);

        UUID getOwnerUUID();
    }
}
