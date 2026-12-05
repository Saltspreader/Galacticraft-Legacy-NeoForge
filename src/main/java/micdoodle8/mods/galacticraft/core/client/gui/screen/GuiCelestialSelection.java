/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client.gui.screen;

import net.neoforged.neoforge.common.NeoForge;

import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import micdoodle8.mods.galacticraft.api.GalacticraftRegistry;
import micdoodle8.mods.galacticraft.api.event.client.CelestialBodyRenderEvent;
import micdoodle8.mods.galacticraft.api.galaxies.CelestialBody;
import micdoodle8.mods.galacticraft.api.galaxies.GalaxyRegistry;
import micdoodle8.mods.galacticraft.api.galaxies.IChildBody;
import micdoodle8.mods.galacticraft.api.galaxies.Moon;
import micdoodle8.mods.galacticraft.api.galaxies.Planet;
import micdoodle8.mods.galacticraft.api.galaxies.Satellite;
import micdoodle8.mods.galacticraft.api.galaxies.SolarSystem;
import micdoodle8.mods.galacticraft.api.galaxies.Star;
import micdoodle8.mods.galacticraft.api.recipe.SpaceStationRecipe;
import micdoodle8.mods.galacticraft.api.world.SpaceStationType;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.network.PacketSimple.EnumSimplePacket;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;
import micdoodle8.mods.galacticraft.core.util.PlayerUtil;
import micdoodle8.mods.galacticraft.core.util.WorldUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CameraType;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

public class GuiCelestialSelection extends Screen
{

    protected enum EnumView
    {
        PREVIEW, PROFILE
    }

    protected enum EnumSelection
    {
        UNSELECTED, SELECTED, ZOOMED
    }

    protected static final int MAX_SPACE_STATION_NAME_LENGTH = 32;
    private static final float ZOOM_DELAY_TICKS = 20F;
    private static final float ZOOM_DURATION_TICKS = 40F;
    private static final float PAN_DELAY_TICKS = 18F;
    private static final float PAN_DURATION_TICKS = 7.5F;

    protected float zoom = 0.0F;
    protected float planetZoom = 0.0F;
    protected boolean doneZooming = false;
    protected float preSelectZoom = 0.0F;
    protected Vector2f preSelectPosition = new Vector2f();
    private float zoomStart;
    private final Vector2f zoomStartPosition = new Vector2f();
    private CelestialBody zoomStartBody;
    protected static Identifier guiMain0 = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialselection.png");
    protected static Identifier guiMain1 = Identifier.fromNamespaceAndPath(Constants.ASSET_PREFIX, "textures/gui/celestialselection1.png");
    protected float ticksSinceSelectionF = 0;
    protected float ticksSinceUnselectionF = -1;
    protected float ticksSinceMenuOpenF = 0;
    protected float ticksTotalF = 0;
    @Deprecated
    protected int ticksSinceSelection = (int) ticksSinceSelectionF;
    @Deprecated
    protected int ticksSinceUnselection = (int) ticksSinceUnselectionF;
    @Deprecated
    protected int ticksSinceMenuOpen = (int) ticksSinceMenuOpenF;
    @Deprecated
    protected int ticksTotal = (int) ticksTotalF;
    protected int animateGrandchildren = 0;
    protected Vector2f position = new Vector2f(0, 0);
    protected Map<CelestialBody, Vector3f> planetPosMap = Maps.newHashMap();
    @Deprecated
    protected Map<CelestialBody, Integer> celestialBodyTicks = Maps.newHashMap();
    protected CelestialBody selectedBody;
    protected CelestialBody lastSelectedBody;
    protected static int BORDER_SIZE = 0;
    protected static int BORDER_EDGE_SIZE = 0;
    protected int canCreateOffset = 24;
    protected EnumView viewState = EnumView.PREVIEW;
    protected EnumSelection selectionState = EnumSelection.UNSELECTED;
    protected int zoomTooltipPos = 0;
    protected Object selectedParent = GalacticraftCore.solarSystemSol;
    protected final boolean mapMode;
    public List<CelestialBody> possibleBodies;

    // Each home planet has a map of owner's names linked with their station
    // data:
    public Map<Integer, Map<String, StationDataGUI>> spaceStationMap = Maps.newHashMap();

    protected String selectedStationOwner = "";
    protected int spaceStationListOffset = 0;
    protected boolean renamingSpaceStation;
    private EditBox stationNameInput;
    protected Vector2f translation = new Vector2f(0.0F, 0.0F);
    protected boolean mouseDragging = false;
    public boolean canCreateStations = false;
    protected List<CelestialBody> bodiesToRender = Lists.newArrayList();

    // String colours
    protected static final int WHITE = ColorUtil.to32BitColor(255, 255, 255, 255);
    protected static final int GREY5 = ColorUtil.to32BitColor(255, 150, 150, 150);
    protected static final int GREY4 = ColorUtil.to32BitColor(255, 140, 140, 140);
    protected static final int GREY3 = ColorUtil.to32BitColor(255, 120, 120, 120);
    protected static final int GREY2 = ColorUtil.to32BitColor(255, 100, 100, 100);
    protected static final int GREY1 = ColorUtil.to32BitColor(255, 80, 80, 80);
    protected static final int GREY0 = ColorUtil.to32BitColor(255, 40, 40, 40);
    protected static final int GREEN = ColorUtil.to32BitColor(255, 0, 255, 0);
    protected static final int RED = ColorUtil.to32BitColor(255, 255, 0, 0);
    protected static final int RED3 = ColorUtil.to32BitColor(255, 255, 100, 100);
    protected static final int CYAN = ColorUtil.to32BitColor(255, 150, 200, 255);

    public GuiCelestialSelection(boolean mapMode, List<CelestialBody> possibleBodies, boolean canCreateStations)
    {
        super(Component.translatable("keybind.map.name"));
        this.mapMode = mapMode;
        this.possibleBodies = possibleBodies;
        this.canCreateStations = canCreateStations;
    }

    @Override
    protected void init()
    {
        GuiCelestialSelection.BORDER_SIZE = this.width / 65;
        GuiCelestialSelection.BORDER_EDGE_SIZE = GuiCelestialSelection.BORDER_SIZE / 4;

        this.stationNameInput = this.addRenderableWidget(new EditBox(this.font, this.width / 2 - 79,
            this.height / 2 - 19, 155, 13, this.stationNameInput, Component.translatable("gui.message.assign_name.name")));
        this.stationNameInput.setBordered(false);
        this.stationNameInput.setMaxLength(MAX_SPACE_STATION_NAME_LENGTH);
        this.stationNameInput.setVisible(this.renamingSpaceStation);
        if (this.renamingSpaceStation)
        {
            this.setFocused(this.stationNameInput);
        }

        this.bodiesToRender.clear();
        for (SolarSystem solarSystem : GalaxyRegistry.getRegisteredSolarSystems().values())
        {
            bodiesToRender.add(solarSystem.getMainStar());
        }
        bodiesToRender.addAll(GalaxyRegistry.getRegisteredPlanets().values());
        bodiesToRender.addAll(GalaxyRegistry.getRegisteredMoons().values());
        bodiesToRender.addAll(GalaxyRegistry.getRegisteredSatellites().values());
    }

    protected String getGrandparentName()
    {
        if (this.selectedParent instanceof Planet)
        {
            SolarSystem parentSolarSystem = ((Planet) this.selectedParent).getParentSolarSystem();

            if (parentSolarSystem != null)
            {
                return parentSolarSystem.getTranslatedName();
            }
        } else if (this.selectedParent instanceof IChildBody)
        {
            Planet parentPlanet = ((IChildBody) this.selectedParent).getParentPlanet();

            if (parentPlanet != null)
            {
                SolarSystem parentSolarSystem = parentPlanet.getParentSolarSystem();

                if (parentSolarSystem != null)
                {
                    return parentSolarSystem.getTranslatedName();
                }
            }
        } else if (this.selectedParent instanceof Star)
        {
            SolarSystem parentSolarSystem = ((Star) this.selectedParent).getParentSolarSystem();

            if (parentSolarSystem != null)
            {
                return parentSolarSystem.getTranslatedParentGalaxyName();
            }
        } else if (this.selectedParent instanceof SolarSystem)
        {
            return ((SolarSystem) this.selectedParent).getTranslatedParentGalaxyName();
        }

        return "Null";
    }

    protected int getSatelliteParentID(Satellite satellite)
    {
        return satellite.getParentPlanet().getDimensionID();
    }

    protected String getParentName()
    {
        if (this.selectedBody instanceof Planet)
        {
            SolarSystem parentSolarSystem = ((Planet) this.selectedBody).getParentSolarSystem();

            if (parentSolarSystem != null)
            {
                return parentSolarSystem.getTranslatedName();
            }
        } else if (this.selectedBody instanceof IChildBody)
        {
            Planet parentPlanet = ((IChildBody) this.selectedBody).getParentPlanet();

            if (parentPlanet != null)
            {
                return parentPlanet.getTranslatedName();
            }
        } else if (this.selectedBody instanceof Star)
        {
            SolarSystem parentSolarSystem = ((Star) this.selectedBody).getParentSolarSystem();

            if (parentSolarSystem != null)
            {
                return parentSolarSystem.getTranslatedName();
            }
        } else if (this.selectedParent != null)
        {
            if (this.selectedParent instanceof SolarSystem)
            {
                return ((SolarSystem) this.selectedParent).getTranslatedName();
            }
        }

        return "Null";
    }

    protected float getScale(CelestialBody celestialBody)
    {
        return 3.0F * celestialBody.getRelativeDistanceFromCenter().unScaledDistance * (celestialBody instanceof Planet ? 25.0F : 1.0F / 5.0F);
    }

    protected List<CelestialBody> getSiblings(CelestialBody celestialBody)
    {
        List<CelestialBody> bodyList = Lists.newArrayList();

        if (celestialBody instanceof Planet)
        {
            SolarSystem solarSystem = ((Planet) celestialBody).getParentSolarSystem();

            for (Planet planet : GalaxyRegistry.getRegisteredPlanets().values())
            {
                SolarSystem solarSystem1 = planet.getParentSolarSystem();

                if (solarSystem1 != null && solarSystem1.equals(solarSystem))
                {
                    bodyList.add(planet);
                }
            }
        } else if (celestialBody instanceof IChildBody)
        {
            Planet planet = ((IChildBody) celestialBody).getParentPlanet();

            for (Moon moon : GalaxyRegistry.getRegisteredMoons().values())
            {
                Planet planet1 = moon.getParentPlanet();

                if (planet1 != null && planet1.equals(planet))
                {
                    bodyList.add(moon);
                }
            }

            for (Satellite sat : GalaxyRegistry.getRegisteredSatellites().values())
            {
                Planet planet1 = sat.getParentPlanet();

                if (planet1 != null && planet1.equals(planet))
                {
                    bodyList.add(sat);
                }
            }
        }

        Collections.sort(bodyList);

        return bodyList;
    }

