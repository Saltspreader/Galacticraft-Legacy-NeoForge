/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.entities.player;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;

public interface IPlayerClient
{

    void move(LocalPlayer player, MoverType type, double x, double y, double z);

    void onUpdate(LocalPlayer player);

    void onLivingUpdatePre(LocalPlayer player);

    void onLivingUpdatePost(LocalPlayer player);

    float getBedOrientationInDegrees(LocalPlayer player, float vanillaDegrees);

    boolean isEntityInsideOpaqueBlock(LocalPlayer player, boolean vanillaInside);

    boolean wakeUpPlayer(LocalPlayer player, boolean immediately, boolean updateWorldFlag, boolean setSpawn);

    void onBuild(int i, LocalPlayer player);
}
