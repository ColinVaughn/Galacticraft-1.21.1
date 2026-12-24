/*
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
package dev.galacticraft.mod.client;

import dev.architectury.platform.Platform;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.util.Translations;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** The old and new jars share a mod id, so the loader silently loads the newest and ignores the other. */
public final class OldJarWarning {
    private static final String[] METADATA = {"fabric.mod.json", "META-INF/neoforge.mods.toml"};
    private static final Pattern OLD_NAME = Pattern.compile("\\b(?:name|displayName)\"?\\s*[:=]\\s*\"Galacticraft - Boobcat Edition\"");

    private static CompletableFuture<List<String>> search;
    private static boolean done;

    private OldJarWarning() {}

    public static void clientTick(Minecraft client) {
        if (done) return;
        if (search == null) search = CompletableFuture.supplyAsync(() -> find(Platform.getModsFolder()), Util.ioPool());
        if (!search.isDone() || client.getOverlay() != null || !(client.screen instanceof TitleScreen title)) return;
        done = true;
        List<String> jars = search.join();
        if (jars.isEmpty()) return;
        Constant.LOGGER.warn("Old Galacticraft jars in the mods folder: {}", jars);
        client.setScreen(new ConfirmScreen(open -> {
            if (open) Util.getPlatform().openPath(Platform.getModsFolder());
            else client.setScreen(title);
        }, Component.translatable(Translations.Ui.OLD_JAR_TITLE),
                Component.translatable(Translations.Ui.OLD_JAR_MESSAGE, String.join("\n", jars)),
                Component.translatable(Translations.Ui.OLD_JAR_OPEN_FOLDER), CommonComponents.GUI_CONTINUE));
    }

    static List<String> find(Path modsFolder) {
        List<String> found = new ArrayList<>();
        File[] jars = modsFolder.toFile().listFiles((folder, name) -> name.toLowerCase(Locale.ROOT).endsWith(".jar"));
        if (jars == null) return found;
        for (File jar : jars) {
            if (isOld(jar)) found.add(jar.getName());
        }
        found.sort(null);
        return found;
    }

    private static boolean isOld(File jar) {
        try (ZipFile zip = new ZipFile(jar)) {
            for (String metadata : METADATA) {
                ZipEntry entry = zip.getEntry(metadata);
                if (entry == null) continue;
                try (InputStream stream = zip.getInputStream(entry)) {
                    if (OLD_NAME.matcher(new String(stream.readAllBytes(), StandardCharsets.UTF_8)).find()) return true;
                }
            }
        } catch (IOException exception) {
            Constant.LOGGER.debug("Could not read {}", jar, exception);
        }
        return false;
    }
}
