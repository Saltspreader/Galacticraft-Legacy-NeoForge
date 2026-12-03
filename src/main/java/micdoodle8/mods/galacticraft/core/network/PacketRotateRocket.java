/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.network;

import micdoodle8.mods.galacticraft.api.prefab.entity.EntitySpaceshipBase;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

import io.netty.buffer.ByteBuf;

public class PacketRotateRocket extends PacketBase
{

    private int entityID;
    private float pitchDelta;
    private float yawDelta;

    public PacketRotateRocket()
    {
        super();
    }

    public PacketRotateRocket(EntitySpaceshipBase rocket, float pitchDelta, float yawDelta)
    {
        super(GCCoreUtil.getDimensionID(rocket.level()));
        this.entityID = rocket.getId();
        this.pitchDelta = pitchDelta;
        this.yawDelta = yawDelta;
    }

    @Override
    public void encodeInto(ByteBuf buffer)
    {
        super.encodeInto(buffer);
        buffer.writeInt(this.entityID);
        buffer.writeFloat(this.pitchDelta);
        buffer.writeFloat(this.yawDelta);
    }

    @Override
    public void decodeInto(ByteBuf buffer)
    {
        super.decodeInto(buffer);
        this.entityID = buffer.readInt();
        this.pitchDelta = buffer.readFloat();
        this.yawDelta = buffer.readFloat();
    }

    @Override
    public void handleClientSide(Player player)
    {

    }

    @Override
    public void handleServerSide(Player player)
    {
        Entity entity = player.level().getEntity(this.entityID);

        if (entity instanceof EntitySpaceshipBase rocket && player.getVehicle() == rocket
            && Float.isFinite(this.pitchDelta) && Float.isFinite(this.yawDelta))
        {
            rocket.turnYaw(Mth.clamp(this.yawDelta, -1F, 1F));
            if (rocket.getLaunched())
            {
                rocket.turnPitch(Mth.clamp(this.pitchDelta, -0.7F, 0.7F));
            }
        }
    }
}
