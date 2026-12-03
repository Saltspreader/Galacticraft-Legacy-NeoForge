/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.dimension;

import micdoodle8.mods.galacticraft.core.util.GCItemData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.NbtOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.recipe.SchematicRegistry;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.wrappers.FlagData;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;

public class SpaceRace
{

    public static final String DEFAULT_NAME = "gui.space_race.unnamed";
    private static int lastSpaceRaceID = 0;
    private int spaceRaceID;
    private List<String> playerNames = Lists.newArrayList();
    public String teamName;
    private FlagData flagData;
    private Vector3 teamColor;
    private int ticksSpent;
    private Map<CelestialBody, Integer> celestialBodyStatusList = new HashMap<>(4, 1F);
    private Map<String, List<ItemStack>> schematicsToUnlock = new HashMap<>(4, 1F);

    public SpaceRace()
    {
    }

    public SpaceRace(List<String> playerNames, String teamName, FlagData flagData, Vector3 teamColor)
    {
        this.playerNames = playerNames;
        this.teamName = teamName;
        this.ticksSpent = 0;
        this.flagData = flagData;
        this.teamColor = teamColor;
        this.spaceRaceID = ++SpaceRace.lastSpaceRaceID;
    }

    public void loadFromNBT(CompoundTag nbt, HolderLookup.Provider registries)
    {
        this.teamName = nbt.getStringOr("TeamName", "");
        if (ConfigManagerCore.enableDebug)
        {
            GalacticraftCore.logger.info("Loading spacerace data for team " + this.teamName);
        }
        this.spaceRaceID = nbt.getIntOr("SpaceRaceID", 0);
        this.ticksSpent = (int) nbt.getLongOr("TicksSpent", 0L); // Deal with legacy
                                                           // error
        this.flagData = FlagData.readFlagData(nbt);
        this.teamColor = new Vector3(nbt.getDoubleOr("teamColorR", 0.0D), nbt.getDoubleOr("teamColorG", 0.0D), nbt.getDoubleOr("teamColorB", 0.0D));

        ListTag tagList = nbt.getListOrEmpty("PlayerList");
        for (int i = 0; i < tagList.size(); i++)
        {
            CompoundTag tagAt = tagList.getCompoundOrEmpty(i);
            this.playerNames.add(tagAt.getStringOr("PlayerName", ""));
        }

        tagList = nbt.getListOrEmpty("CelestialBodyList");
        for (int i = 0; i < tagList.size(); i++)
        {
            CompoundTag tagAt = tagList.getCompoundOrEmpty(i);

            CelestialBody body = GalaxyRegistry.getPlanetOrMoonFromTranslationkey(tagAt.getStringOr("CelestialBodyName", ""));

            if (body != null)
            {
                this.celestialBodyStatusList.put(body, tagAt.getIntOr("TimeTaken", 0));
            }
        }

        tagList = nbt.getListOrEmpty("SchList");
        for (int i = 0; i < tagList.size(); i++)
        {
            CompoundTag tagAt = tagList.getCompoundOrEmpty(i);
            String name = tagAt.getStringOr("Mem", "");
            if (name != null && this.playerNames.contains(name))
            {
                final ListTag itemList = tagAt.getListOrEmpty("Sch");
                for (int j = 0; j < itemList.size(); ++j)
                {
                    GCItemData.readSavedStack(itemList.getCompoundOrEmpty(j), registries, 1343)
                        .resultOrPartial(error -> GalacticraftCore.logger.warn("Could not load schematic for " + name + ": " + error))
                        .filter(stack -> !stack.isEmpty()).ifPresent(stack -> addNewSchematic(name, stack));
                }
            }
        }

        if (ConfigManagerCore.enableDebug)
        {
            GalacticraftCore.logger.info("Loaded spacerace team data OK.");
        }
    }

