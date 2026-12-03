/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.energy;

import java.util.ArrayList;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;


/**
 * The universal energy compatibility module allows Galacticraft to be
 * compatible with most other major power systems in Minecraft as well.
 *
 * @author Calclavia, Micdoodle, radfast
 */
public class EnergyConfigHandler
{


    /**
     * Ratio of Build craft(MJ) energy to Galacticraft energy(gJ). Multiply BC3
     * energy by this to convert to gJ.
     */
    public static float BC3_RATIO = 16F;
    private static final float BC8_MICROJOULE_RATIO = 1000000F;
    public static float BC8_INTERNAL_RATIO = BC3_RATIO / BC8_MICROJOULE_RATIO;

    // Note on energy equivalence:
    //
    // In BuildCraft, 1 lump of coal produces 1600 MJ (Minecraft Joules)
    // in a Stirling Engine. This is by design: coal has 1600 ticks burn time
    // in a vanilla Furnace, which corresponds with 1600 MJ in BuildCraft.
    //
    // In Galacticraft, 1 lump of coal produces 38,400 gJ
    // in a coal generator operating at 100% hull heat (less efficient at lower
    // hull heats).

    // If 1600 MJ = 38,400 gJ then strictly 1 MJ = 24 gJ.
    // But, that feels imbalanced - for example redstone engines make too much
    // gJ if the ratio is 24.
    // So, the BC conversion ratio is set at 16.
    // Think of it as the Galacticraft coal generator at full heat turning coal
    // into
    // electrical energy 50% more efficiently than BuildCraft's Stirling Engine
    // can.

    /**
     * Ratio of RF energy to Galacticraft energy(gJ). Multiply RF energy by this
     * to convert to gJ.
     */
    public static float RF_RATIO = EnergyConfigHandler.BC3_RATIO / 10F;

    /**
     * Ratio of IC2 energy (EU) to Galacticraft energy(gJ). Multiply IC2 power
     * by this to convert to gJ.
     */
    public static float IC2_RATIO = EnergyConfigHandler.BC3_RATIO / 2.44F;

    public static float MEKANISM_RATIO = EnergyConfigHandler.IC2_RATIO / 10F;

    private static int conversionLossFactor = 100;

    /**
     * Convert gJ back to Buildcraft MJ (microJoules)
     */
    public static float TO_BC_RATIO = 1 / EnergyConfigHandler.BC3_RATIO * BC8_MICROJOULE_RATIO;

    /**
     * Convert gJ back to RF
     */
    public static float TO_RF_RATIO = 1 / EnergyConfigHandler.RF_RATIO;

    /**
     * Convert gJ back to IC2 EU
     */
    public static float TO_IC2_RATIO = 1 / EnergyConfigHandler.IC2_RATIO;

    public static float TO_MEKANISM_RATIO = 1 / EnergyConfigHandler.MEKANISM_RATIO;

    public static float TO_BC_RATIOdisp = 1 / EnergyConfigHandler.BC3_RATIO;
    public static float TO_RF_RATIOdisp = 1 / EnergyConfigHandler.RF_RATIO;
    public static float TO_IC2_RATIOdisp = 1 / EnergyConfigHandler.IC2_RATIO;
    public static float TO_MEKANISM_RATIOdisp = 1 / EnergyConfigHandler.MEKANISM_RATIO;

    public static boolean displayEnergyUnitsBC = false;
    public static boolean displayEnergyUnitsIC2 = false;
    public static boolean displayEnergyUnitsMek = false;
    public static boolean displayEnergyUnitsRF = false;

    public static boolean disableFEInput = false;
    public static boolean disableFEOutput = false;

    private static final ForgeConfigSpec.DoubleValue FORGE_RATIO;
    private static final ForgeConfigSpec.IntValue CONVERSION_LOSS_FACTOR;
    private static final ForgeConfigSpec.BooleanValue DISPLAY_FE;
    private static final ForgeConfigSpec.BooleanValue DISABLE_FE_INPUT;
    private static final ForgeConfigSpec.BooleanValue DISABLE_FE_OUTPUT;
    public static final ForgeConfigSpec SPEC;

    static
    {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("energy");
        FORGE_RATIO = builder.comment("Galacticraft energy per Forge Energy unit before conversion loss")
            .defineInRange("forgeEnergyRatio", 1.6, 0.001, 100.0);
        CONVERSION_LOSS_FACTOR = builder.comment("Percentage of energy retained when converting between units")
            .defineInRange("conversionPercentage", 100, 5, 100);
        DISPLAY_FE = builder.define("displayForgeEnergy", false);
        DISABLE_FE_INPUT = builder.define("disableForgeEnergyInput", false);
        DISABLE_FE_OUTPUT = builder.define("disableForgeEnergyOutput", false);
        builder.pop();
        SPEC = builder.build();
    }

