/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.advancement;

import micdoodle8.mods.galacticraft.core.Constants;
import net.minecraft.advancements.triggers.CriterionTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class GCTriggers
{
    private static final DeferredRegister<CriterionTrigger<?>> TYPES = DeferredRegister.create(Registries.TRIGGER_TYPE, Constants.MOD_ID_CORE);

    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> LAUNCH_ROCKET = TYPES.register("launch_rocket", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> FIND_MOON_BOSS = TYPES.register("boss_moon", PlayerTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, PlayerTrigger> CREATE_SPACE_STATION = TYPES.register("create_space_station", PlayerTrigger::new);

    private GCTriggers()
    {
    }

    public static void register(IEventBus modBus)
    {
        TYPES.register(modBus);
    }
}