    protected List<CelestialBody> getChildren(Object object)
    {
        List<CelestialBody> bodyList = Lists.newArrayList();

        if (object instanceof Planet)
        {
            List<Moon> moons = GalaxyRegistry.getMoonsForPlanet((Planet) object);
            bodyList.addAll(moons);
        } else if (object instanceof SolarSystem)
        {
            List<Planet> planets = GalaxyRegistry.getPlanetsForSolarSystem((SolarSystem) object);
            bodyList.addAll(planets);
        }

        Collections.sort(bodyList);

        return bodyList;
    }

    protected float lerp(float min, float max, float val)
    {
        return min + val * (max - min);
    }

    protected Vector2f lerpVec2(Vector2f v0, Vector2f v1, float t)
    {
        return new Vector2f(v0.x + t * (v1.x - v0.x), v0.y + t * (v1.y - v0.y));
    }

    private void beginSelectionZoom(CelestialBody previousFocus)
    {
        this.zoomStart = this.zoom;
        this.zoomStartPosition.set(this.position);
        this.zoomStartBody = previousFocus;
        this.doneZooming = false;
    }

    private static float legacyApproachProgress(float ticks, float duration)
    {
        if (ticks >= duration)
        {
            return 1F;
        }
        if (ticks <= 0F)
        {
            return 0F;
        }

        // Legacy advanced from the current value each update. Sample that curve at whole ticks
        // and interpolate between samples so render frame rate does not change the animation.
        int wholeTicks = (int) ticks;
        float remaining = 1F;
        for (int tick = 1; tick <= wholeTicks; ++tick)
        {
            remaining *= 1F - tick / duration;
        }
        float nextTick = Math.min(wholeTicks + 1F, duration);
        float partial = (ticks - wholeTicks) / (nextTick - wholeTicks);
        return 1F - remaining * (1F - partial * nextTick / duration);
    }

    protected float getZoomAdvanced()
    {
        if (this.ticksTotalF < 30)
        {
            float scale = Math.max(0.0F, Math.min(this.ticksTotalF / 30.0F, 1.0F));
            return this.lerp(-0.75F, 0.0F, (float) Math.pow(scale, 0.5F));
        }

        if (this.selectedBody == null || this.selectionState != EnumSelection.ZOOMED)
        {
            if (!this.doneZooming)
            {
                float unselectScale = this.lerp(this.zoom, this.preSelectZoom, Math.max(0.0F, Math.min(this.ticksSinceUnselectionF / 100.0F, 1.0F)));

                if (unselectScale <= this.preSelectZoom + 0.05F)
                {
                    this.zoom = this.preSelectZoom;
                    this.ticksSinceUnselectionF = -1;
                    this.doneZooming = true;
                }

                return unselectScale;
            }

            return this.zoom;
        }

        if (!this.doneZooming)
        {
            float target = 12F + this.planetZoom;
            float progress = legacyApproachProgress(this.ticksSinceSelectionF - ZOOM_DELAY_TICKS, ZOOM_DURATION_TICKS);
            float scale = this.lerp(this.zoomStart, target, progress);
            this.doneZooming = Math.abs(target - scale) <= 0.05F;
            return this.doneZooming ? target : scale;
        }

        return 12 + this.planetZoom;
    }

