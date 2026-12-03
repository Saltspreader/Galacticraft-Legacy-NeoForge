/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.client;

import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class DynamicTextureProper extends DynamicTexture
{
    private final AtomicReference<int[]> pendingPixels = new AtomicReference<>();

    public DynamicTextureProper(BufferedImage img)
    {
        this(img.getWidth(), img.getHeight());
        this.update(img);
    }

    public DynamicTextureProper(int width, int height)
    {
        super("Galacticraft overworld map", width, height, true);
    }

    public void update(BufferedImage image)
    {
        int width = this.getPixels().getWidth();
        int height = this.getPixels().getHeight();
        this.pendingPixels.set(image.getRGB(0, 0, width, height, null, 0, width));
        Minecraft.getInstance().execute(this::uploadPending);
    }

    private void uploadPending()
    {
        int[] update = this.pendingPixels.getAndSet(null);
        if (update != null)
        {
            var image = this.getPixels();
            int width = image.getWidth();
            for (int y = 0; y < image.getHeight(); y++)
            {
                for (int x = 0; x < width; x++)
                {
                    image.setPixel(x, y, update[y * width + x]);
                }
            }
            this.upload();
        }
    }
}
