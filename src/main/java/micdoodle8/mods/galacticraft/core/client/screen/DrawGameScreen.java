/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.screen;

import java.util.UUID;
import com.mojang.authlib.GameProfile;
import micdoodle8.mods.galacticraft.api.client.IScreenManager;
import micdoodle8.mods.galacticraft.core.tile.TileEntityTelemetry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;

public class DrawGameScreen implements IScreenManager
{



    private float scaleX;
    private float scaleZ;

    public BlockEntity driver;
    public static DynamicTexture reusableMap; // This will be set up in
                                              // MapUtil.resetClientBody()
    public int[] localMap = null;
    public boolean mapDone = false;

    private UUID previewUuid;
    private Entity previewEntity;

    Entity telemetrySubject(TileEntityTelemetry telemetry)
    {
        if (!(this.getLevel() instanceof ClientLevel level) || telemetry.clientSubjectUuid == null)
        {
            this.previewUuid = null;
            this.previewEntity = null;
            return null;
        }
        Entity loaded = level.getEntity(telemetry.clientSubjectId);
        if (loaded != null && telemetry.clientSubjectUuid.equals(loaded.getUUID()))
        {
            return loaded;
        }
        if (!telemetry.clientSubjectUuid.equals(this.previewUuid))
        {
            this.previewUuid = telemetry.clientSubjectUuid;
            this.previewEntity = telemetry.clientPlayer
                ? new RemotePlayer(level, this.playerProfile(telemetry.clientName))
                : telemetry.clientSubjectType == null ? null : telemetry.clientSubjectType.create(level, EntitySpawnReason.LOAD);
        }
        return this.previewEntity;
    }

    private GameProfile playerProfile(String name)
    {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : connection.getPlayerInfo(this.previewUuid);
        return info == null ? new GameProfile(this.previewUuid, name) : info.getProfile();
    }

    public DrawGameScreen(float scaleXparam, float scaleZparam, BlockEntity te)
    {
        this.scaleX = scaleXparam;
        this.scaleZ = scaleZparam;
        this.driver = te;
    }

    public boolean check(float scaleXparam, float scaleZparam)
    {
        return this.scaleX == scaleXparam && this.scaleZ == scaleZparam;
    }

    @Override
    public Level getLevel()
    {
        return this.driver == null ? null : this.driver.getLevel();
    }

    public float getScaleZ()
    {
        return scaleZ;
    }

    public float getScaleX()
    {
        return scaleX;
    }
}
