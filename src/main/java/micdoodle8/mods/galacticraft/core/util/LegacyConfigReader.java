/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class LegacyConfigReader
{
    private LegacyConfigReader()
    {
    }

    public static Optional<Boolean> readBoolean(Path file, String category, String key) throws IOException
    {
        return readScalar(file, category, key, "B:").flatMap(value ->
        {
            if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false"))
            {
                return Optional.of(Boolean.parseBoolean(value));
            }
            return Optional.empty();
        });
    }

    public static Optional<Integer> readInt(Path file, String category, String key) throws IOException
    {
        return readScalar(file, category, key, "I:").flatMap(value ->
        {
            try
            {
                return Optional.of(Integer.parseInt(value));
            }
            catch (NumberFormatException malformed)
            {
                return Optional.empty();
            }
        });
    }

    public static Optional<Double> readDouble(Path file, String category, String key) throws IOException
    {
        return readScalar(file, category, key, "D:").flatMap(value ->
        {
            try
            {
                double result = Double.parseDouble(value);
                return Double.isFinite(result) ? Optional.of(result) : Optional.empty();
            }
            catch (NumberFormatException malformed)
            {
                return Optional.empty();
            }
        });
    }

    public static Optional<String> readString(Path file, String category, String key) throws IOException
    {
        return readScalar(file, category, key, "S:");
    }

    public static Optional<List<String>> readList(Path file, String category, String key, String type) throws IOException
    {
        if (Files.notExists(file))
        {
            return Optional.empty();
        }

        boolean inCategory = false;
        List<String> entries = null;
        String prefix = type + ":";
        for (String line : Files.readAllLines(file))
        {
            String entry = line.trim();
            if (entry.isEmpty() || entry.startsWith("#"))
            {
                continue;
            }
            if (entries != null)
            {
                if (entry.equals(">"))
                {
                    return Optional.of(entries);
                }
                entries.add(entry);
            }
            else if (entry.endsWith("{"))
            {
                String name = entry.substring(0, entry.length() - 1).trim();
                inCategory = name.equalsIgnoreCase(category) || name.equalsIgnoreCase("\"" + category + "\"");
            }
            else if (entry.equals("}"))
            {
                inCategory = false;
            }
            else if (inCategory && entry.startsWith(prefix) && entry.endsWith("<"))
            {
                String name = entry.substring(prefix.length(), entry.length() - 1).trim();
                if (name.equals(key) || name.equals("\"" + key + "\""))
                {
                    entries = new ArrayList<>();
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<String> readScalar(Path file, String category, String key, String prefix) throws IOException
    {
        if (Files.notExists(file))
        {
            return Optional.empty();
        }

        boolean inCategory = false;
        for (String line : Files.readAllLines(file))
        {
            String entry = line.trim();
            if (entry.endsWith("{"))
            {
                String name = entry.substring(0, entry.length() - 1).trim();
                inCategory = name.equalsIgnoreCase(category) || name.equalsIgnoreCase("\"" + category + "\"");
            }
            else if (entry.equals("}"))
            {
                inCategory = false;
            }
            else if (inCategory && entry.startsWith(prefix))
            {
                int separator = entry.indexOf('=');
                if (separator < 0)
                {
                    continue;
                }

                String name = entry.substring(prefix.length(), separator).trim();
                if (name.equals(key) || name.equals("\"" + key + "\""))
                {
                    return Optional.of(entry.substring(separator + 1).trim());
                }
            }
        }

        return Optional.empty();
    }
}