    protected Vector2f getTranslationAdvanced(float partialTicks)
    {
        if (this.selectedBody == null)
        {
            if (this.ticksSinceUnselectionF > 0)
            {
                float f0 = Math.max(0.0F, Math.min(this.ticksSinceUnselectionF / 100.0F, 1.0F));
                if (f0 >= 0.999999F)
                {
                    this.ticksSinceUnselectionF = 0;
                }
                return this.lerpVec2(this.position, this.preSelectPosition, f0);
            }

            return new Vector2f(this.position.x + translation.x, this.position.y + translation.y);
        }

        if (!this.isZoomed())
        {
            if (this.selectedBody instanceof IChildBody)
            {
                Vector3f posVec = this.getCelestialBodyPosition(((IChildBody) this.selectedBody).getParentPlanet());
                return new Vector2f(posVec.x, posVec.y);
            }

            return new Vector2f(this.position.x + translation.x, this.position.y + translation.y);
        }

        Vector3f posVec = this.getCelestialBodyPosition(this.selectedBody);
        Vector2f destination = new Vector2f(posVec.x, posVec.y);
        float panTicks = this.ticksSinceSelectionF - PAN_DELAY_TICKS;
        if (panTicks >= PAN_DURATION_TICKS)
        {
            return destination;
        }
        if (this.zoomStartBody != null)
        {
            Vector3f previous = this.getCelestialBodyPosition(this.zoomStartBody);
            return this.lerpVec2(new Vector2f(previous.x, previous.y), destination, Math.clamp(panTicks / PAN_DURATION_TICKS, 0F, 1F));
        }
        return this.lerpVec2(this.zoomStartPosition, destination, legacyApproachProgress(panTicks, PAN_DURATION_TICKS));
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        int key = event.key();
        if (this.renamingSpaceStation)
        {
            if (key == InputConstants.KEY_ESCAPE)
            {
                this.closeStationRename();
            }
            else if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER)
            {
                this.applyStationRename();
            }
            else
            {
                this.stationNameInput.keyPressed(event);
            }
            return true;
        }
        if (key == InputConstants.KEY_ESCAPE)
        {
            if (this.selectedBody != null)
            {
                this.unselectCelestialBody();
                return true;
            }
            return this.mapMode && super.keyPressed(event);
        }
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER)
        {
            this.teleportToSelectedBody();
            return true;
        }
        return super.keyPressed(event);
    }

    private void openStationRename(StationDataGUI station)
    {
        this.renamingSpaceStation = true;
        this.stationNameInput.setValue(station.getStationName() == null ? "" : station.getStationName());
        this.stationNameInput.setVisible(true);
        this.setFocused(this.stationNameInput);
        this.stationNameInput.setHighlightPos(0);
    }

    private void closeStationRename()
    {
        this.renamingSpaceStation = false;
        this.stationNameInput.setVisible(false);
        this.setFocused(null);
    }

    private void applyStationRename()
    {
        if (this.selectedBody instanceof Satellite satellite)
        {
            StationDataGUI station = this.findStation(satellite, this.selectedStationOwner);
            String name = this.stationNameInput.getValue().strip();
            if (this.minecraft.level != null && station != null && station.getStationDimensionID() != null && !name.isEmpty())
            {
                station.setStationName(name);
                GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_RENAME_SPACE_STATION,
                    GCCoreUtil.getDimensionID(this.minecraft.level), new Object[]{name, station.getStationDimensionID()}));
                this.closeStationRename();
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc()
    {
        return this.mapMode;
    }

    protected boolean canCreateSpaceStation(CelestialBody atBody)
    {
        if (this.mapMode || ConfigManagerCore.disableSpaceStationCreation || !this.canCreateStations)
        {
            return false;
        }

        if (!atBody.isReachable() || (this.possibleBodies != null && !this.possibleBodies.contains(atBody)))
        {
            // If parent body is unreachable, the satellite is also unreachable
            return false;
        }

        boolean foundRecipe = false;
        for (SpaceStationType type : GalacticraftRegistry.getSpaceStationData())
        {
            if (type.getWorldToOrbitID() == atBody.getDimensionID())
            {
                foundRecipe = true;
            }
        }

        if (!foundRecipe)
        {
            return false;
        }

        if (!ClientProxyCore.clientSpaceStationID.containsKey(atBody.getDimensionID()))
        {
            return true;
        }

        int resultID = ClientProxyCore.clientSpaceStationID.get(atBody.getDimensionID());

        return !(resultID != 0 && resultID != -1);
    }

    protected void unselectCelestialBody()
    {
        this.selectionState = EnumSelection.UNSELECTED;
        this.ticksSinceUnselectionF = 0;
        this.lastSelectedBody = this.selectedBody;
        this.selectedBody = null;
        this.doneZooming = false;
        this.selectedStationOwner = "";
        this.animateGrandchildren = 0;
    }

    @Override
    public void tick()
    {
        super.tick();

        if (!this.renamingSpaceStation && (this.selectedBody == null || !this.isZoomed()))
        {
            if (Minecraft.getInstance().options.keyLeft.isDown())
            {
                translation.x += -2.0F;
                translation.y += -2.0F;
            }

            if (Minecraft.getInstance().options.keyRight.isDown())
            {
                translation.x += 2.0F;
                translation.y += 2.0F;
            }

            if (Minecraft.getInstance().options.keyUp.isDown())
            {
                translation.x += 2.0F;
                translation.y += -2.0F;
            }

            if (Minecraft.getInstance().options.keyDown.isDown())
            {
                translation.x += -2.0F;
                translation.y += 2.0F;
            }
        }
    }

    private Map<String, StationDataGUI> stationsFor(Satellite satellite)
    {
        if (this.spaceStationMap == null)
        {
            return Map.of();
        }
        return this.spaceStationMap.getOrDefault(this.getSatelliteParentID(satellite), Map.of());
    }

    private StationDataGUI findStation(Satellite satellite, String owner)
    {
        for (Map.Entry<String, StationDataGUI> entry : this.stationsFor(satellite).entrySet())
        {
            if (entry.getKey().equalsIgnoreCase(owner))
            {
                return entry.getValue();
            }
        }
        return null;
    }

    protected void teleportToSelectedBody()
    {
        if (this.selectedBody != null)
        {
            if (this.selectedBody.isReachable() && this.possibleBodies != null && this.possibleBodies.contains(this.selectedBody))
            {
                try
                {
                    int dimensionID;

                    if (this.selectedBody instanceof Satellite)
                    {
                        if (this.spaceStationMap == null)
                        {
                            GalacticraftCore.logger.error("Please report as a BUG: spaceStationIDs was null.");
                            return;
                        }
                        Satellite selectedSatellite = (Satellite) this.selectedBody;
                        StationDataGUI station = this.findStation(selectedSatellite, this.selectedStationOwner);
                        Integer mapping = station == null ? null : station.getStationDimensionID();
                        // No need to check lowercase as selectedStationOwner is
                        // taken from keys.
                        if (mapping == null)
                        {
                            GalacticraftCore.logger.error("Problem matching player name in space station check: " + this.selectedStationOwner);
                            return;
                        }
                        dimensionID = mapping;
                        this.minecraft.options.setCameraType(CameraType.FIRST_PERSON);
                    } else
                    {
                        dimensionID = this.selectedBody.getDimensionID();
                    }
                    if (this.minecraft.level == null)
                    {
                        return;
                    }
                    GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_TELEPORT_ENTITY,
                        GCCoreUtil.getDimensionID(this.minecraft.level), new Object[]{dimensionID}));

                    if (dimensionID == 666)
                    {
                        this.minecraft.gui.setScreen(new CFPage());
                    } else
                    {
                        this.minecraft.gui.setScreen(new GuiTeleporting(dimensionID));
                    }

                } catch (Exception e)
                {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
    {
        if (!this.mouseDragging || event.button() != InputConstants.MOUSE_BUTTON_LEFT)
        {
            return super.mouseDragged(event, dragX, dragY);
        }
        float multiplier = -Math.abs(this.zoom);
        if (this.zoom == -1F)
        {
            multiplier = -1.5F;
        }
        else if (this.zoom >= 0.15F)
        {
            multiplier = -0.15F;
        }
        else if (this.zoom >= -0.25F)
        {
            multiplier = -0.2F;
        }
        float scale = multiplier * (ConfigManagerCore.invertMapMouseScroll ? -1F : 1F)
            * ConfigManagerCore.mapMouseScrollSensitivity * 0.2F;
        this.translation.x += (float) ((dragX - dragY) * scale);
        this.translation.y += (float) ((dragY + dragX) * scale);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        this.mouseDragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if (super.mouseClicked(event, doubleClick))
        {
            return true;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT)
        {
            return this.renamingSpaceStation;
        }

        if (this.renamingSpaceStation)
        {
            double x = event.x() - this.width / 2;
            double y = event.y() - this.height / 2;
            if (y >= 21 && y < 33)
            {
                if (x >= -73 && x < -1)
                {
                    this.applyStationRename();
                }
                else if (x >= 0 && x < 72)
                {
                    this.closeStationRename();
                }
            }
            return true;
        }

        CelestialBody previousBody = this.selectedBody;
        EnumSelection previousSelection = this.selectionState;
        boolean centeredOnPrevious = this.isZoomed() && this.ticksSinceSelectionF >= PAN_DELAY_TICKS + PAN_DURATION_TICKS;
        this.clickMap((int) event.x(), (int) event.y());
        if (this.isZoomed() && (this.selectedBody != previousBody || previousSelection != EnumSelection.ZOOMED))
        {
            this.beginSelectionZoom(centeredOnPrevious ? previousBody : null);
        }
        if (this.selectedBody != previousBody && this.selectedBody instanceof Satellite satellite
            && this.stationsFor(satellite).size() == 1)
        {
            this.selectedStationOwner = this.stationsFor(satellite).keySet().iterator().next();
        }
        return true;
    }

    private void clickMap(int x, int y)
    {
        boolean clickHandled = false;

        final int LHS = GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE;
        final int RHS = width - LHS;
        final int TOP = LHS;

        if (this.selectedBody != null && x > LHS && x < LHS + 88 && y > TOP && y < TOP + 13)
        {
            this.unselectCelestialBody();
            return;
        }

        if (!this.mapMode)
        {
            if (x >= RHS - 95 && x < RHS && y > TOP + 181 + canCreateOffset && y < TOP + 182 + 12 + canCreateOffset)
            {
                if (this.selectedBody != null)
                {
                    SpaceStationRecipe recipe = WorldUtil.getSpaceStationRecipe(this.selectedBody.getDimensionID());
                    if (recipe != null && this.canCreateSpaceStation(this.selectedBody))
                    {
                        if (recipe.matches(this.minecraft.player, false) || this.minecraft.player.isCreative())
                        {
                            GalacticraftCore.packetPipeline.sendToServer(new PacketSimple(EnumSimplePacket.S_BIND_SPACE_STATION_ID, GCCoreUtil.getDimensionID(this.minecraft.level), new Object[] {this.selectedBody.getDimensionID()}));
                            // Zoom in on Overworld to show the new SpaceStation
                            // if not already zoomed
                            if (!this.isZoomed())
                            {
                                this.selectionState = EnumSelection.ZOOMED;
                                this.ticksSinceSelectionF = 0;
                            }
                            return;
                        }

                        clickHandled = true;
                    }
                }
            }
        }

        if (this.mapMode)
        {
            if (x > RHS - 88 && x < RHS && y > TOP && y < TOP + 13)
            {
                this.minecraft.gui.setScreen(null);
                clickHandled = true;
            }
        }

        if (this.selectedBody != null && !this.mapMode)
        {
            if (x > RHS - 88 && x < RHS && y > TOP && y < TOP + 13)
            {
                if (!(this.selectedBody instanceof Satellite) || !this.selectedStationOwner.equals(""))
                {
                    this.teleportToSelectedBody();
                }

                clickHandled = true;
            }
        }

        if (this.selectedBody instanceof Satellite)
        {
            if (x >= width / 2 - 47 && x <= width / 2 - 47 + 94 && y >= TOP && y <= TOP + 11)
            {
                if (this.selectedStationOwner.length() != 0 && this.selectedStationOwner.equalsIgnoreCase(PlayerUtil.getName(this.minecraft.player)))
                {
                    StationDataGUI station = this.findStation((Satellite) this.selectedBody, this.selectedStationOwner);
                    if (station != null)
                    {
                        this.openStationRename(station);
                        return;
                    }
                }
            }

            Satellite selectedSatellite = (Satellite) this.selectedBody;
            int stationListSize = this.stationsFor(selectedSatellite).size();
            int max = Math.min((this.height / 2) / 14, stationListSize);

            int xPos;
            int yPos;

            // Up button
            xPos = RHS - 85;
            yPos = TOP + 45;

            if (x >= xPos && x <= xPos + 61 && y >= yPos && y <= yPos + 4)
            {
                if (this.spaceStationListOffset > 0)
                {
                    this.spaceStationListOffset--;
                }
                clickHandled = true;
            }

            // Down button
            xPos = RHS - 85;
            yPos = TOP + 49 + max * 14;

            if (x >= xPos && x <= xPos + 61 && y >= yPos && y <= yPos + 4)
            {
                if (max + spaceStationListOffset < stationListSize)
                {
                    this.spaceStationListOffset++;
                }
                clickHandled = true;
            }

            Iterator<Map.Entry<String, StationDataGUI>> it = this.stationsFor(selectedSatellite).entrySet().iterator();
            int i = 0;
            int j = 0;
            while (it.hasNext() && i < max)
            {
                Map.Entry<String, StationDataGUI> e = it.next();
                if (j >= this.spaceStationListOffset)
                {
                    int xOffset = 0;

                    if (e.getKey().equalsIgnoreCase(this.selectedStationOwner))
                    {
                        xOffset -= 5;
                    }

                    xPos = RHS - 95 + xOffset;
                    yPos = TOP + 50 + i * 14;

                    if (x >= xPos && x <= xPos + 93 && y >= yPos && y <= yPos + 12)
                    {
                        this.selectedStationOwner = e.getKey();
                        clickHandled = true;
                    }
                    i++;
                }
                j++;
            }
        }

        int xPos = LHS + 2;
        int yPos = TOP + 10;

        boolean planetZoomedMoon = this.isZoomed() && this.selectedParent instanceof Planet;

        // Top yellow button e.g. Sol
        if (x >= xPos && x <= xPos + 93 && y >= yPos && y <= yPos + 12 && this.selectedParent instanceof CelestialBody)
        {
            if (this.selectedBody == null)
            {
                this.preSelectZoom = this.zoom;
                this.preSelectPosition = new Vector2f(this.position);
            }

            EnumSelection selectionCountOld = this.selectionState;

            if (this.isSelected())
            {
                this.unselectCelestialBody();
            }

            if (selectionCountOld == EnumSelection.ZOOMED)
            {
                this.selectionState = EnumSelection.SELECTED;
            }

            this.selectedBody = (CelestialBody) this.selectedParent;
            this.ticksSinceSelectionF = 0;
            this.selectionState = EnumSelection.values()[this.selectionState.ordinal() + 1];
            if (this.isZoomed() && !planetZoomedMoon)
            {
                this.ticksSinceMenuOpenF = 0;
            }
            clickHandled = true;
        }

        yPos += 22;

        // First blue button - normally the Selected Body (but it's the parent
        // planet if this is a moon)
        if (x >= xPos && x <= xPos + 93 && y >= yPos && y <= yPos + 12)
        {
            if (planetZoomedMoon)
            {
                if (this.selectedBody == null)
                {
                    this.preSelectZoom = this.zoom;
                    this.preSelectPosition = new Vector2f(this.position);
                }

                EnumSelection selectionCountOld = this.selectionState;
                if (this.isSelected())
                {
                    this.unselectCelestialBody();
                }
                if (selectionCountOld == EnumSelection.ZOOMED)
                {
                    this.selectionState = EnumSelection.SELECTED;
                }

                this.selectedBody = (CelestialBody) this.selectedParent;
                this.ticksSinceSelectionF = 0;
                this.selectionState = EnumSelection.values()[this.selectionState.ordinal() + 1];
            }
            clickHandled = true;
        }

        if (!clickHandled)
        {
            List<CelestialBody> children = this.getChildren(this.isZoomed() && !(this.selectedParent instanceof Planet) ? this.selectedBody : this.selectedParent);

            yPos = TOP + 50;
            for (CelestialBody child : children)
            {
                clickHandled = this.testClicked(child, child.equals(this.selectedBody) ? 5 : 0, yPos, x, y, false);
                yPos += 14;

                if (!clickHandled && !this.isZoomed() && child.equals(this.selectedBody))
                {
                    List<CelestialBody> grandchildren = this.getChildren(child);
                    int gOffset = 0;
                    for (CelestialBody grandchild : grandchildren)
                    {
                        if (gOffset + 14 > this.animateGrandchildren)
                        {
                            break;
                        }
                        clickHandled = this.testClicked(grandchild, 10, yPos, x, y, true);
                        yPos += 14;
                        gOffset += 14;
                        if (clickHandled)
                            break;
                    }
                    yPos += this.animateGrandchildren - gOffset;
                }

                if (clickHandled)
                    break;
            }
        }

        if (!clickHandled)
        {
            for (Map.Entry<CelestialBody, Vector3f> e : this.planetPosMap.entrySet())
            {
                CelestialBody bodyClicked = e.getKey();
                if (this.selectedBody == null && bodyClicked instanceof IChildBody)
                {
                    continue;
                }

                float iconSize = e.getValue().z; // Z value holds size on-screen

                if (x >= e.getValue().x - iconSize && x <= e.getValue().x + iconSize && y >= e.getValue().y - iconSize && y <= e.getValue().y + iconSize)
                {
                    if (this.selectedBody != bodyClicked || !this.isZoomed())
                    {
                        if (this.selectedBody == null)
                        {
                            this.preSelectZoom = this.zoom;
                            this.preSelectPosition.set(this.position);
                        }
                        if (this.isSelected() && this.selectedBody != bodyClicked)
                        {

                            if (!(this.selectedBody instanceof IChildBody) || ((IChildBody) this.selectedBody).getParentPlanet() != bodyClicked)
                            {
                                this.unselectCelestialBody();
                            } else if (this.isZoomed())
                            {
                                this.selectionState = EnumSelection.SELECTED;
                            }
                        }

                        if (bodyClicked != this.selectedBody)
                        {
                            this.lastSelectedBody = this.selectedBody;
                            this.animateGrandchildren = 0;
                            if (!(this.selectedBody instanceof IChildBody) || ((IChildBody) this.selectedBody).getParentPlanet() != bodyClicked)
                            {
                                // Only unzoom if the new selected body is not
                                // the child of the previously selected body
                                this.selectionState = EnumSelection.UNSELECTED;
                            }
                        } else
                        {
                            this.doneZooming = false;
                            this.planetZoom = 0.0F;
                        }

                        this.selectedBody = bodyClicked;
                        this.ticksSinceSelectionF = 0;
                        this.selectionState = EnumSelection.values()[this.selectionState.ordinal() + 1];

                        if (bodyClicked instanceof IChildBody)
                        {
                            this.selectionState = EnumSelection.ZOOMED;
                        }

                        if (this.isZoomed())
                        {
                            this.ticksSinceMenuOpenF = 0;
                        }

                        clickHandled = true;
                        break;
                    }
                }
            }
        }

        if (!clickHandled)
        {
            if (this.selectedBody != null)
            {
                this.unselectCelestialBody();
                this.planetZoom = 0.0F;
            }

            mouseDragging = true;
        }

        Object selectedParent = this.selectedParent;

        if (this.selectedBody instanceof IChildBody)
        {
            selectedParent = ((IChildBody) this.selectedBody).getParentPlanet();
        } else if (this.selectedBody instanceof Planet)
        {
            selectedParent = ((Planet) this.selectedBody).getParentSolarSystem();
        } else if (this.selectedBody == null)
        {
            selectedParent = GalacticraftCore.solarSystemSol;
        }

        if (this.selectedParent != selectedParent)
        {
            this.selectedParent = selectedParent;
        }
    }

    protected boolean testClicked(CelestialBody body, int xOffset, int yPos, int x, int y, boolean grandchild)
    {
        int xPos = GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE + 2 + xOffset;
        if (x >= xPos && x <= xPos + 93 && y >= yPos && y <= yPos + 12)
        {
            if (this.selectedBody != body || !this.isZoomed())
            {
                if (this.selectedBody == null)
                {
                    this.preSelectZoom = this.zoom;
                    this.preSelectPosition = new Vector2f(this.position);
                }

                EnumSelection selectionCountOld = this.selectionState;

                if (selectionCountOld == EnumSelection.ZOOMED)
                {
                    this.selectionState = EnumSelection.SELECTED;
                }

                if (selectionCountOld != EnumSelection.ZOOMED)
                {
                    this.planetZoom = 0.0F;
                }

                if (body != this.selectedBody)
                {
                    // Selecting a different body
                    this.lastSelectedBody = this.selectedBody;
                    this.selectionState = EnumSelection.SELECTED;
                } else
                {
                    // Selecting the same body e.g. double-clicking
                    this.selectionState = EnumSelection.values()[this.selectionState.ordinal() + 1];
                }

                this.selectedBody = body;
                this.ticksSinceSelectionF = 0;
                if (grandchild || body instanceof IChildBody)
                {
                    this.selectionState = EnumSelection.ZOOMED;
                }
                if (this.isZoomed())
                {
                    this.ticksSinceMenuOpenF = 0;
                }
                this.animateGrandchildren = 0;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical)
    {
        if (this.renamingSpaceStation)
        {
            return true;
        }
        if (vertical == 0)
        {
            return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
        }
        float wheel = (float) vertical * (this.selectedBody == null ? 0.24F : 0.48F);
        if (this.selectedBody == null || (this.viewState == EnumView.PREVIEW && !this.isZoomed()))
        {
            this.zoom = Math.clamp(this.zoom + wheel * (this.zoom + 2F) / 10F, -1F, 3F);
        }
        else
        {
            this.planetZoom = Math.clamp(this.planetZoom + wheel, -4.9F, 5F);
        }
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        float elapsed = this.minecraft.getDeltaTracker().getRealtimeDeltaTicks();
        this.ticksSinceMenuOpenF += elapsed;
        this.ticksTotalF += elapsed;
        if (this.selectedBody != null)
        {
            this.ticksSinceSelectionF += elapsed;
        }
        else if (this.ticksSinceUnselectionF >= 0)
        {
            this.ticksSinceUnselectionF += elapsed;
        }

        graphics.fill(0, 0, this.width, this.height, 0xFF000000);
        Matrix4f world = this.setIsometric(partialTick);
        this.drawGrid(graphics, world);
        this.drawRings(graphics, world);
        graphics.nextStratum();
        this.drawCelestialBodies(graphics, world);
        this.drawSelectionCursor(graphics);
        graphics.nextStratum();
        this.drawButtons(new PanelGraphics(graphics), mouseX, mouseY);
        this.drawBorder(graphics);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void drawSelectionCursor(GuiGraphicsExtractor graphics)
    {
        Vector3f selected = this.planetPosMap.get(this.selectedBody);
        if (selected == null || this.selectionState == EnumSelection.UNSELECTED)
        {
            return;
        }

        boolean zoomed = this.selectionState == EnumSelection.ZOOMED;
        float ticks = this.ticksSinceSelectionF;
        float opacity = this.zoom < 4.9F ? 0.5F + 0.5F * (float) Math.sin(ticks / (zoomed ? 1F : 2F)) : 1F;
        int width = this.getWidthForCelestialBody(this.selectedBody);
        float radiusInMap;
        if (zoomed)
        {
            float baseZoom = Math.max(0.1F, this.zoom + 1F - this.planetZoom);
            float cursorScale = Math.max(0.3F, 7.5F / Math.max(ticks, 1F)) * 2F / baseZoom;
            radiusInMap = width * 13F * cursorScale;
        }
        else
        {
            float margin = this.selectedBody instanceof IChildBody ? 9F : 30F;
            radiusInMap = (int) (width * 0.5F * margin) / 15F;
        }
        int radius = Math.max(1, Math.round(radiusInMap * (this.zoom + 1.1F)));
        int color = zoomed ? rgba(0.4F, 0.8F, 1F, opacity) : rgba(1F, 1F, 0F, opacity);
        graphics.nextStratum();
        graphics.blit(RenderPipelines.GUI_TEXTURED, guiMain0, Math.round(selected.x) - radius,
            Math.round(selected.y) - radius, 266F, 29F, radius * 2, radius * 2, 100, 100, 512, 512, color);
    }

    protected Vector3f getCelestialBodyPosition(CelestialBody cBody)
    {
        if (cBody == null)
            return new Vector3f(0.0F, 0.0F, 0.0F);
        if (cBody instanceof Star)
        {
            if (cBody.getTranslationKey().equalsIgnoreCase("star.sol"))
            // Return zero vector for Sol, different location for other solar
            // systems
            {
                return new Vector3f();
            }
            var mapPosition = ((Star) cBody).getParentSolarSystem().getMapPosition();
            return new Vector3f((float) mapPosition.x, (float) mapPosition.y, (float) mapPosition.z);
        }

        float timeScale = cBody instanceof Planet ? 200.0F : 2.0F;
        float distanceFromCenter = this.getScale(cBody);
        Vector3f cBodyPos = new Vector3f((float) Math.sin(ticksTotalF / (timeScale * cBody.getRelativeOrbitTime()) + cBody.getPhaseShift()) * distanceFromCenter, (float) Math.cos(ticksTotalF / (timeScale * cBody.getRelativeOrbitTime()) + cBody.getPhaseShift()) * distanceFromCenter, 0);

        if (cBody instanceof Planet)
        {
            Vector3f parentVec = this.getCelestialBodyPosition(((Planet) cBody).getParentSolarSystem().getMainStar());
            return cBodyPos.add(parentVec);
        }

        if (cBody instanceof IChildBody)
        {
            Vector3f parentVec = this.getCelestialBodyPosition(((IChildBody) cBody).getParentPlanet());
            return cBodyPos.add(parentVec);
        }

        return cBodyPos;
    }

    public int getWidthForCelestialBody(CelestialBody celestialBody)
    {
        boolean zoomed = celestialBody == this.selectedBody && this.selectionState == EnumSelection.SELECTED;
        return celestialBody instanceof Star ? (zoomed ? 12 : 8) : celestialBody instanceof Planet ? (zoomed ? 6 : 4) : celestialBody instanceof IChildBody ? (zoomed ? 6 : 4) : 2;
    }

    private void drawCelestialBodies(GuiGraphicsExtractor graphics, Matrix4f world)
    {
        this.planetPosMap.clear();
        for (CelestialBody body : this.bodiesToRender)
        {
            float alpha = this.getAlpha(body);
            if (alpha <= 0F)
            {
                continue;
            }

            var event = new CelestialBodyRenderEvent.Pre(body, body.getBodyIcon(), 16);
            if (!NeoForge.EVENT_BUS.post(event).isCanceled() && event.celestialBodyTexture != null && event.textureSize > 0)
            {
                Vector3f center = world.transformPosition(this.getCelestialBodyPosition(body));
                float scale = (1.1F + this.zoom) * (body instanceof IChildBody ? 0.25F : 1F);
                int size = Math.max(1, Math.round(this.getWidthForCelestialBody(body) * scale));
                int left = Math.round(center.x - size / 2F);
                int top = Math.round(center.y - size / 2F);
                int textureSize = event.textureSize;
                int tint = rgba(1F, 1F, 1F, alpha);
                if (body == AsteroidsModule.planetAsteroids && this.minecraft.level != null)
                {
                    float angle = (this.minecraft.level.getGameTime() % 54) * ((float) Math.PI * 2F / 54F);
                    var pose = graphics.pose();
                    pose.pushMatrix();
                    try
                    {
                        pose.translate(center.x, center.y).rotate(angle).translate(-center.x, -center.y);
                        graphics.blit(RenderPipelines.GUI_TEXTURED, event.celestialBodyTexture, left, top, 0F, 0F,
                            size, size, textureSize, textureSize, textureSize, textureSize, tint);
                    }
                    finally
                    {
                        pose.popMatrix();
                    }
                }
                else
                {
                    graphics.blit(RenderPipelines.GUI_TEXTURED, event.celestialBodyTexture, left, top, 0F, 0F,
                        size, size, textureSize, textureSize, textureSize, textureSize, tint);
                    this.drawPlanetRingTexture(graphics, body, center, size, tint);
                }
                this.planetPosMap.put(body, new Vector3f(center.x, center.y, size / 2F));
            }
            NeoForge.EVENT_BUS.post(new CelestialBodyRenderEvent.Post(body));
        }
    }

    private void drawPlanetRingTexture(GuiGraphicsExtractor graphics, CelestialBody body, Vector3f center, int size, int tint)
    {
        boolean saturn = body == GalacticraftCore.planetSaturn;
        if (!saturn && body != GalacticraftCore.planetUranus)
        {
            return;
        }

        int sourceWidth = saturn ? 30 : 7;
        int sourceHeight = saturn ? 7 : 28;
        int width = Math.max(1, Math.round(size * sourceWidth / 12F));
        int height = Math.max(1, Math.round(size * sourceHeight / 12F));
        graphics.blit(RenderPipelines.GUI_TEXTURED, saturn ? ClientProxyCore.saturnRingTexture : ClientProxyCore.uranusRingTexture,
            Math.round(center.x - width / 2F), Math.round(center.y - height / 2F), 0F, 0F,
            width, height, sourceWidth, sourceHeight, 32, 32, tint);
    }

    /**
     * Draws gray border around outside of gui
     */
    private void drawBorder(GuiGraphicsExtractor graphics)
    {
        graphics.fill(0, 0, GuiCelestialSelection.BORDER_SIZE, height, GREY2);
        graphics.fill(width - GuiCelestialSelection.BORDER_SIZE, 0, width, height, GREY2);
        graphics.fill(0, 0, width, GuiCelestialSelection.BORDER_SIZE, GREY2);
        graphics.fill(0, height - GuiCelestialSelection.BORDER_SIZE, width, height, GREY2);
        graphics.fill(GuiCelestialSelection.BORDER_SIZE, GuiCelestialSelection.BORDER_SIZE, GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE, height - GuiCelestialSelection.BORDER_SIZE, GREY0);
        graphics.fill(GuiCelestialSelection.BORDER_SIZE, GuiCelestialSelection.BORDER_SIZE, width - GuiCelestialSelection.BORDER_SIZE, GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE, GREY0);
        graphics.fill(width - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE, GuiCelestialSelection.BORDER_SIZE, width - GuiCelestialSelection.BORDER_SIZE, height - GuiCelestialSelection.BORDER_SIZE, GREY1);
        graphics.fill(GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE, height - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE, width - GuiCelestialSelection.BORDER_SIZE, height - GuiCelestialSelection.BORDER_SIZE, GREY1);
    }

    private void drawButtons(PanelGraphics panel, int mousePosX, int mousePosY)
    {
        boolean handledSliderPos = false;

        final int LHS = GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE;
        final int RHS = width - LHS;
        final int TOP = LHS;
        final int BOT = height - LHS;

        if (this.viewState == EnumView.PROFILE)
        {
            panel.texture = GuiCelestialSelection.guiMain0;
            panel.tint(0.0F, 0.6F, 1.0F, 1);
            panel.sprite(width / 2 - 43, TOP, 86, 15, 266, 0, 172, 29, false, false);
            String str = GCCoreUtil.translate("gui.message.catalog.name").toUpperCase();
            panel.text(str, width / 2 - this.font.width(str) / 2, TOP + this.font.lineHeight / 2, WHITE);

            if (this.selectedBody != null)
            {
                panel.texture = GuiCelestialSelection.guiMain0;

                if (mousePosX > LHS && mousePosX < LHS + 88 && mousePosY > TOP && mousePosY < TOP + 13)
                {
                    panel.tint(3.0F, 0.0F, 0.0F, 1F);
                } else
                {
                    panel.tint(0.9F, 0.2F, 0.2F, 1F);
                }

                panel.sprite(LHS, TOP, 88, 13, 0, 392, 148, 22, false, false);
                str = GCCoreUtil.translate("gui.message.back.name").toUpperCase();
                panel.text(str, LHS + 45 - this.font.width(str) / 2, TOP + this.font.lineHeight / 2 - 2, WHITE);

                panel.texture = GuiCelestialSelection.guiMain0;
                if (mousePosX > RHS - 88 && mousePosX < RHS && mousePosY > TOP && mousePosY < TOP + 13)
                {
                    panel.tint(0.0F, 3.0F, 0.0F, 1F);
                } else
                {
                    panel.tint(0.2F, 0.9F, 0.2F, 1F);
                }

                panel.sprite(RHS - 88, TOP, 88, 13, 0, 392, 148, 22, true, false);

                panel.tint(0.0F, 0.6F, 1.0F, 1);
                panel.sprite(LHS, BOT - 13, 88, 13, 0, 392, 148, 22, false, true);
                panel.sprite(RHS - 88, BOT - 13, 88, 13, 0, 392, 148, 22, true, true);
                int menuTopLeft = TOP - 115 + height / 2 - 4;
                int posX = LHS + Math.min((int) this.ticksSinceSelectionF * 10, 133) - 134;
                int posX2 = (int) (LHS + Math.min(this.ticksSinceSelectionF * 1.25F, 15) - 15);
                int fontPosY = menuTopLeft + GuiCelestialSelection.BORDER_EDGE_SIZE + this.font.lineHeight / 2 - 2;
                panel.sprite(posX, menuTopLeft + 12, 133, 196, 0, 0, 266, 392, false, false);

                str = GCCoreUtil.translate("gui.message.daynightcycle.name") + ":";
                panel.text(str, posX + 5, fontPosY + 14, CYAN);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".daynightcycle.0.name");
                panel.text(str, posX + 10, fontPosY + 25, WHITE);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".daynightcycle.1.name");
                if (!str.isEmpty())
                {
                    panel.text(str, posX + 10, fontPosY + 36, WHITE);
                }

                str = GCCoreUtil.translate("gui.message.surfacegravity.name") + ":";
                panel.text(str, posX + 5, fontPosY + 50, CYAN);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".surfacegravity.0.name");
                panel.text(str, posX + 10, fontPosY + 61, WHITE);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".surfacegravity.1.name");
                if (!str.isEmpty())
                {
                    panel.text(str, posX + 10, fontPosY + 72, WHITE);
                }

                str = GCCoreUtil.translate("gui.message.surfacecomposition.name") + ":";
                panel.text(str, posX + 5, fontPosY + 88, CYAN);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".surfacecomposition.0.name");
                panel.text(str, posX + 10, fontPosY + 99, WHITE);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".surfacecomposition.1.name");
                if (!str.isEmpty())
                {
                    panel.text(str, posX + 10, fontPosY + 110, WHITE);
                }

                str = GCCoreUtil.translate("gui.message.atmosphere.name") + ":";
                panel.text(str, posX + 5, fontPosY + 126, CYAN);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".atmosphere.0.name");
                panel.text(str, posX + 10, fontPosY + 137, WHITE);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".atmosphere.1.name");
                if (!str.isEmpty())
                {
                    panel.text(str, posX + 10, fontPosY + 148, WHITE);
                }

                str = GCCoreUtil.translate("gui.message.meansurfacetemp.name") + ":";
                panel.text(str, posX + 5, fontPosY + 165, CYAN);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".meansurfacetemp.0.name");
                panel.text(str, posX + 10, fontPosY + 176, WHITE);
                str = GCCoreUtil.translate("gui.message." + this.selectedBody.getName() + ".meansurfacetemp.1.name");
                if (!str.isEmpty())
                {
                    panel.text(str, posX + 10, fontPosY + 187, WHITE);
                }

                panel.texture = GuiCelestialSelection.guiMain0;
                panel.tint(0.0F, 0.6F, 1.0F, 1);
                panel.sprite(posX2, menuTopLeft + 12, 17, 199, 439, 0, 32, 399, false, false);
            }
        } else
        {
            String str;
            // Catalog:
            panel.texture = GuiCelestialSelection.guiMain0;
            panel.tint(0.0F, 0.6F, 1.0F, 1);
            panel.sprite(LHS, TOP, 74, 11, 0, 392, 148, 22, false, false);
            str = GCCoreUtil.translate("gui.message.catalog.name").toUpperCase();
            panel.tint(1.0F, 1.0F, 1.0F, 1.0F);
            panel.text(str, LHS + 40 - this.font.width(str) / 2, TOP + 1, WHITE);

            int scale = (int) Math.min(95, this.ticksSinceMenuOpenF * 12.0F);
            boolean planetZoomedNotMoon = this.isZoomed() && !(this.selectedParent instanceof Planet);

            // Parent frame:
            panel.tint(0.0F, 0.6F, 1.0F, 1);
            panel.texture = GuiCelestialSelection.guiMain0;
            panel.sprite(LHS - 95 + scale, TOP + 12, 95, 41, 0, 436, 95, 41, false, false);
            str = planetZoomedNotMoon ? this.selectedBody.getTranslatedName() : this.getParentName();
            panel.tint(1.0F, 1.0F, 1.0F, 1.0F);
            panel.text(str, LHS + 9 - 95 + scale, TOP + 34, WHITE);
            panel.tint(1, 1, 0, 1);
            panel.texture = GuiCelestialSelection.guiMain0;

            // Grandparent frame:
            panel.sprite(LHS + 2 - 95 + scale, TOP + 14, 93, 17, 95, 436, 93, 17, false, false);
            str = planetZoomedNotMoon ? this.getParentName() : this.getGrandparentName();
            panel.tint(1.0F, 1.0F, 1.0F, 1.0F);
            panel.text(str, LHS + 7 - 95 + scale, TOP + 16, GREY3);
            panel.tint(0.0F, 0.6F, 1.0F, 1);

            List<CelestialBody> children = this.getChildren(planetZoomedNotMoon ? this.selectedBody : this.selectedParent);
            drawChildren(panel, children, 0, 0, true);

            if (this.mapMode)
            {
                panel.texture = GuiCelestialSelection.guiMain0;
                panel.tint(1.0F, 0.0F, 0.0F, 1);
                panel.texture = GuiCelestialSelection.guiMain0;
                panel.sprite(RHS - 74, TOP, 74, 11, 0, 392, 148, 22, true, false);
                str = GCCoreUtil.translate("gui.message.exit.name").toUpperCase();
                panel.tint(1.0F, 1.0F, 1.0F, 1.0F);
                panel.text(str, RHS - 40 - this.font.width(str) / 2, TOP + 1, WHITE);
            }

            if (this.selectedBody != null)
            {
                // Right-hand bar (basic selectionState info)
                panel.texture = GuiCelestialSelection.guiMain1;
                panel.tint(0.0F, 0.6F, 1.0F, 1);

                if (this.selectedBody instanceof Satellite)
                {
                    Satellite selectedSatellite = (Satellite) this.selectedBody;
                    int stationListSize = this.stationsFor(selectedSatellite).size();

                    panel.texture = GuiCelestialSelection.guiMain1;
                    int max = Math.min((this.height / 2) / 14, stationListSize);
                    panel.sprite(RHS - 95, TOP, 95, 53, this.selectedStationOwner.length() == 0 ? 95 : 0, 186, 95, 53, false, false);
                    if (this.spaceStationListOffset <= 0)
                    {
                        panel.tint(0.65F, 0.65F, 0.65F, 1);
                    } else
                    {
                        panel.tint(0.0F, 0.6F, 1.0F, 1);
                    }
                    panel.sprite(RHS - 85, TOP + 45, 61, 4, 0, 239, 61, 4, false, false);
                    if (max + spaceStationListOffset >= stationListSize)
                    {
                        panel.tint(0.65F, 0.65F, 0.65F, 1);
                    } else
                    {
                        panel.tint(0.0F, 0.6F, 1.0F, 1);
                    }
                    panel.sprite(RHS - 85, TOP + 49 + max * 14, 61, 4, 0, 239, 61, 4, false, true);
                    panel.tint(0.0F, 0.6F, 1.0F, 1);

                    if (this.stationsFor(selectedSatellite).get(this.selectedStationOwner) == null)
                    {
                        str = GCCoreUtil.translate("gui.message.select_ss.name");
                        panel.wrappedText(str, RHS - 47, TOP + 20, 91, WHITE, false, false);
                    } else
                    {
                        str = GCCoreUtil.translate("gui.message.ss_owner.name");
                        panel.text(str, RHS - 85, TOP + 18, WHITE);
                        str = this.selectedStationOwner;
                        panel.text(str, RHS - 47 - this.font.width(str) / 2, TOP + 30, WHITE);
                    }

                    Iterator<Map.Entry<String, StationDataGUI>> it = this.stationsFor(selectedSatellite).entrySet().iterator();
                    int i = 0;
                    int j = 0;
                    while (it.hasNext() && i < max)
                    {
                        Map.Entry<String, StationDataGUI> e = it.next();

                        if (j >= this.spaceStationListOffset)
                        {
                            panel.texture = GuiCelestialSelection.guiMain0;
                            panel.tint(0.0F, 0.6F, 1.0F, 1);
                            int xOffset = 0;

                            if (e.getKey().equalsIgnoreCase(this.selectedStationOwner))
                            {
                                xOffset -= 5;
                            }

                            panel.sprite(RHS - 95 + xOffset, TOP + 50 + i * 14, 93, 12, 95, 464, 93, 12, true, false);
                            str = "";
                            String str0 = e.getValue().getStationName();
                            int point = 0;
                            while (this.font.width(str) < 80 && point < str0.length())
                            {
                                str = str + str0.substring(point, point + 1);
                                point++;
                            }
                            if (this.font.width(str) >= 80)
                            {
                                str = str.substring(0, str.length() - 3);
                                str = str + "...";
                            }
                            panel.text(str, RHS - 88 + xOffset, TOP + 52 + i * 14, WHITE);
                            i++;
                        }
                        j++;
                    }
                } else
                {
                    panel.sprite(RHS - 96, TOP, 96, 139, 63, 0, 96, 139, false, false);
                }

                if (this.canCreateSpaceStation(this.selectedBody) && (!(this.selectedBody instanceof Satellite)))
                {
                    panel.tint(0.0F, 0.6F, 1.0F, 1);
                    panel.texture = GuiCelestialSelection.guiMain1;
                    int canCreateLength = Math.max(0, panel.wrappedText(GCCoreUtil.translate("gui.message.can_create_space_station.name"), 0, 0, 91, 0, true, true) - 2);
                    canCreateOffset = canCreateLength * this.font.lineHeight;

                    panel.sprite(RHS - 95, TOP + 134, 93, 4, 159, 102, 93, 4, false, false);
                    for (int barY = 0; barY < canCreateLength; ++barY)
                    {
                        panel.sprite(RHS - 95, TOP + 138 + barY * this.font.lineHeight, 93, this.font.lineHeight, 159, 106, 93, this.font.lineHeight, false, false);
                    }
                    panel.sprite(RHS - 95, TOP + 138 + canCreateOffset, 93, 43, 159, 106, 93, 43, false, false);
                    panel.sprite(RHS - 79, TOP + 129, 61, 4, 0, 170, 61, 4, false, false);

                    SpaceStationRecipe recipe = WorldUtil.getSpaceStationRecipe(this.selectedBody.getDimensionID());
                    if (recipe != null)
                    {
                        panel.tint(0.0F, 1.0F, 0.1F, 1);
                        boolean validInputMaterials = true;

                        int i = 0;
                        for (Map.Entry<Object, Integer> e : recipe.getInput().entrySet())
                        {
                            Object next = e.getKey();
                            int xPos = (int) (RHS - 95 + i * 93 / (double) recipe.getInput().size() + 5);
                            int yPos = TOP + 154 + canCreateOffset;

                            if (next instanceof ItemStack)
                            {
                                int amount = getAmountInInventory((ItemStack) next);

                                ItemStack toRender = ((ItemStack) next).copy();
                                panel.graphics.item(toRender, xPos, yPos);
                                panel.graphics.itemDecorations(this.font, toRender, xPos, yPos);

                                if (mousePosX >= xPos && mousePosX <= xPos + 16 && mousePosY >= yPos && mousePosY <= yPos + 16)
                                {
                                    panel.graphics.setTooltipForNextFrame(this.font, toRender, mousePosX, mousePosY);
                                }

                                str = "" + e.getValue();
                                boolean valid = amount >= e.getValue();
                                if (!valid && validInputMaterials)
                                {
                                    validInputMaterials = false;
                                }
                                int color = valid | this.minecraft.player.isCreative() ? GREEN : RED;
                                panel.text(str, xPos + 8 - this.font.width(str) / 2, TOP + 170 + canCreateOffset, color);
                            } else if (next instanceof Collection)
                            {
                                Collection<ItemStack> items = (Collection<ItemStack>) next;

                                int amount = 0;

                                for (ItemStack stack : items)
                                {
                                    amount += getAmountInInventory(stack);
                                }

                                Iterator<ItemStack> it = items.iterator();
                                int count = 0;
                                if (items.isEmpty())
                                {
                                    validInputMaterials = false;
                                    i++;
                                    continue;
                                }
                                int toRenderIndex = ((int) this.ticksSinceMenuOpenF / 20) % items.size();
                                ItemStack toRender = null;
                                while (it.hasNext())
                                {
                                    ItemStack stack = it.next();
                                    if (count == toRenderIndex)
                                    {
                                        toRender = stack;
                                        break;
                                    }
                                    count++;
                                }

                                if (toRender == null)
                                {
                                    continue;
                                }

                                panel.graphics.item(toRender, xPos, yPos);
                                panel.graphics.itemDecorations(this.font, toRender, xPos, yPos);

                                if (mousePosX >= xPos && mousePosX <= xPos + 16 && mousePosY >= yPos && mousePosY <= yPos + 16)
                                {
                                    panel.graphics.setTooltipForNextFrame(this.font, toRender, mousePosX, mousePosY);
                                }

                                str = "" + e.getValue();
                                boolean valid = amount >= e.getValue();
                                if (!valid && validInputMaterials)
                                {
                                    validInputMaterials = false;
                                }
                                int color = valid | this.minecraft.player.isCreative() ? GREEN : RED;
                                panel.text(str, xPos + 8 - this.font.width(str) / 2, TOP + 170 + canCreateOffset, color);
                            }

                            i++;
                        }

                        if (validInputMaterials || this.minecraft.player.isCreative())
                        {
                            panel.tint(0.0F, 1.0F, 0.1F, 1);
                        } else
                        {
                            panel.tint(1.0F, 0.0F, 0.0F, 1);
                        }

                        panel.texture = GuiCelestialSelection.guiMain1;

                        if (!this.mapMode)
                        {
                            if (mousePosX >= RHS - 95 && mousePosX <= RHS && mousePosY >= TOP + 182 + canCreateOffset && mousePosY <= TOP + 182 + 12 + canCreateOffset)
                            {
                                panel.sprite(RHS - 95, TOP + 182 + canCreateOffset, 93, 12, 0, 174, 93, 12, false, false);
                            }
                        }

                        panel.sprite(RHS - 95, TOP + 182 + canCreateOffset, 93, 12, 0, 174, 93, 12, false, false);

                        int color = (int) ((Math.sin(this.ticksSinceMenuOpenF / 5.0) * 0.5 + 0.5) * 255);
                        panel.wrappedText(GCCoreUtil.translate("gui.message.can_create_space_station.name"), RHS - 48, TOP + 137, 91, ColorUtil.to32BitColor(255, color, 255, color), true, false);

                        if (!mapMode)
                        {
                            panel.wrappedText(GCCoreUtil.translate("gui.message.create_ss.name").toUpperCase(), RHS - 48, TOP + 185 + canCreateOffset, 91, WHITE, false, false);
                        }
                    } else
                    {
                        panel.wrappedText(GCCoreUtil.translate("gui.message.cannot_create_space_station.name"), RHS - 48, TOP + 138, 91, WHITE, true, false);
                    }
                }

                // Catalog overlay
                panel.texture = GuiCelestialSelection.guiMain0;
                panel.tint(1.0F, 1.0F, 1.0F, 0.3F - Math.min(0.3F, this.ticksSinceSelectionF / 50.0F));
                panel.sprite(LHS, TOP, 74, 11, 0, 392, 148, 22, false, false);
                str = GCCoreUtil.translate("gui.message.catalog.name").toUpperCase();
                panel.text(str, LHS + 40 - this.font.width(str) / 2, TOP + 1, WHITE);

                // Top bar title:
                panel.texture = GuiCelestialSelection.guiMain0;
                panel.tint(0.0F, 0.6F, 1.0F, 1);
                if (this.selectedBody instanceof Satellite)
                {
                    if (this.selectedStationOwner.length() == 0 || !this.selectedStationOwner.equalsIgnoreCase(PlayerUtil.getName(this.minecraft.player)))
                    {
                        panel.tint(1.0F, 0.0F, 0.0F, 1);
                    } else
                    {
                        panel.tint(0.0F, 1.0F, 0.0F, 1);
                    }
                    panel.sprite(width / 2 - 47, TOP, 94, 11, 0, 414, 188, 22, false, false);
                } else
                {
                    panel.sprite(width / 2 - 47, TOP, 94, 11, 0, 414, 188, 22, false, false);
                }
                if (this.selectedBody.getTierRequirement() >= 0 && (!(this.selectedBody instanceof Satellite)))
                {
                    boolean canReach;
                    if (!this.selectedBody.isReachable() || (this.possibleBodies != null && !this.possibleBodies.contains(this.selectedBody)))
                    {
                        canReach = false;
                        panel.tint(1.0F, 0.0F, 0.0F, 1);
                    } else
                    {
                        canReach = true;
                        panel.tint(0.0F, 1.0F, 0.0F, 1);
                    }
                    panel.sprite(width / 2 - 30, TOP + 11, 30, 11, 0, 414, 60, 22, false, false);
                    panel.sprite(width / 2, TOP + 11, 30, 11, 128, 414, 60, 22, false, false);
                    str = GCCoreUtil.translateWithFormat("gui.message.tier.name", this.selectedBody.getTierRequirement() == 0 ? "?" : this.selectedBody.getTierRequirement());
                    panel.text(str, width / 2 - this.font.width(str) / 2, TOP + 13, canReach ? GREY4 : RED3);
                }

                str = this.selectedBody.getTranslatedName();

                if (this.selectedBody instanceof Satellite)
                {
                    str = GCCoreUtil.translate("gui.message.rename.name").toUpperCase();
                }

                panel.text(str, width / 2 - this.font.width(str) / 2, TOP + 2, WHITE);

                // Catalog wedge:
                panel.texture = GuiCelestialSelection.guiMain0;
                panel.tint(0.0F, 0.6F, 1.0F, 1);
                panel.sprite(LHS + 4, TOP, 83, 12, 0, 477, 83, 12, false, false);

                if (!this.mapMode)
                {
                    boolean available = this.selectedBody.isReachable()
                        && (this.possibleBodies == null || this.possibleBodies.contains(this.selectedBody))
                        && (!(this.selectedBody instanceof Satellite) || !this.selectedStationOwner.isEmpty());
                    panel.tint(available ? 0F : 1F, available ? 1F : 0F, 0F, 1F);
                    panel.texture = guiMain0;
                    panel.sprite(RHS - 74, TOP, 74, 11, 0, 392, 148, 22, true, false);
                    str = GCCoreUtil.translate("gui.message.launch.name").toUpperCase();
                    panel.tint(1.0F, 1.0F, 1.0F, 1.0F);
                    panel.text(str, RHS - 40 - this.font.width(str) / 2, TOP + 2, WHITE);
                }

                if (this.selectionState == EnumSelection.SELECTED && !(this.selectedBody instanceof Satellite))
                {
                    handledSliderPos = true;

                    int sliderPos = this.zoomTooltipPos;
                    if (zoomTooltipPos != 38)
                    {
                        sliderPos = Math.min((int) this.ticksSinceSelectionF * 2, 38);
                        this.zoomTooltipPos = sliderPos;
                    }

                    panel.tint(0.0F, 0.6F, 1.0F, 1);
                    panel.texture = GuiCelestialSelection.guiMain0;
                    panel.sprite(RHS - 182, height - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE - sliderPos, 83, 38, 512 - 166, 512 - 76, 166, 76, true, false);

                    boolean flag0 = GalaxyRegistry.getSatellitesForCelestialBody(this.selectedBody).size() > 0;
                    boolean flag1 = this.selectedBody instanceof Planet && GalaxyRegistry.getMoonsForPlanet((Planet) this.selectedBody).size() > 0;
                    if (flag0 && flag1)
                    {
                        panel.wrappedText(GCCoreUtil.translate("gui.message.click_again.0.name"), RHS - 182 + 41, height - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE + 2 - sliderPos, 79, GREY5, false, false);
                    } else if (!flag0 && flag1)
                    {
                        panel.wrappedText(GCCoreUtil.translate("gui.message.click_again.1.name"), RHS - 182 + 41, height - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE + 6 - sliderPos, 79, GREY5, false, false);
                    } else if (flag0)
                    {
                        panel.wrappedText(GCCoreUtil.translate("gui.message.click_again.2.name"), RHS - 182 + 41, height - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE + 6 - sliderPos, 79, GREY5, false, false);
                    } else
                    {
                        panel.wrappedText(GCCoreUtil.translate("gui.message.click_again.3.name"), RHS - 182 + 41, height - GuiCelestialSelection.BORDER_SIZE - GuiCelestialSelection.BORDER_EDGE_SIZE + 11 - sliderPos, 79, GREY5, false, false);
                    }

                }

                if (this.selectedBody instanceof Satellite && renamingSpaceStation)
                {
                    panel.graphics.nextStratum();
                    panel.graphics.fill(0, 0, this.width, this.height, 0x88000000);
                    panel.tint(0.0F, 0.6F, 1.0F, 1);
                    panel.texture = GuiCelestialSelection.guiMain1;
                    panel.sprite(width / 2 - 90, this.height / 2 - 38, 179, 67, 159, 0, 179, 67, false, false);
                    panel.sprite(width / 2 - 90 + 4, this.height / 2 - 38 + 2, 171, 10, 159, 92, 171, 10, false, false);
                    panel.sprite(width / 2 - 90 + 8, this.height / 2 - 38 + 18, 161, 13, 159, 67, 161, 13, false, false);
                    panel.sprite(width / 2 - 90 + 17, this.height / 2 - 38 + 59, 72, 12, 159, 80, 72, 12, true, false);
                    panel.sprite(width / 2, this.height / 2 - 38 + 59, 72, 12, 159, 80, 72, 12, false, false);
                    str = GCCoreUtil.translate("gui.message.assign_name.name");
                    panel.text(str, width / 2 - this.font.width(str) / 2, this.height / 2 - 35, WHITE);
                    str = GCCoreUtil.translate("gui.message.apply.name");
                    panel.text(str, width / 2 - this.font.width(str) / 2 - 36, this.height / 2 + 23, WHITE);
                    str = GCCoreUtil.translate("gui.message.cancel.name");
                    panel.text(str, width / 2 + 36 - this.font.width(str) / 2, this.height / 2 + 23, WHITE);
                }
            }
        }

        if (!handledSliderPos)
        {
            this.zoomTooltipPos = 0;
        }
    }

    /**
     * Draws child bodies (when appropriate) on the left-hand interface
     */
    private int drawChildren(PanelGraphics panel, List<CelestialBody> children, int xOffsetBase, int yOffsetPrior, boolean recursive)
    {
        xOffsetBase += GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE;
        final int yOffsetBase = GuiCelestialSelection.BORDER_SIZE + GuiCelestialSelection.BORDER_EDGE_SIZE + 50 + yOffsetPrior;
        int yOffset = 0;
        for (int i = 0; i < children.size(); i++)
        {
            CelestialBody child = children.get(i);
            int xOffset = xOffsetBase + (child.equals(this.selectedBody) ? 5 : 0);
            final int scale = (int) Math.min(95.0F, Math.max(0.0F, (this.ticksSinceMenuOpenF * 25.0F) - 95 * i));

            panel.texture = GuiCelestialSelection.guiMain0;
            float brightness = child.equals(this.selectedBody) ? 0.2F : 0.0F;
            if (child.isReachable())
            {
                panel.tint(0.0F, 0.6F + brightness, 0.0F, scale / 95.0F);
            } else
            {
                panel.tint(0.6F + brightness, 0.0F, 0.0F, scale / 95.0F);
            }
            panel.sprite(3 + xOffset, yOffsetBase + yOffset + 1, 86, 10, 0, 489, 86, 10, false, false);
            panel.tint(3 * brightness, 0.6F + 2 * brightness, 1.0F, scale / 95.0F);
            panel.sprite(2 + xOffset, yOffsetBase + yOffset, 93, 12, 95, 464, 93, 12, false, false);

            if (scale > 0)
            {
                panel.tint(1.0F, 1.0F, 1.0F, 1.0F);
                int color = 0xFFE0E0E0;
                panel.text(child.getTranslatedName(), 7 + xOffset, yOffsetBase + yOffset + 2, color);
            }

            yOffset += 14;
            if (recursive && child.equals(this.selectedBody))
            {
                List<CelestialBody> grandchildren = this.getChildren(child);
                if (grandchildren.size() > 0)
                {
                    if (this.animateGrandchildren == 14 * grandchildren.size())
                    {
                        yOffset += drawChildren(panel, grandchildren, 10, yOffset, false);
                    } else
                    {
                        if (this.animateGrandchildren >= 14)
                        {
                            List<CelestialBody> partial = new LinkedList<>();
                            for (int j = 0; j < this.animateGrandchildren / 14; j++)
                            {
                                partial.add(grandchildren.get(j));
                            }
                            drawChildren(panel, partial, 10, yOffset, false);
                        }
                        yOffset += this.animateGrandchildren;
                        this.animateGrandchildren += 2;
                    }
                }
            }
        }
        return yOffset;
    }

    protected int getAmountInInventory(ItemStack stack)
    {
        int amountInInv = 0;

        for (int x = 0; x < this.minecraft.player.getInventory().getContainerSize(); x++)
        {
            final ItemStack slot = this.minecraft.player.getInventory().getItem(x);

            if (slot != null)
            {
                if (SpaceStationRecipe.checkItemEquals(stack, slot))
                {
                    amountInInv += slot.getCount();
                }
            }
        }

        return amountInInv;
    }

    private static int rgba(float red, float green, float blue, float alpha)
    {
        return Math.round(Math.clamp(alpha, 0F, 1F) * 255) << 24
            | Math.round(Math.clamp(red, 0F, 1F) * 255) << 16
            | Math.round(Math.clamp(green, 0F, 1F) * 255) << 8
            | Math.round(Math.clamp(blue, 0F, 1F) * 255);
    }

    private final class PanelGraphics
    {
        private final GuiGraphicsExtractor graphics;
        private Identifier texture = guiMain0;
        private int tint = 0xFFFFFFFF;

        private PanelGraphics(GuiGraphicsExtractor graphics)
        {
            this.graphics = graphics;
        }

        private void tint(float red, float green, float blue, float alpha)
        {
            this.tint = rgba(red, green, blue, alpha);
        }

        private void sprite(int x, int y, int width, int height, int u, int v, int regionWidth, int regionHeight,
            boolean flipX, boolean flipY)
        {
            if (width <= 0 || height <= 0)
            {
                return;
            }
            // Flip the sampled atlas region while keeping the quad's winding intact.
            this.graphics.blit(RenderPipelines.GUI_TEXTURED, this.texture, x, y,
                flipX ? u + regionWidth : u, flipY ? v + regionHeight : v, width, height,
                flipX ? -regionWidth : regionWidth, flipY ? -regionHeight : regionHeight, 512, 512, this.tint);
        }

        private void text(String text, int x, int y, int color)
        {
            this.graphics.text(GuiCelestialSelection.this.font, text, x, y, color, false);
        }

        private int wrappedText(String text, int x, int y, int width, int color, boolean small, boolean simulate)
        {
            var font = GuiCelestialSelection.this.font;
            var lines = font.split(Component.literal(text), width);
            if (!simulate)
            {
                for (var line : lines)
                {
                    this.graphics.text(font, line, x - font.width(line) / 2, y, color, false);
                    y += font.lineHeight;
                }
            }
            return lines.size();
        }
    }

    private Matrix4f setIsometric(float partialTick)
    {
        this.zoom = this.getZoomAdvanced();
        this.position = this.getTranslationAdvanced(partialTick);
        this.translation.zero();
        return new Matrix4f().translate(this.width / 2F, this.height / 2F, 0F)
            .rotateX((float) Math.toRadians(55)).rotateZ((float) Math.toRadians(-45))
            .scale(1.1F + this.zoom).translate(-this.position.x, -this.position.y, 0F);
    }

    private void drawGrid(GuiGraphicsExtractor graphics, Matrix4f world)
    {
        float gridSize = 7000F;
        float step = Math.max(16F, this.height / 10.5F);
        for (float v = -gridSize; v <= gridSize; v += step)
        {
            this.drawMapLine(graphics, world.transformPosition(v, -gridSize, 0F, new Vector3f()),
                world.transformPosition(v, gridSize, 0F, new Vector3f()), 0x8C003380);
            this.drawMapLine(graphics, world.transformPosition(-gridSize, v, 0F, new Vector3f()),
                world.transformPosition(gridSize, v, 0F, new Vector3f()), 0x8C003380);
        }
    }

    private void drawRings(GuiGraphicsExtractor graphics, Matrix4f world)
    {
        int count = 0;
        for (CelestialBody body : this.bodiesToRender)
        {
            float alpha = this.getAlpha(body);
            if (alpha <= 0F)
            {
                continue;
            }
            Vector3f offset = new Vector3f();
            if (body instanceof IChildBody child)
            {
                offset = this.getCelestialBodyPosition(child.getParentPlanet());
            }
            else if (body instanceof Planet planet)
            {
                offset = this.getCelestialBodyPosition(planet.getParentSolarSystem().getMainStar());
            }
            var event = new CelestialBodyRenderEvent.CelestialRingRenderEvent.Pre(body, offset);
            if (!NeoForge.EVENT_BUS.post(event).isCanceled())
            {
                float radius = this.getScale(body);
                if (body == AsteroidsModule.planetAsteroids)
                {
                    float halfWidth = radius * 0.04F;
                    int outline = rgba(0.7F, 0F, 0F, alpha / 2F);
                    Vector3f origin = world.transformPosition(offset, new Vector3f());
                    Vector3f edge = world.transformPosition(offset.x + halfWidth, offset.y, offset.z, new Vector3f());
                    int bandLines = Math.max(1, Math.min(12, (int) Math.ceil(origin.distance(edge) * 2F)));
                    for (int line = 1; line < bandLines; line++)
                    {
                        float bandRadius = radius - halfWidth + 2F * halfWidth * line / bandLines;
                        this.drawOrbit(graphics, world, offset, bandRadius, rgba(0.7F, 0F, 0F, alpha / 10F));
                    }
                    this.drawOrbit(graphics, world, offset, radius - halfWidth, outline);
                    this.drawOrbit(graphics, world, offset, radius + halfWidth, outline);
                }
                else
                {
                    int color = (count++ % 2 == 0) ? rgba(0F, 0.43F, 0.71F, alpha / 1.4F)
                        : rgba(0.21F, 0.57F, 0.71F, alpha / 1.4F);
                    this.drawOrbit(graphics, world, offset, radius, color);
                }
            }
            NeoForge.EVENT_BUS.post(
                new CelestialBodyRenderEvent.CelestialRingRenderEvent.Post(body));
        }
    }

    private void drawOrbit(GuiGraphicsExtractor graphics, Matrix4f world, Vector3f offset, float radius, int color)
    {
        Vector3f previous = world.transformPosition(offset.x + radius, offset.y, offset.z, new Vector3f());
        Vector3f next = new Vector3f();
        for (int segment = 1; segment <= 90; segment++)
        {
            double angle = segment * (Math.PI * 2 / 90);
            world.transformPosition(offset.x + radius * (float) Math.cos(angle),
                offset.y + radius * (float) Math.sin(angle), offset.z, next);
            this.drawMapLine(graphics, previous, next, color);
            previous.set(next);
        }
    }

    private void drawMapLine(GuiGraphicsExtractor graphics, Vector3f start, Vector3f end, int color)
    {
        if (Math.max(start.x, end.x) < 0 || Math.min(start.x, end.x) > this.width
            || Math.max(start.y, end.y) < 0 || Math.min(start.y, end.y) > this.height)
        {
            return;
        }
        float dx = end.x - start.x;
        float dy = end.y - start.y;
        int length = (int) Math.ceil(Math.hypot(dx, dy));
        if (length == 0)
        {
            return;
        }
        var pose = graphics.pose();
        pose.pushMatrix();
        try
        {
            pose.translate(start.x, start.y).rotate((float) Math.atan2(dy, dx));
            graphics.fill(0, 0, length, 1, color);
        }
        finally
        {
            pose.popMatrix();
        }
    }

    /**
     * Returns the transparency of the selected body. Hidden bodies will return
     * 0.0, opaque bodies will return 1.0, and ones fading in/out will pass
     * between those two values
     */
    public float getAlpha(CelestialBody body)
    {
        float alpha = 1.0F;

        if (body instanceof IChildBody)
        {
            boolean selected = body == this.selectedBody || (((IChildBody) body).getParentPlanet() == this.selectedBody && this.selectionState != EnumSelection.SELECTED);
            boolean ready = this.lastSelectedBody != null || this.ticksSinceSelectionF > 35;
            boolean isSibling = getSiblings(this.selectedBody).contains(body);
            boolean isPossible = !(body instanceof Satellite) || (this.possibleBodies != null && this.possibleBodies.contains(body));
            if ((!selected && !isSibling) || !isPossible)
            {
                alpha = 0.0F;
            } else if (this.isZoomed() && ((!selected || !ready) && !isSibling))
            {
                alpha = Math.min(Math.max((this.ticksSinceSelectionF - 30) / 15.0F, 0.0F), 1.0F);
            }
        } else
        {
            boolean isSelected = this.selectedBody == body;
            boolean isChildSelected = this.selectedBody instanceof IChildBody;
            boolean isOwnChildSelected = isChildSelected && ((IChildBody) this.selectedBody).getParentPlanet() == body;

            if (!isSelected && !isOwnChildSelected && (this.isZoomed() || isChildSelected))
            {
                if (this.lastSelectedBody != null || this.selectedBody instanceof IChildBody)
                {
                    alpha = 0.0F;
                } else
                {
                    alpha = 1.0F - Math.min(this.ticksSinceSelectionF / 25.0F, 1.0F);
                }
            }
        }

        return alpha;
    }

    public static class StationDataGUI
    {

        private String stationName;
        private Integer stationDimensionID;

        public StationDataGUI(String stationName, Integer stationDimensionID)
        {
            this.stationName = stationName;
            this.stationDimensionID = stationDimensionID;
        }

        public String getStationName()
        {
            return stationName;
        }

        public void setStationName(String stationName)
        {
            this.stationName = stationName;
        }

        public Integer getStationDimensionID()
        {
            return stationDimensionID;
        }
    }

    protected boolean isZoomed()
    {
        return this.selectionState == EnumSelection.ZOOMED;
    }

    protected boolean isSelected()
    {
        return this.selectionState != EnumSelection.UNSELECTED;
    }

}
