/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.world;

import java.util.Random;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

/**
 * Implement into WorldProvider for customizing spawning players and other
 * entities into space dimension <p> You can also create a separate class,
 * implement it there, then register it in @GalacticraftRegistry
 */
public interface ITeleportType
{

    /**
     * This method is used to determine if a player will open parachute upon
     * entering the dimension
     *
     * @return whether player will set parachute open upon entering this
     *         dimension
     */
    boolean useParachute();

    /**
     * Gets the player spawn location when entering this dimension
     *
     * @param world The world to be spawned into
     * @param player The player to be teleported
     * @return a vector3 object containing the coordinates to be spawned into
     *         the world with
     */
    Vector3 getPlayerSpawnLocation(ServerLevel world, ServerPlayer player);

    /**
     * Gets the entity (non-player) spawn location when entering this dimension
     *
     * @param world The world to be spawned into
     * @param entity the non-player entity to be teleported
     * @return a vector3 object containing the coordinates to be spawned into
     *         the world with
     */
    Vector3 getEntitySpawnLocation(ServerLevel world, Entity entity);

    /**
     * Gets the parachest spawn location when entering this dimension. Return
     * null for no parachest spawn
     *
     * @param world The world to be spawned into
     * @param player The player being teleported
     * @param rand The random instance
     * @return a vector3 object containing the coordinates to be spawned into
     *         the world with. Return null for no spawn
     */
    Vector3 getParaChestSpawnLocation(ServerLevel world, ServerPlayer player, Random rand);

    /**
     * Called when player is transferred to a space dimension
     *
     * @param newWorld The world object of the entered world
     * @param player The player that has transferred dimensions
     * @param ridingAutoRocket If the player is riding an auto rocket. Do not
     *        spawn in landers if so.
     */
    void onSpaceDimensionChanged(Level newWorld, ServerPlayer player, boolean ridingAutoRocket);

    /**
     * Used by Asteroids Survival game mode to set up the initial lander
     * inventory
     * 
     * @param player
     */
    void setupAdventureSpawn(ServerPlayer player);
}
