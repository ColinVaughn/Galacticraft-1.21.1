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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static dev.galacticraft.mod.MixinConfigParityTest.repositoryRoot;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OldJarWarningTest {
    private static final String FABRIC = "fabric.mod.json";
    private static final String NEOFORGE = "META-INF/neoforge.mods.toml";

    @TempDir
    Path mods;

    private void jar(String file, String metadata, String content) throws IOException {
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(this.mods.resolve(file)))) {
            zip.putNextEntry(new ZipEntry(metadata));
            zip.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    @Test
    void findsOldJarsWhateverTheyAreCalled() throws IOException {
        this.jar("renamed.jar", FABRIC, "{\"id\": \"galacticraft\", \"name\": \"Galacticraft - Boobcat Edition\"}");
        this.jar("Galacticraft-neoforge-5.4.29.JAR", NEOFORGE, "modId = \"galacticraft\"\r\ndisplayName = \"Galacticraft - Boobcat Edition\"\r\n");
        assertEquals(List.of("Galacticraft-neoforge-5.4.29.JAR", "renamed.jar"), OldJarWarning.find(this.mods));
    }

    @Test
    void ignoresEverythingElse() throws IOException {
        this.jar("Galacticraft-Nova-fabric.jar", FABRIC, Files.readString(repositoryRoot().resolve("fabric/src/main/resources/fabric.mod.json")));
        this.jar("Galacticraft-Nova-neoforge.jar", NEOFORGE, Files.readString(repositoryRoot().resolve("neoforge/src/main/resources/META-INF/neoforge.mods.toml")));
        this.jar("addon.jar", FABRIC, "{\"name\": \"Addon\", \"description\": \"For \\\"Galacticraft - Boobcat Edition\\\"\"}");
        this.jar("old.jar.disabled", FABRIC, "{\"name\": \"Galacticraft - Boobcat Edition\"}");
        Files.writeString(this.mods.resolve("broken.jar"), "not a zip");
        assertEquals(List.of(), OldJarWarning.find(this.mods));
        assertEquals(List.of(), OldJarWarning.find(this.mods.resolve("missing")));
    }
}
