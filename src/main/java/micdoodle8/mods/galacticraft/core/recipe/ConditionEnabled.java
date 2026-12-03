/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.recipe;

import com.mojang.serialization.MapCodec;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public enum ConditionEnabled implements ICondition, StringRepresentable
{
    DEFAULT_CANISTER("can_default"),
    ALTERNATE_CANISTER("can_alt"),
    NO_ACTUALLY_ADDITIONS("aa_loaded");

    private static final MapCodec<ConditionEnabled> CODEC =
        StringRepresentable.fromEnum(ConditionEnabled::values).fieldOf("data");
    private static final DeferredRegister<MapCodec<? extends ICondition>> SERIALIZERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Constants.MOD_ID_CORE);

    static
    {
        SERIALIZERS.register("condition", () -> CODEC);
    }

    private final String name;

    ConditionEnabled(String name)
    {
        this.name = name;
    }

    public static void register(IEventBus modBus)
    {
        SERIALIZERS.register(modBus);
    }

    @Override
    public boolean test(IContext context)
    {
        return switch (this)
        {
            case DEFAULT_CANISTER -> !ConfigManagerCore.alternateCanisterRecipe;
            case ALTERNATE_CANISTER -> ConfigManagerCore.alternateCanisterRecipe;
            case NO_ACTUALLY_ADDITIONS -> !ModList.get().isLoaded("actuallyadditions");
        };
    }

    @Override
    public MapCodec<ConditionEnabled> codec()
    {
        return CODEC;
    }

    @Override
    public String getSerializedName()
    {
        return this.name;
    }
}
