/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.miccore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import micdoodle8.mods.galacticraft.core.util.LegacyConfigReader;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfigManagerMicCore
{
    private static final Logger LOGGER = LogManager.getLogger("MicdoodleCore");
    public static boolean enableDebug;

    public static void init()
    {
        Path configDirectory = FMLPaths.CONFIGDIR.get().resolve("Galacticraft");
        Path config = configDirectory.resolve("MicdoodleCore.cfg");

        try
        {
            if (Files.notExists(config))
            {
                Path legacyConfig = configDirectory.resolve("miccore.conf");
                enableDebug = LegacyConfigReader.readBoolean(legacyConfig, "general", "Enable Debug messages").orElse(false);
                Files.createDirectories(configDirectory);
                Files.writeString(config, "# Enable debug messages during Galacticraft bytecode injection at startup.\n"
                    + "general {\n    B:logDebugOutput=" + enableDebug + "\n}\n", StandardOpenOption.CREATE_NEW);
            }

            enableDebug = LegacyConfigReader.readBoolean(config, "general", "logDebugOutput").orElse(false);
        }
        catch (IOException e)
        {
            LOGGER.error("Problem loading core config " + config, e);
        }
    }
}
