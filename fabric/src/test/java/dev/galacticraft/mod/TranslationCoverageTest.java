/*
 * Copyright (c) 2019-2026 Team Galacticraft
 * Copyright (c) 2026 Colin Vaughn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.galacticraft.mod;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hand-maintained translations live outside datagen, so new English keys never reach them on their own.
 * Both loaders ship these same files, so this covers Fabric and NeoForge alike.
 */
class TranslationCoverageTest {
    private static final String EN_US = "fabric/src/main/generated/assets/galacticraft/lang/en_us.json";
    private static final String TRANSLATIONS = "fabric/src/main/resources/assets/galacticraft/lang";
    private static final String SOUNDS = "fabric/src/main/resources/assets/galacticraft/sounds.json";
    /** The pattern {@code TranslatableContents} uses; only {@code %s} and {@code %%} are accepted there. */
    private static final Pattern FORMAT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    @Test
    void everyTranslationMatchesEnglish() throws IOException {
        Path root = repositoryRoot();
        Map<String, String> english = read(root.resolve(EN_US));
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(root.resolve(TRANSLATIONS), "*.json")) {
            stream.forEach(files::add);
        }
        assertFalse(files.isEmpty(), "no translations found in " + TRANSLATIONS);

        List<String> problems = new ArrayList<>();
        for (Path file : files) {
            String name = file.getFileName().toString();
            Map<String, String> translated = read(file);
            Set<String> missing = new TreeSet<>(english.keySet());
            missing.removeAll(translated.keySet());
            Set<String> stale = new TreeSet<>(translated.keySet());
            stale.removeAll(english.keySet());
            if (!missing.isEmpty()) problems.add(name + " is missing " + missing.size() + " keys: " + missing);
            if (!stale.isEmpty()) problems.add(name + " has keys English no longer has: " + stale);

            for (Map.Entry<String, String> entry : translated.entrySet()) {
                String source = english.get(entry.getKey());
                if (source == null) continue;
                String error = compareArguments(source, entry.getValue());
                if (error != null) problems.add(name + " " + entry.getKey() + ": " + error);
            }
        }
        assertTrue(problems.isEmpty(), String.join("\n", problems));
    }

    @Test
    void everySoundSubtitleHasEnglish() throws IOException {
        Path root = repositoryRoot();
        Map<String, String> english = read(root.resolve(EN_US));
        Set<String> missing = new TreeSet<>();
        try (Reader reader = Files.newBufferedReader(root.resolve(SOUNDS), StandardCharsets.UTF_8)) {
            for (Map.Entry<String, JsonElement> sound : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                JsonElement subtitle = sound.getValue().getAsJsonObject().get("subtitle");
                if (subtitle != null && !english.containsKey(subtitle.getAsString())) missing.add(subtitle.getAsString());
            }
        }
        assertTrue(missing.isEmpty(), "sounds.json subtitles with no en_us entry: " + missing);
    }

    /** Translations may reorder arguments with {@code %1$s}, but must use the same ones as English. */
    private static String compareArguments(String english, String translated) {
        Set<Integer> expected = new TreeSet<>();
        Set<Integer> actual = new TreeSet<>();
        String error = arguments(english, expected);
        if (error != null) return "English text is malformed (" + error + ")";
        error = arguments(translated, actual);
        if (error != null) return error;
        return expected.equals(actual) ? null : "uses arguments " + actual + " but English uses " + expected;
    }

    private static String arguments(String text, Set<Integer> into) {
        Matcher matcher = FORMAT.matcher(text);
        int implicit = 0;
        while (matcher.find()) {
            String type = matcher.group(2);
            if (type.equals("%")) continue;
            if (!type.equals("s")) return "unsupported format '" + matcher.group() + "'";
            into.add(matcher.group(1) != null ? Integer.parseInt(matcher.group(1)) - 1 : implicit++);
        }
        return null;
    }

    private static Map<String, String> read(Path file) throws IOException {
        Map<String, String> entries = new LinkedHashMap<>();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) entries.put(entry.getKey(), entry.getValue().getAsString());
        }
        return entries;
    }

    private static Path repositoryRoot() {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            if (Files.isRegularFile(dir.resolve(EN_US)) && Files.isDirectory(dir.resolve(TRANSLATIONS))) return dir;
        }
        throw new IllegalStateException("Could not find the repository root from " + Path.of("").toAbsolutePath());
    }
}
