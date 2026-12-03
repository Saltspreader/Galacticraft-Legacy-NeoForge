/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.planets;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import micdoodle8.mods.galacticraft.core.util.LegacyConfigReader;

public record PlanetConfigMigration(List<Path> files)
{
    public boolean readBoolean(String category, String key, String oldCategory, boolean defaultValue)
    {
        return read(category, key, oldCategory, LegacyConfigReader::readBoolean).orElse(defaultValue);
    }

    public int readInt(String category, String key, String oldCategory, int defaultValue)
    {
        return read(category, key, oldCategory, LegacyConfigReader::readInt).orElse(defaultValue);
    }

    private <T> Optional<T> read(String category, String key, String oldCategory, ScalarReader<T> reader)
    {
        for (Path file : files)
        {
            try
            {
                Optional<T> value = reader.read(file, category, key);
                if (value.isEmpty() && oldCategory != null)
                {
                    value = reader.read(file, oldCategory, key);
                }
                if (value.isPresent())
                {
                    return value;
                }
            }
            catch (IOException failure)
            {
                GalacticraftPlanets.logger.error(failure, "Could not read legacy planet config " + file);
            }
        }

        return Optional.empty();
    }

    private interface ScalarReader<T>
    {
        Optional<T> read(Path file, String category, String key) throws IOException;
    }
}
