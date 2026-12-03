/*
 * Copyright (c) 2023 Team Galacticraft
 *
 * Licensed under the MIT license.
 * See LICENSE file in the project root for details.
 */

package micdoodle8.mods.galacticraft.core.util;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;

import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;

final class CoreConfigValues
{
    private final CommentedFileConfig config;
    private final Path[] legacyFiles;

    CoreConfigValues(CommentedFileConfig config, Path[] legacyFiles)
    {
        this.config = config;
        this.legacyFiles = legacyFiles;
    }

    boolean getBoolean(String category, String key, boolean fallback, String comment)
    {
        return get(category, key, fallback, comment, Boolean.class::cast, LegacyConfigReader::readBoolean);
    }

    int getInt(String category, String key, int fallback, String comment)
    {
        return get(category, key, fallback, comment, Integer.class::cast, LegacyConfigReader::readInt);
    }

    double getDouble(String category, String key, double fallback, String comment)
    {
        return get(category, key, fallback, comment, value -> Number.class.cast(value).doubleValue(), LegacyConfigReader::readDouble);
    }

    String getString(String category, String key, String fallback, String comment)
    {
        return get(category, key, fallback, comment, String.class::cast, LegacyConfigReader::readString);
    }

    String[] getStringList(String category, String key, String[] fallback, String comment)
    {
        return get(category, key, List.of(fallback), comment,
            value -> ((List<?>) value).stream().map(String.class::cast).toList(),
            (file, section, name) -> LegacyConfigReader.readList(file, section, name, "S"))
            .toArray(String[]::new);
    }

    int[] getIntList(String category, String key, int[] fallback, String comment)
    {
        List<Integer> values = get(category, key, Arrays.stream(fallback).boxed().toList(), comment,
            value -> ((List<?>) value).stream().map(Integer.class::cast).toList(),
            (file, section, name) -> LegacyConfigReader.readList(file, section, name, "I")
                .map(entries -> Arrays.stream(parseInts(entries)).boxed().toList()));
        return values.stream().mapToInt(Integer::intValue).toArray();
    }

    static int[] parseInts(List<String> entries)
    {
        return entries.stream().map(String::trim).mapMultiToInt((entry, results) ->
        {
            try
            {
                results.accept(Integer.parseInt(entry));
            }
            catch (NumberFormatException ignored)
            {
                // The rocket restrictions list can also contain a wildcard.
            }
        }).toArray();
    }

    private <T> T get(String category, String key, T fallback, String comment, Function<Object, T> convert, LegacyReader<T> reader)
    {
        List<String> path = List.of(category, key);
        Object current = config == null ? null : config.get(path);
        if (current != null)
        {
            try
            {
                return convert.apply(current);
            }
            catch (ClassCastException invalid)
            {
                GalacticraftCore.logger.error(invalid, "Invalid core config value for " + category + "." + key);
            }
        }

        T value = readLegacy(category, key, reader).orElse(fallback);
        if (config != null)
        {
            config.set(path, value);
            config.setComment(path, " " + comment.replace("\n", "\n "));
        }
        return value;
    }

    private <T> Optional<T> readLegacy(String category, String key, LegacyReader<T> reader)
    {
        for (Path file : legacyFiles)
        {
            try
            {
                Optional<T> value = reader.read(file, category, key);
                if (value.isEmpty() && !category.equals(Constants.CONFIG_CATEGORY_GENERAL))
                {
                    value = reader.read(file, Constants.CONFIG_CATEGORY_GENERAL, key);
                }
                if (value.isEmpty() && category.equals(Constants.CONFIG_CATEGORY_KEYS))
                {
                    value = reader.read(file, Constants.CONFIG_CATEGORY_CONTROLS, key);
                }
                if (value.isPresent())
                {
                    return value;
                }
            }
            catch (IOException failure)
            {
                GalacticraftCore.logger.error(failure, "Could not read legacy core config " + file);
            }
        }
        return Optional.empty();
    }

    private interface LegacyReader<T>
    {
        Optional<T> read(Path file, String category, String key) throws IOException;
    }
}
