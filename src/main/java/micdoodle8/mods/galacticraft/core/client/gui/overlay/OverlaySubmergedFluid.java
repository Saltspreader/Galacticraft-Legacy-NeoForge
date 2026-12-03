package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GCFluids;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.planets.mars.MarsSludge;
import micdoodle8.mods.galacticraft.planets.venus.VenusAcid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class OverlaySubmergedFluid
{
    private static final Identifier OIL = texture(Constants.MOD_ID_CORE, "underoil");
    private static final Identifier FUEL = texture(Constants.MOD_ID_CORE, "underfuel");
    private static final Identifier ACID = texture(Constants.MOD_ID_PLANETS, "underacid");
    private static final Identifier SLUDGE = texture(Constants.MOD_ID_PLANETS, "underbecterial");

    private OverlaySubmergedFluid()
    {
    }

    public static void register()
    {
        GalacticraftCore.modEventBus().addListener(RegisterGuiLayersEvent.class, event -> event.registerAbove(
                VanillaGuiLayers.CAMERA_OVERLAYS, Identifier.fromNamespaceAndPath(Constants.MOD_ID_CORE, "submerged_fluid"), (graphics, delta) -> extract(graphics)));
    }

    private static void extract(GuiGraphicsExtractor graphics)
    {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !minecraft.options.getCameraType().isFirstPerson())
        {
            return;
        }

        var camera = minecraft.gameRenderer.mainCamera();
        if (!(camera.entity() instanceof net.minecraft.world.entity.player.Player player) || player.isSpectator())
        {
            return;
        }

        var point = camera.position();
        BlockPos pos = BlockPos.containing(point);
        FluidState fluid = minecraft.level.getFluidState(pos);
        if (fluid.isEmpty() || point.y >= pos.getY() + fluid.getHeightForCamera(minecraft.level, pos))
        {
            return;
        }

        Identifier texture = textureFor(fluid);
        if (texture == null)
        {
            return;
        }

        int light = Math.clamp(minecraft.level.getMaxLocalRawBrightness(pos), 0, 15);
        int tint = 0xFF000000 | (24 + light * 4) * 0x010101;
        int tileWidth = Math.max(1, (graphics.guiWidth() + 3) / 4);
        int tileHeight = Math.max(1, (graphics.guiHeight() + 3) / 4);
        int xStart = -Math.floorMod(Math.round(camera.yRot() * tileWidth / 64F), tileWidth);
        int yStart = -Math.floorMod(Math.round(camera.xRot() * tileHeight / 64F), tileHeight);
        for (int y = yStart; y < graphics.guiHeight(); y += tileHeight)
        {
            for (int x = xStart; x < graphics.guiWidth(); x += tileWidth)
            {
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0F, 0F,
                    tileWidth, tileHeight, 16, 16, 16, 16, tint);
            }
        }
    }

    private static Identifier textureFor(FluidState fluid)
    {
        for (var entry : ClientProxyCore.submergedTextures.entrySet())
        {
            if (fluid.getType().isSame(entry.getKey()))
            {
                return entry.getValue();
            }
        }
        if (fluid.getType().isSame(GCFluids.OIL.source.get())) return OIL;
        if (fluid.getType().isSame(GCFluids.FUEL.source.get())) return FUEL;
        if (VenusAcid.isAcid(fluid)) return ACID;
        return fluid.getType().isSame(MarsSludge.source()) ? SLUDGE : null;
    }

    private static Identifier texture(String namespace, String name)
    {
        return Identifier.fromNamespaceAndPath(namespace, "textures/misc/" + name + ".png");
    }
}
