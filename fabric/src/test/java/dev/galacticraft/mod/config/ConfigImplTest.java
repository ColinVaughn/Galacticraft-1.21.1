/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.config;

import dev.galacticraft.mod.MixinConfigParityTest;
import dev.galacticraft.mod.content.block.entity.machine.RefineryFuelLogic;
import dev.galacticraft.mod.content.entity.vehicle.RocketFlightLogic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigImplTest {
    private static final File CONFIG_FILE = Path.of(".", ".test_config.json").toFile();

    @TempDir
    Path tempDir;

    @Test
    public void create() {
        new ConfigImpl(CONFIG_FILE);
        // constructor creates a new config (when it doesn't exist)
        assertTrue(CONFIG_FILE.exists());
    }

    @Test
    public void load() {
        writeConfig(
                """
                {
                    "debug_log": true
                }
                """
        );

        ConfigImpl config = new ConfigImpl(CONFIG_FILE);
        assertTrue(config.isDebugLogEnabled());
    }

    @Test
    public void modify() {
        ConfigImpl config = new ConfigImpl(CONFIG_FILE);
        config.setDebugLog(true);
        config.save();

        config.setDebugLog(false);
        config.load();

        // should load the saved value
        assertTrue(config.isDebugLogEnabled());
    }

    @Test
    public void invalidConfigDoesNotModify() {
        ConfigImpl config = new ConfigImpl(CONFIG_FILE);
        config.setDebugLog(true);

        byte[] randomData = new byte[64];
        new Random().nextBytes(randomData);
        writeConfig(Base64.getEncoder().encodeToString(randomData));
        assertDoesNotThrow(config::load); // shouldn't crash with invalid config file

        // the config should not have changed
        assertTrue(config.isDebugLogEnabled());
    }

    /**
     * The fuel-economy options exist so packs can soften the oil cost of a launch. Their defaults
     * must leave the shipped balance exactly as it was before they were configurable.
     */
    @Test
    public void fuelEconomyDefaultsMatchTheShippedBalance() {
        // A pristine file of its own: the shared one carries whatever the other tests wrote to it.
        File pristine = Path.of(".", ".test_config_defaults.json").toFile();
        assertTrue(!pristine.exists() || pristine.delete());
        try {
            ConfigImpl config = new ConfigImpl(pristine);
            assertEquals(RocketFlightLogic.DEFAULT_FUEL_TANK_CAPACITY_BUCKETS, config.rocketFuelTankCapacity());
            assertEquals(RocketFlightLogic.DEFAULT_BURN_TICKS_PER_BUCKET, config.rocketBurnTicksPerBucket());
            assertTrue(config.gc4RocketFuelMode());
            assertEquals(RefineryFuelLogic.DEFAULT_OIL_TO_FUEL_RATIO, config.refineryOilToFuelRatio());
        } finally {
            pristine.delete();
        }
    }

    @Test
    public void fuelEconomyOptionsLoadFromDisk() {
        writeConfig(
                """
                {
                    "rocket_fuel_tank_capacity": 40,
                    "rocket_burn_ticks_per_bucket": 150,
                    "refinery_oil_to_fuel_ratio": 2.5
                }
                """
        );

        ConfigImpl config = new ConfigImpl(CONFIG_FILE);
        assertEquals(40, config.rocketFuelTankCapacity());
        assertEquals(150, config.rocketBurnTicksPerBucket());
        assertTrue(config.gc4RocketFuelMode(), "configs without the new option use the enabled default");
        assertEquals(2.5, config.refineryOilToFuelRatio());
    }

    @Test
    public void fuelEconomyOptionsSurviveASaveAndReload() {
        ConfigImpl config = new ConfigImpl(CONFIG_FILE);
        config.setRocketFuelTankCapacity(64);
        config.setRocketBurnTicksPerBucket(200);
        config.setRefineryOilToFuelRatio(3.0);
        config.save();

        config.load();
        assertEquals(64, config.rocketFuelTankCapacity());
        assertEquals(200, config.rocketBurnTicksPerBucket());
        assertEquals(3.0, config.refineryOilToFuelRatio());
    }

    @Test
    void gc4RocketFuelModeLoadsAndSurvivesSaveAndReload() throws IOException {
        Path file = this.tempDir.resolve("gc4-fuel.json");
        Files.writeString(file, "{\"gc4_rocket_fuel_mode\": true}");
        ConfigImpl config = new ConfigImpl(file.toFile());
        assertTrue(config.gc4RocketFuelMode());
        config.setGc4RocketFuelMode(false);
        config.save();
        config.setGc4RocketFuelMode(true);
        config.load();
        assertEquals(false, config.gc4RocketFuelMode());
    }

    @Test
    void migratesLegacyMeteorDefaults() throws IOException {
        Path file = this.tempDir.resolve("galacticraft.json");
        Files.writeString(file, """
                {
                  "meteor_sporadic_interval": 9000,
                  "meteor_shower_mean_interval": 72000,
                  "meteor_shower_peak_multiplier": 60.0
                }
                """);

        ConfigImpl config = new ConfigImpl(file.toFile());

        assertEquals(1200, config.meteorSporadicInterval());
        assertEquals(144000, config.meteorShowerMeanInterval());
        assertEquals(12.0f, config.meteorShowerPeakMultiplier());
    }

    @Test
    void preservesCustomizedMeteorSettingsDuringMigration() throws IOException {
        Path file = this.tempDir.resolve("galacticraft.json");
        Files.writeString(file, """
                {
                  "meteor_sporadic_interval": 5000,
                  "meteor_shower_mean_interval": 90000,
                  "meteor_shower_peak_multiplier": 20.0
                }
                """);

        ConfigImpl config = new ConfigImpl(file.toFile());

        assertEquals(5000, config.meteorSporadicInterval());
        assertEquals(90000, config.meteorShowerMeanInterval());
        assertEquals(20.0f, config.meteorShowerPeakMultiplier());
    }

    @Test
    void everyOptionIsOnTheConfigScreen() throws IOException {
        String source = Files.readString(MixinConfigParityTest.repositoryRoot()
                .resolve("fabric/src/main/java/dev/galacticraft/mod/config/ConfigImpl.java"));
        int start = source.indexOf("class ConfigScreen");
        String fields = source.substring(0, start), screen = source.substring(start);
        List<String> missing = new ArrayList<>();
        for (Field field : ConfigImpl.class.getDeclaredFields()) {
            String name = field.getName();
            if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers()) || name.equals("configVersion")) continue;
            Matcher setter = Pattern.compile("void (set\\w+)\\([^)]*\\)\\s*\\{[^}]*\\b" + name + "\\s*=").matcher(fields);
            boolean shown = screen.contains("config." + name + " = ") || setter.find() && screen.contains("config::" + setter.group(1) + ")");
            if (!shown) missing.add(name);
        }
        assertTrue(missing.isEmpty(), "only in the config file: " + missing);
    }

    private static void writeConfig(String config) {
        try (FileWriter writer = new FileWriter(CONFIG_FILE, StandardCharsets.UTF_8)) {
            writer.write(config);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write test config", e);
        }
    }
}
