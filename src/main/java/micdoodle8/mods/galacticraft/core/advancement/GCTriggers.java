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
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class GCTriggers
{
    private static final DeferredRegister<CriterionTrigger<?>> TYPES = DeferredRegister.create(Registries.TRIGGER_TYPE, Constants.MOD_ID_CORE);

    public static final RegistryObject<PlayerTrigger> LAUNCH_ROCKET = TYPES.register("launch_rocket", PlayerTrigger::new);
    public static final RegistryObject<PlayerTrigger> FIND_MOON_BOSS = TYPES.register("boss_moon", PlayerTrigger::new);
    public static final RegistryObject<PlayerTrigger> CREATE_SPACE_STATION = TYPES.register("create_space_station", PlayerTrigger::new);

    private GCTriggers()
    {
    }

    public static void register(FMLJavaModLoadingContext context)
    {
        TYPES.register(context.getModBusGroup());
    }
}