    public void saveToNBT(CompoundTag nbt, HolderLookup.Provider registries)
    {
        if (ConfigManagerCore.enableDebug)
        {
            GalacticraftCore.logger.info("Saving spacerace data for team " + this.teamName);
        }
        nbt.putString("TeamName", this.teamName);
        nbt.putInt("SpaceRaceID", this.spaceRaceID);
        nbt.putLong("TicksSpent", this.ticksSpent);
        this.flagData.saveFlagData(nbt);
        nbt.putDouble("teamColorR", this.teamColor.x);
        nbt.putDouble("teamColorG", this.teamColor.y);
        nbt.putDouble("teamColorB", this.teamColor.z);

        ListTag tagList = new ListTag();
        for (String player : this.playerNames)
        {
            CompoundTag tagComp = new CompoundTag();
            tagComp.putString("PlayerName", player);
            tagList.add(tagComp);
        }

        nbt.put("PlayerList", tagList);

        tagList = new ListTag();
        for (Entry<CelestialBody, Integer> celestialBody : this.celestialBodyStatusList.entrySet())
        {
            CompoundTag tagComp = new CompoundTag();
            tagComp.putString("CelestialBodyName", celestialBody.getKey().getTranslationKey());
            tagComp.putInt("TimeTaken", celestialBody.getValue());
            tagList.add(tagComp);
        }
        nbt.put("CelestialBodyList", tagList);

        tagList = new ListTag();
        for (Entry<String, List<ItemStack>> schematic : this.schematicsToUnlock.entrySet())
        {
            if (this.playerNames.contains(schematic.getKey()))
            {
                CompoundTag tagComp = new CompoundTag();
                tagComp.putString("Mem", schematic.getKey());
                final ListTag itemList = new ListTag();
                for (ItemStack stack : schematic.getValue())
                {
                    ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
                        .resultOrPartial(error -> GalacticraftCore.logger.warn("Could not save schematic for " + schematic.getKey() + ": " + error))
                        .ifPresent(itemList::add);
                }
                tagComp.put("Sch", itemList);
                tagList.add(tagComp);
            }
        }
        nbt.put("SchList", tagList);

        if (ConfigManagerCore.enableDebug)
        {
            GalacticraftCore.logger.info("Saved spacerace team data OK.");
        }
    }

    public void tick()
    {
        this.ticksSpent++;
    }

    public String getTeamName()
    {
        String ret = this.teamName;
        if (SpaceRace.DEFAULT_NAME.equals(ret))
        {
            ret = GCCoreUtil.translate(SpaceRace.DEFAULT_NAME);
        }
        return ret;
    }

    public List<String> getPlayerNames()
    {
        return this.playerNames;
    }

    public FlagData getFlagData()
    {
        return this.flagData;
    }

    public void setFlagData(FlagData flagData)
    {
        this.flagData = flagData;
    }

    public Vector3 getTeamColor()
    {
        return this.teamColor;
    }

    public void setTeamColor(Vector3 teamColor)
    {
        this.teamColor = teamColor;
    }

    public void setTeamName(String teamName)
    {
        this.teamName = teamName;
    }

    public void setPlayerNames(List<String> playerNames)
    {
        this.playerNames = playerNames;
    }

    public void setSpaceRaceID(int raceID)
    {
        this.spaceRaceID = raceID;
    }

    public int getSpaceRaceID()
    {
        return this.spaceRaceID;
    }

    public Map<CelestialBody, Integer> getCelestialBodyStatusList()
    {
        return ImmutableMap.copyOf(this.celestialBodyStatusList);
    }

    public void setCelestialBodyReached(CelestialBody body)
    {
        this.celestialBodyStatusList.put(body, this.ticksSpent);
    }

    public int getTicksSpent()
    {
        return this.ticksSpent;
    }

    @Override
    public int hashCode()
    {
        return this.spaceRaceID;
    }

    @Override
    public boolean equals(Object other)
    {
        if (other instanceof SpaceRace)
        {
            return ((SpaceRace) other).getSpaceRaceID() == this.getSpaceRaceID();
        }

        return false;
    }

    /*
     * Used to store schematics which need to be unlocked for offline players
     */
    public void addNewSchematic(String member, ItemStack stack)
    {
        List<ItemStack> list;
        list = this.schematicsToUnlock.get(member);
        if (list == null)
        {
            list = new ArrayList<>(1);
            this.schematicsToUnlock.put(member, list);
        }
        list.add(stack);
    }

    /*
     * Used to give a stored schematic to a team player on next login
     */
    public void updatePlayerSchematics(ServerPlayer player)
    {
        List<ItemStack> list = this.schematicsToUnlock.get(PlayerUtil.getName(player));
        if (list != null)
        {
            for (ItemStack stack : list)
            {
                SchematicRegistry.unlockNewPage(player, stack);
            }
            this.schematicsToUnlock.remove(PlayerUtil.getName(player));
        }
    }
}