    public static void loadConfig(ModConfigEvent event)
    {
        if (event.getConfig().getSpec() != SPEC)
        {
            return;
        }

        setConfigOverride(16F, FORGE_RATIO.get().floatValue(), 16F / 2.44F,
            16F / 24.4F, CONVERSION_LOSS_FACTOR.get());
        displayEnergyUnitsRF = DISPLAY_FE.get();
        disableFEInput = DISABLE_FE_INPUT.get();
        disableFEOutput = DISABLE_FE_OUTPUT.get();
    }

    public static boolean isIndustrialCraft2Loaded()
    {
        return CompatibilityManager.isIc2Loaded();
    }

    public static boolean isBuildcraftLoaded()
    {
        return CompatibilityManager.isBCraftEnergyLoaded();
    }

    public static boolean isMekanismLoaded()
    {
        return CompatibilityManager.isMekanismLoaded();
    }

    private static void updateRatios()
    {
        // Sense checks to avoid crazy large inverse ratios or ratios
        if (EnergyConfigHandler.IC2_RATIO < 0.01F)
        {
            EnergyConfigHandler.IC2_RATIO = 0.01F;
        }
        if (EnergyConfigHandler.RF_RATIO < 0.001F)
        {
            EnergyConfigHandler.RF_RATIO = 0.001F;
        }
        if (EnergyConfigHandler.BC3_RATIO < 0.01F)
        {
            EnergyConfigHandler.BC3_RATIO = 0.01F;
        }
        if (EnergyConfigHandler.MEKANISM_RATIO < 0.001F)
        {
            EnergyConfigHandler.MEKANISM_RATIO = 0.001F;
        }
        if (EnergyConfigHandler.IC2_RATIO > 1000F)
        {
            EnergyConfigHandler.IC2_RATIO = 1000F;
        }
        if (EnergyConfigHandler.RF_RATIO > 100F)
        {
            EnergyConfigHandler.RF_RATIO = 100F;
        }
        if (EnergyConfigHandler.BC3_RATIO > 1000F)
        {
            EnergyConfigHandler.BC3_RATIO = 1000F;
        }
        if (EnergyConfigHandler.MEKANISM_RATIO > 100F)
        {
            EnergyConfigHandler.MEKANISM_RATIO = 100F;
        }

        float factor = conversionLossFactor / 100F;
        TO_BC_RATIO = factor / EnergyConfigHandler.BC3_RATIO * BC8_MICROJOULE_RATIO;
        TO_RF_RATIO = factor / EnergyConfigHandler.RF_RATIO;
        TO_IC2_RATIO = factor / EnergyConfigHandler.IC2_RATIO;
        TO_MEKANISM_RATIO = factor / EnergyConfigHandler.MEKANISM_RATIO;
        TO_BC_RATIOdisp = 1 / EnergyConfigHandler.BC3_RATIO;
        TO_RF_RATIOdisp = 1 / EnergyConfigHandler.RF_RATIO;
        TO_IC2_RATIOdisp = 1 / EnergyConfigHandler.IC2_RATIO;
        TO_MEKANISM_RATIOdisp = 1 / EnergyConfigHandler.MEKANISM_RATIO;
        EnergyConfigHandler.BC3_RATIO *= factor;
        BC8_INTERNAL_RATIO = BC3_RATIO / BC8_MICROJOULE_RATIO;
        EnergyConfigHandler.RF_RATIO *= factor;
        EnergyConfigHandler.IC2_RATIO *= factor;
        EnergyConfigHandler.MEKANISM_RATIO *= factor;
    }

    public static void serverConfigOverride(ArrayList<Object> returnList)
    {
        float factor = conversionLossFactor / 100F;
        returnList.add(EnergyConfigHandler.BC3_RATIO / factor);
        returnList.add(EnergyConfigHandler.RF_RATIO / factor);
        returnList.add(EnergyConfigHandler.IC2_RATIO / factor);
        returnList.add(EnergyConfigHandler.MEKANISM_RATIO / factor);
        returnList.add(EnergyConfigHandler.conversionLossFactor);
    }

    public static void setConfigOverride(float sBC3, float sRF, float sIC2, float sMEK, int sLossRatio)
    {
        EnergyConfigHandler.BC3_RATIO = sBC3;
        EnergyConfigHandler.RF_RATIO = sRF;
        EnergyConfigHandler.IC2_RATIO = sIC2;
        EnergyConfigHandler.MEKANISM_RATIO = sMEK;
        EnergyConfigHandler.conversionLossFactor = Math.clamp(sLossRatio, 5, 100);
        updateRatios();
    }
}
