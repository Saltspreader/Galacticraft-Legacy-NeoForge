/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.api.entity;

/**
 * Implement into entities that make a sound all the time, like rockets
 */
public interface IEntityNoisy
{

    boolean hasSoundUpdater();

    void setSoundUpdater(Runnable stopSound);
}
