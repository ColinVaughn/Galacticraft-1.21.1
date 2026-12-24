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

package dev.galacticraft.mod.config;

import com.google.gson.*;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.api.config.Config;
import dev.galacticraft.mod.api.config.HudPosition;
import dev.galacticraft.mod.content.block.entity.machine.RefineryFuelLogic;
import dev.galacticraft.mod.content.entity.vehicle.RocketFlightLogic;
import dev.galacticraft.mod.util.Translations;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import me.shedaniel.clothconfig2.gui.entries.FloatListEntry;
import me.shedaniel.clothconfig2.gui.entries.IntegerListEntry;
import me.shedaniel.clothconfig2.impl.builders.BooleanToggleBuilder;
import me.shedaniel.clothconfig2.impl.builders.DoubleFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.FloatFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.IntFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.LongFieldBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import dev.galacticraft.machinelib.api.transfer.FluidConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

public class ConfigImpl implements Config {
    private static final int CURRENT_CONFIG_VERSION = 2;
    private static final int LEGACY_METEOR_SPORADIC_INTERVAL = 9000;
    private static final int LEGACY_METEOR_SHOWER_MEAN_INTERVAL = 72000;
    private static final float LEGACY_METEOR_SHOWER_PEAK_MULTIPLIER = 60.0f;
    private static final int DEFAULT_METEOR_SPORADIC_INTERVAL = 1200;
    private static final int DEFAULT_METEOR_SHOWER_MEAN_INTERVAL = 144000;
    private static final float DEFAULT_METEOR_SHOWER_PEAK_MULTIPLIER = 12.0f;
    /** Matches the vanilla zombie's 20 against the evolved zombie's 25. */
    private static final float DEFAULT_EVOLVED_HEALTH_MULTIPLIER = 1.25f;
    private static final float MIN_EVOLVED_HEALTH_MULTIPLIER = 1.0f;
    private static final float MAX_EVOLVED_HEALTH_MULTIPLIER = 4.0f;

    public static final HudPosition DEFAULT_OXYGEN_HUD_POSITION = new HudPosition(HudPosition.Corner.TOP_RIGHT, 4, 4);

    private transient final Gson gson;
    private transient final File file;
    private int configVersion = 0;
    private boolean debugLog = false;
    private long wireMaxTransferPerTick = 128;
    private long heavyWireMaxTransferPerTick = 256;
    private long machineEnergyStorageSize = 30_000;
    private long energyStorageModuleStorageSize = 300_000;
    private long coalGeneratorEnergyProductionRate = 120; // /t
    private long solarPanelEnergyProductionRate = 44;
    private long circuitFabricatorEnergyConsumptionRate = 20;
    private long electricCompressorEnergyConsumptionRate = 75;
    private long electricFurnaceEnergyConsumptionRate = 20;
    private long electricArcFurnaceEnergyConsumptionRate = 20;
    private float electricArcFurnaceBonusChance = 0.25F;
    private long oxygenCollectorEnergyConsumptionRate = 10;
    private long oxygenCompressorEnergyConsumptionRate = 15;
    private long oxygenSealerEnergyConsumptionRate = 10;
    private long oxygenSealerOxygenConsumptionRate = 1000;
    private long oxygenSealerUnsealedOxygenConsumptionRate = 6000;
    private long maxSealingPower = 1024;
    private long refineryEnergyConsumptionRate = 60;
    private long fuelLoaderEnergyConsumptionRate = 15;
    private long foodCannerEnergyConsumptionRate = 15;
    private int astroMinerMax = 6;
    private boolean squareCannedFood = false;
    private HudPosition.Corner oxygenHudCorner = DEFAULT_OXYGEN_HUD_POSITION.corner();
    private int oxygenHudX = DEFAULT_OXYGEN_HUD_POSITION.x();
    private int oxygenHudY = DEFAULT_OXYGEN_HUD_POSITION.y();
    private long fluidCanisterCapacity = FluidConstants.BUCKET;
    private long smallOxygenTankCapacity = FluidConstants.BUCKET;
    private long mediumOxygenTankCapacity = 2 * FluidConstants.BUCKET;
    private long largeOxygenTankCapacity = 3 * FluidConstants.BUCKET;
    private long playerOxygenConsumptionRate = 5;
    private long wolfOxygenConsumptionRate = 3;
    private long catOxygenConsumptionRate = 2;
    private long parrotOxygenConsumptionRate = 1;
    private boolean cannotEatInNoAtmosphere = true;
    private boolean cannotEatWithMask = true;
    private boolean evolveMobsInSpace = true;
    private float evolvedHealthMultiplier = DEFAULT_EVOLVED_HEALTH_MULTIPLIER;
    private float meteorSpawnMultiplier = 1.0f;
    private boolean meteorsEnabled = true;
    private int meteorSporadicInterval = DEFAULT_METEOR_SPORADIC_INTERVAL;
    private int meteorShowerMeanInterval = DEFAULT_METEOR_SHOWER_MEAN_INTERVAL;
    private int meteorShowerMinDuration = 3600;
    private int meteorShowerMaxDuration = 9600;
    private float meteorShowerIntensity = 1.0f;
    private float meteorShowerPeakMultiplier = DEFAULT_METEOR_SHOWER_PEAK_MULTIPLIER;
    private int meteorMaxConcurrent = 12;
    private int meteorMaxCraterRadius = 12;
    private boolean meteorImpactBlockDamage = true;
    private java.util.List<String> meteorImpactBlockDamageExceptions = new java.util.ArrayList<>();
    private boolean meteorFragmentation = true;
    private boolean dustStormsEnabled = true;
    private int dustStormMeanInterval = 36000;
    private int dustStormMinDuration = 2400;
    private int dustStormMaxDuration = 6000;
    private float dustStormIntensity = 1.0f;
    private boolean dustStormDamage = true;
    private float dustStormSolarPenalty = 0.9f;
    private boolean volcanoEruptionsEnabled = true;
    private boolean telescopeRequiredForTravel = false;
    private float volcanoIntervalScale = 1.0f;
    private boolean volcanoBlockDamage = true;
    private boolean volcanoCameraShake = true;
    private boolean solarFlaresEnabled = true;
    private int solarFlareMeanInterval = 36000;
    private int solarFlareMinDuration = 2400;
    private int solarFlareMaxDuration = 6000;
    private float solarFlareIntensity = 1.0f;
    private boolean solarFlareDamage = true;
    private boolean machineDustEnabled = true;
    private boolean terrainDustEnabled = true;
    private float moonSurfaceShaderStrength = 1.0F;
    private boolean jupiterVolumetricClouds = true;
    private int jupiterCloudResolutionDivisor = 4;
    private double bossHealthMultiplier = 1.0;
    private int rocketFuelTankCapacity = RocketFlightLogic.DEFAULT_FUEL_TANK_CAPACITY_BUCKETS;
    private int rocketBurnTicksPerBucket = RocketFlightLogic.DEFAULT_BURN_TICKS_PER_BUCKET;
    private boolean gc4RocketFuelMode = true;
    private boolean seamlessSpaceTravel = false;
    private double refineryOilToFuelRatio = RefineryFuelLogic.DEFAULT_OIL_TO_FUEL_RATIO;
    private boolean enableGcHouston = true;
    private boolean enableCreativeGearInv = true;
    private boolean disableSpaceStationCreation = false;
    private java.util.List<String> spaceStationAllowedBodies = new java.util.ArrayList<>();
    private java.util.List<String> spaceStationSharedBodies = new java.util.ArrayList<>();

    public ConfigImpl(File file) {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .registerTypeAdapter(ConfigImpl.class, (InstanceCreator<ConfigImpl>) type -> this)
                .create();
        this.file = file;
        this.load();
    }

    @Override
    public boolean isDebugLogEnabled() {
        return this.debugLog;
    }

    public void setDebugLog(boolean flag) {
        this.debugLog = flag;
    }

    @Override
    public long wireTransferLimit() {
        return wireMaxTransferPerTick;
    }

    public void setWireTransferLimit(long amount) {
        this.wireMaxTransferPerTick = amount;
    }

    @Override
    public long heavyWireTransferLimit() {
        return heavyWireMaxTransferPerTick;
    }

    public void setHeavyWireTransferLimit(long amount) {
        this.heavyWireMaxTransferPerTick = amount;
    }

    @Override
    public long machineEnergyStorageSize() {
        return machineEnergyStorageSize;
    }

    public void setMachineEnergyStorageSize(long amount) {
        this.machineEnergyStorageSize = amount;
    }

    @Override
    public long energyStorageModuleStorageSize() {
        return energyStorageModuleStorageSize;
    }

    public void setEnergyStorageModuleStorageSize(long amount) {
        this.energyStorageModuleStorageSize = amount;
    }

    @Override
    public long coalGeneratorEnergyProductionRate() {
        return coalGeneratorEnergyProductionRate;
    }

    public void setCoalGeneratorEnergyProductionRate(long amount) {
        this.coalGeneratorEnergyProductionRate = amount;
    }

    @Override
    public long solarPanelEnergyProductionRate() {
        return solarPanelEnergyProductionRate;
    }

    public void setSolarPanelEnergyProductionRate(long amount) {
        this.solarPanelEnergyProductionRate = amount;
    }

    @Override
    public long circuitFabricatorEnergyConsumptionRate() {
        return circuitFabricatorEnergyConsumptionRate;
    }

    public void setCircuitFabricatorEnergyConsumptionRate(long amount) {
        this.circuitFabricatorEnergyConsumptionRate = amount;
    }

    @Override
    public long electricCompressorEnergyConsumptionRate() {
        return electricCompressorEnergyConsumptionRate;
    }

    public void setElectricCompressorEnergyConsumptionRate(long amount) {
        this.electricCompressorEnergyConsumptionRate = amount;
    }

    @Override
    public long electricFurnaceEnergyConsumptionRate() {
        return electricFurnaceEnergyConsumptionRate;
    }

    public void setElectricFurnaceEnergyConsumptionRate(long amount) {
        this.electricFurnaceEnergyConsumptionRate = amount;
    }

    @Override
    public long electricArcFurnaceEnergyConsumptionRate() {
        return electricArcFurnaceEnergyConsumptionRate;
    }

    public void setElectricArcFurnaceEnergyConsumptionRate(long amount) {
        this.electricArcFurnaceEnergyConsumptionRate = amount;
    }

    @Override
    public float electricArcFurnaceBonusChance() {
        return electricArcFurnaceBonusChance;
    }

    public void setElectricArcFurnaceBonusChance(float prob) {
        this.electricArcFurnaceBonusChance = prob;
    }

    @Override
    public long oxygenCollectorEnergyConsumptionRate() {
        return oxygenCollectorEnergyConsumptionRate;
    }

    public void setOxygenCollectorEnergyConsumptionRate(long amount) {
        this.oxygenCollectorEnergyConsumptionRate = amount;
    }

    @Override
    public long oxygenCompressorEnergyConsumptionRate() {
        return oxygenCompressorEnergyConsumptionRate;
    }

    public void setOxygenCompressorEnergyConsumptionRate(long amount) {
        this.oxygenCompressorEnergyConsumptionRate = amount;
    }

    @Override
    public long oxygenSealerEnergyConsumptionRate() {
        return oxygenSealerEnergyConsumptionRate;
    }

    public void setOxygenSealerEnergyConsumptionRate(long amount) {
        this.oxygenSealerEnergyConsumptionRate = amount;
    }

    @Override
    public long oxygenSealerOxygenConsumptionRate() {
        return oxygenSealerOxygenConsumptionRate;
    }

    public void setOxygenSealerOxygenConsumptionRate(long amount) {
        this.oxygenSealerOxygenConsumptionRate = amount;
    }

    @Override
    public long oxygenSealerUnsealedOxygenConsumptionRate() {
        return oxygenSealerUnsealedOxygenConsumptionRate;
    }

    public void setOxygenSealerUnsealedOxygenConsumptionRate(long amount) {
        this.oxygenSealerUnsealedOxygenConsumptionRate = amount;
    }

    @Override
    public long maxSealingPower() {
        return maxSealingPower;
    }

    public void setMaxSealingPower(long amount) {
        this.maxSealingPower = amount;
    }

    @Override
    public long refineryEnergyConsumptionRate() {
        return refineryEnergyConsumptionRate;
    }

    public void setRefineryEnergyConsumptionRate(long amount) {
        this.refineryEnergyConsumptionRate = amount;
    }

    @Override
    public long fuelLoaderEnergyConsumptionRate() {
        return fuelLoaderEnergyConsumptionRate;
    }

    public void setFuelLoaderEnergyConsumptionRate(long amount) {
        this.fuelLoaderEnergyConsumptionRate = amount;
    }

    @Override
    public long foodCannerEnergyConsumptionRate() {
        return foodCannerEnergyConsumptionRate;
    }

    @Override
    public int astroMinerMax() {
        return astroMinerMax;
    }

    public void setAstroMinerMax(int amount) {
        this.astroMinerMax = amount;
    }

    public void setFoodCannerEnergyConsumptionRate(long amount) {
        this.foodCannerEnergyConsumptionRate = amount;
    }

    @Override
    public boolean squareCannedFood() {
        return this.squareCannedFood;
    }

    @Override
    public HudPosition oxygenHudPosition() {
        // Gson reads an unknown corner name as null.
        HudPosition.Corner corner = this.oxygenHudCorner != null ? this.oxygenHudCorner : DEFAULT_OXYGEN_HUD_POSITION.corner();
        return new HudPosition(corner, this.oxygenHudX, this.oxygenHudY);
    }

    public void setOxygenHudPosition(HudPosition position) {
        this.oxygenHudCorner = position.corner();
        this.oxygenHudX = position.x();
        this.oxygenHudY = position.y();
    }

    public void setSquareCannedFood(boolean squareCannedFood) {
        boolean reload = this.squareCannedFood != squareCannedFood;
        this.squareCannedFood = squareCannedFood;
        if (reload) {
            Constant.LOGGER.info("Reload resource packs");
            Minecraft.getInstance().reloadResourcePacks();
        }
    }

    @Override
    public long fluidCanisterCapacity() {
        return this.fluidCanisterCapacity;
    }

    public void setFluidCanisterCapacity(long capacity) {
        this.fluidCanisterCapacity = capacity;
    }

    @Override
    public long smallOxygenTankCapacity() {
        return this.smallOxygenTankCapacity;
    }

    public void setSmallOxygenTankCapacity(long capacity) {
        this.smallOxygenTankCapacity = capacity;
    }

    @Override
    public long mediumOxygenTankCapacity() {
        return this.mediumOxygenTankCapacity;
    }

    public void setMediumOxygenTankCapacity(long capacity) {
        this.mediumOxygenTankCapacity = capacity;
    }

    @Override
    public long largeOxygenTankCapacity() {
        return this.largeOxygenTankCapacity;
    }

    public void setLargeOxygenTankCapacity(long capacity) {
        this.largeOxygenTankCapacity = capacity;
    }

    @Override
    public long playerOxygenConsumptionRate() {
        return this.playerOxygenConsumptionRate;
    }

    public void setPlayerOxygenConsumptionRate(long amount) {
        this.playerOxygenConsumptionRate = amount;
    }

    @Override
    public long wolfOxygenConsumptionRate() {
        return this.wolfOxygenConsumptionRate;
    }

    public void setWolfOxygenConsumptionRate(long amount) {
        this.wolfOxygenConsumptionRate = amount;
    }

    @Override
    public long catOxygenConsumptionRate() {
        return this.catOxygenConsumptionRate;
    }

    public void setCatOxygenConsumptionRate(long amount) {
        this.catOxygenConsumptionRate = amount;
    }

    @Override
    public long parrotOxygenConsumptionRate() {
        return this.parrotOxygenConsumptionRate;
    }

    public void setParrotOxygenConsumptionRate(long amount) {
        this.parrotOxygenConsumptionRate = amount;
    }

    @Override
    public boolean cannotEatInNoAtmosphere() {
        return this.cannotEatInNoAtmosphere;
    }

    public void setCannotEatInNoAtmosphere(boolean cannotEatInNoAtmosphere) {
        this.cannotEatInNoAtmosphere = cannotEatInNoAtmosphere;
    }

    @Override
    public boolean cannotEatWithMask() {
        return this.cannotEatWithMask;
    }

    public void setCannotEatWithMask(boolean cannotEatWithMask) {
        this.cannotEatWithMask = cannotEatWithMask;
    }

    @Override
    public boolean evolveMobsInSpace() {
        return this.evolveMobsInSpace;
    }

    public void setEvolveMobsInSpace(boolean evolveMobsInSpace) {
        this.evolveMobsInSpace = evolveMobsInSpace;
    }

    @Override
    public float evolvedHealthMultiplier() {
        // Clamped on read as well, so a hand-edited file cannot shrink mobs or make them absurd.
        return Mth.clamp(this.evolvedHealthMultiplier, MIN_EVOLVED_HEALTH_MULTIPLIER, MAX_EVOLVED_HEALTH_MULTIPLIER);
    }

    public void setEvolvedHealthMultiplier(float evolvedHealthMultiplier) {
        this.evolvedHealthMultiplier = evolvedHealthMultiplier;
    }

    @Override
    public float meteorSpawnMultiplier() {
        return this.meteorSpawnMultiplier;
    }

    public void setMeteorSpawnMultiplier(float meteorSpawnMultiplier) {
        this.meteorSpawnMultiplier = meteorSpawnMultiplier;
    }

    @Override
    public boolean meteorsEnabled() {
        return this.meteorsEnabled;
    }

    public void setMeteorsEnabled(boolean meteorsEnabled) {
        this.meteorsEnabled = meteorsEnabled;
    }

    @Override
    public int meteorSporadicInterval() {
        return this.meteorSporadicInterval;
    }

    public void setMeteorSporadicInterval(int meteorSporadicInterval) {
        this.meteorSporadicInterval = meteorSporadicInterval;
    }

    @Override
    public int meteorShowerMeanInterval() {
        return this.meteorShowerMeanInterval;
    }

    public void setMeteorShowerMeanInterval(int meteorShowerMeanInterval) {
        this.meteorShowerMeanInterval = meteorShowerMeanInterval;
    }

    @Override
    public int meteorShowerMinDuration() {
        return this.meteorShowerMinDuration;
    }

    public void setMeteorShowerMinDuration(int meteorShowerMinDuration) {
        this.meteorShowerMinDuration = meteorShowerMinDuration;
    }

    @Override
    public int meteorShowerMaxDuration() {
        return this.meteorShowerMaxDuration;
    }

    public void setMeteorShowerMaxDuration(int meteorShowerMaxDuration) {
        this.meteorShowerMaxDuration = meteorShowerMaxDuration;
    }

    @Override
    public float meteorShowerIntensity() {
        return this.meteorShowerIntensity;
    }

    public void setMeteorShowerIntensity(float meteorShowerIntensity) {
        this.meteorShowerIntensity = meteorShowerIntensity;
    }

    @Override
    public float meteorShowerPeakMultiplier() {
        return this.meteorShowerPeakMultiplier;
    }

    public void setMeteorShowerPeakMultiplier(float meteorShowerPeakMultiplier) {
        this.meteorShowerPeakMultiplier = meteorShowerPeakMultiplier;
    }

    @Override
    public int meteorMaxConcurrent() {
        return this.meteorMaxConcurrent;
    }

    public void setMeteorMaxConcurrent(int meteorMaxConcurrent) {
        this.meteorMaxConcurrent = meteorMaxConcurrent;
    }

    @Override
    public int meteorMaxCraterRadius() {
        return this.meteorMaxCraterRadius;
    }

    public void setMeteorMaxCraterRadius(int meteorMaxCraterRadius) {
        this.meteorMaxCraterRadius = meteorMaxCraterRadius;
    }

    @Override
    public boolean meteorImpactBlockDamage() {
        return this.meteorImpactBlockDamage;
    }

    public void setMeteorImpactBlockDamage(boolean meteorImpactBlockDamage) {
        this.meteorImpactBlockDamage = meteorImpactBlockDamage;
    }

    @Override
    public java.util.List<String> meteorImpactBlockDamageExceptions() {
        return this.meteorImpactBlockDamageExceptions != null
                ? this.meteorImpactBlockDamageExceptions : java.util.Collections.emptyList();
    }

    public void setMeteorImpactBlockDamageExceptions(java.util.List<String> meteorImpactBlockDamageExceptions) {
        this.meteorImpactBlockDamageExceptions = new java.util.ArrayList<>(meteorImpactBlockDamageExceptions);
    }

    @Override
    public boolean meteorFragmentation() {
        return this.meteorFragmentation;
    }

    public void setMeteorFragmentation(boolean meteorFragmentation) {
        this.meteorFragmentation = meteorFragmentation;
    }

    @Override
    public boolean dustStormsEnabled() {
        return this.dustStormsEnabled;
    }

    public void setDustStormsEnabled(boolean dustStormsEnabled) {
        this.dustStormsEnabled = dustStormsEnabled;
    }

    @Override
    public int dustStormMeanInterval() {
        return this.dustStormMeanInterval;
    }

    public void setDustStormMeanInterval(int dustStormMeanInterval) {
        this.dustStormMeanInterval = dustStormMeanInterval;
    }

    @Override
    public int dustStormMinDuration() {
        return this.dustStormMinDuration;
    }

    public void setDustStormMinDuration(int dustStormMinDuration) {
        this.dustStormMinDuration = dustStormMinDuration;
    }

    @Override
    public int dustStormMaxDuration() {
        return this.dustStormMaxDuration;
    }

    public void setDustStormMaxDuration(int dustStormMaxDuration) {
        this.dustStormMaxDuration = dustStormMaxDuration;
    }

    @Override
    public float dustStormIntensity() {
        return this.dustStormIntensity;
    }

    public void setDustStormIntensity(float dustStormIntensity) {
        this.dustStormIntensity = dustStormIntensity;
    }

    @Override
    public boolean dustStormDamage() {
        return this.dustStormDamage;
    }

    public void setDustStormDamage(boolean dustStormDamage) {
        this.dustStormDamage = dustStormDamage;
    }

    @Override
    public float dustStormSolarPenalty() {
        return this.dustStormSolarPenalty;
    }

    public void setDustStormSolarPenalty(float dustStormSolarPenalty) {
        this.dustStormSolarPenalty = dustStormSolarPenalty;
    }

    @Override
    public boolean volcanoEruptionsEnabled() {
        return this.volcanoEruptionsEnabled;
    }

    @Override
    public boolean telescopeRequiredForTravel() {
        return this.telescopeRequiredForTravel;
    }

    public void setTelescopeRequiredForTravel(boolean telescopeRequiredForTravel) {
        this.telescopeRequiredForTravel = telescopeRequiredForTravel;
    }

    public void setVolcanoEruptionsEnabled(boolean volcanoEruptionsEnabled) {
        this.volcanoEruptionsEnabled = volcanoEruptionsEnabled;
    }

    @Override
    public float volcanoIntervalScale() {
        return this.volcanoIntervalScale;
    }

    public void setVolcanoIntervalScale(float volcanoIntervalScale) {
        this.volcanoIntervalScale = volcanoIntervalScale;
    }

    @Override
    public boolean volcanoBlockDamage() {
        return this.volcanoBlockDamage;
    }

    public void setVolcanoBlockDamage(boolean volcanoBlockDamage) {
        this.volcanoBlockDamage = volcanoBlockDamage;
    }

    @Override
    public boolean volcanoCameraShake() {
        return this.volcanoCameraShake;
    }

    public void setVolcanoCameraShake(boolean volcanoCameraShake) {
        this.volcanoCameraShake = volcanoCameraShake;
    }

    @Override
    public boolean solarFlaresEnabled() {
        return this.solarFlaresEnabled;
    }

    public void setSolarFlaresEnabled(boolean solarFlaresEnabled) {
        this.solarFlaresEnabled = solarFlaresEnabled;
    }

    @Override
    public int solarFlareMeanInterval() {
        return this.solarFlareMeanInterval;
    }

    public void setSolarFlareMeanInterval(int solarFlareMeanInterval) {
        this.solarFlareMeanInterval = solarFlareMeanInterval;
    }

    @Override
    public int solarFlareMinDuration() {
        return this.solarFlareMinDuration;
    }

    public void setSolarFlareMinDuration(int solarFlareMinDuration) {
        this.solarFlareMinDuration = solarFlareMinDuration;
    }

    @Override
    public int solarFlareMaxDuration() {
        return this.solarFlareMaxDuration;
    }

    public void setSolarFlareMaxDuration(int solarFlareMaxDuration) {
        this.solarFlareMaxDuration = solarFlareMaxDuration;
    }

    @Override
    public float solarFlareIntensity() {
        return this.solarFlareIntensity;
    }

    public void setSolarFlareIntensity(float solarFlareIntensity) {
        this.solarFlareIntensity = solarFlareIntensity;
    }

    @Override
    public boolean solarFlareDamage() {
        return this.solarFlareDamage;
    }

    public void setSolarFlareDamage(boolean solarFlareDamage) {
        this.solarFlareDamage = solarFlareDamage;
    }

    @Override
    public boolean machineDustEnabled() {
        return this.machineDustEnabled;
    }

    public void setMachineDustEnabled(boolean machineDustEnabled) {
        this.machineDustEnabled = machineDustEnabled;
    }

    @Override
    public boolean terrainDustEnabled() {
        return this.terrainDustEnabled;
    }

    public void setTerrainDustEnabled(boolean terrainDustEnabled) {
        this.terrainDustEnabled = terrainDustEnabled;
    }

    @Override
    public float moonSurfaceShaderStrength() {
        return Float.isFinite(this.moonSurfaceShaderStrength)
                ? Mth.clamp(this.moonSurfaceShaderStrength, 0.0F, 1.0F) : 1.0F;
    }

    @Override
    public boolean jupiterVolumetricClouds() { return this.jupiterVolumetricClouds; }

    @Override
    public int jupiterCloudResolutionDivisor() { return Mth.clamp(this.jupiterCloudResolutionDivisor, 2, 4); }

    @Override
    public double bossHealthMultiplier() {
        return this.bossHealthMultiplier;
    }

    public void setBossHealthMultiplier(double bossHealthMultiplier) {
        this.bossHealthMultiplier = bossHealthMultiplier;
    }

    @Override
    public int rocketFuelTankCapacity() {
        return this.rocketFuelTankCapacity;
    }

    public void setRocketFuelTankCapacity(int rocketFuelTankCapacity) {
        this.rocketFuelTankCapacity = rocketFuelTankCapacity;
    }

    @Override
    public boolean gc4RocketFuelMode() {
        return this.gc4RocketFuelMode;
    }

    @Override
    public boolean seamlessSpaceTravel() { return seamlessSpaceTravel; }

    public void setSeamlessSpaceTravel(boolean enabled) { seamlessSpaceTravel = enabled; }

    public void setGc4RocketFuelMode(boolean enabled) {
        this.gc4RocketFuelMode = enabled;
    }

    @Override
    public int rocketBurnTicksPerBucket() {
        return this.rocketBurnTicksPerBucket;
    }

    public void setRocketBurnTicksPerBucket(int rocketBurnTicksPerBucket) {
        this.rocketBurnTicksPerBucket = rocketBurnTicksPerBucket;
    }

    @Override
    public double refineryOilToFuelRatio() {
        return this.refineryOilToFuelRatio;
    }

    public void setRefineryOilToFuelRatio(double refineryOilToFuelRatio) {
        this.refineryOilToFuelRatio = refineryOilToFuelRatio;
    }

    @Override
    public boolean enableGcHouston() {
        return this.enableGcHouston;
    }

    public void setEnableGcHouston(boolean enableGcHouston) {
        this.enableGcHouston = enableGcHouston;
    }

    @Override
    public boolean enableCreativeGearInv() {
        return this.enableCreativeGearInv;
    }

    public void setCreativeGearInv(boolean enableCreativeGearInv) {
        this.enableCreativeGearInv = enableCreativeGearInv;
    }

    @Override
    public boolean disableSpaceStationCreation() {
        return this.disableSpaceStationCreation;
    }

    public void setDisableSpaceStationCreation(boolean disableSpaceStationCreation) {
        this.disableSpaceStationCreation = disableSpaceStationCreation;
    }

    @Override
    public java.util.List<String> spaceStationAllowedBodies() {
        return this.spaceStationAllowedBodies != null ? this.spaceStationAllowedBodies : java.util.Collections.emptyList();
    }

    public void setSpaceStationAllowedBodies(java.util.List<String> spaceStationAllowedBodies) {
        this.spaceStationAllowedBodies = new java.util.ArrayList<>(spaceStationAllowedBodies);
    }

    @Override
    public java.util.List<String> spaceStationSharedBodies() {
        return this.spaceStationSharedBodies != null ? this.spaceStationSharedBodies : java.util.Collections.emptyList();
    }

    public void setSpaceStationSharedBodies(java.util.List<String> spaceStationSharedBodies) {
        this.spaceStationSharedBodies = new java.util.ArrayList<>(spaceStationSharedBodies);
    }

    public void load() {
        if (!this.file.exists()) {
            this.file.getParentFile().mkdirs();
            Constant.LOGGER.info("Failed to find config file, creating one.");
            this.save();
        }

        try (FileReader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            this.gson.fromJson(reader, ConfigImpl.class);
            this.migrateConfig();
            this.save();
        } catch (IOException | JsonSyntaxException e) {
            Constant.LOGGER.error("Failed to load config.", e);
        }
    }

    private void migrateConfig() {
        if (this.configVersion >= CURRENT_CONFIG_VERSION) return;

        if (this.meteorSporadicInterval == LEGACY_METEOR_SPORADIC_INTERVAL) {
            this.meteorSporadicInterval = DEFAULT_METEOR_SPORADIC_INTERVAL;
        }
        if (this.meteorShowerMeanInterval == LEGACY_METEOR_SHOWER_MEAN_INTERVAL) {
            this.meteorShowerMeanInterval = DEFAULT_METEOR_SHOWER_MEAN_INTERVAL;
        }
        if (Float.compare(this.meteorShowerPeakMultiplier, LEGACY_METEOR_SHOWER_PEAK_MULTIPLIER) == 0) {
            this.meteorShowerPeakMultiplier = DEFAULT_METEOR_SHOWER_PEAK_MULTIPLIER;
        }
        this.configVersion = CURRENT_CONFIG_VERSION;
    }

    @Override
    public void save() {
        try (FileWriter writer = new FileWriter(this.file, StandardCharsets.UTF_8)) {
            this.gson.toJson(this, writer);
        } catch (IOException e) {
            Constant.LOGGER.error("Failed to save config.", e);
        }
    }

    public static class ConfigScreen {
        public static final ConfigScreen INSTANCE = new ConfigScreen();

        private ConfigScreen() {
        }

        public Screen create(Screen parent) {
            ConfigImpl config = (ConfigImpl) Galacticraft.CONFIG;

            ConfigBuilder b = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.translatable(Translations.Config.TITLE))
                    .setSavingRunnable(config::save);

            Font font = Minecraft.getInstance().font;
            final int maxLabelWidth = Math.max(80, Minecraft.getInstance().getWindow().getGuiScaledWidth() - 240);;

            // Use for normal Labels under a category.
            Function<String, Component> label =
                    key -> ellipsize(Component.translatable(key), font, maxLabelWidth);

            // Use for labels under a subcategory.
            Function<String, Component> labelSub =
                    key -> ellipsize(Component.translatable(key), font, maxLabelWidth - 15);

            // Use for tooltips with description e.g. (name, description)
            BiFunction<String, String, Component> tooltipWithDesc =
                    (id, optDescId) -> buildTooltip(
                            Component.translatable(id),
                            font,
                            maxLabelWidth,
                            (optDescId != null && !optDescId.isEmpty())
                                    ? Component.translatable(optDescId)
                                    : null
                    );

            // Use for configs with no description e.g. (name)
            Function<String, Component> tooltipSingular =
                    id -> tooltipWithDesc.apply(id, null);

            // Same but for subcategories
            BiFunction<String, String, Component> tooltipWithDescSub =
                    (id, optDescId) -> buildTooltip(
                            Component.translatable(id),
                            font,
                            maxLabelWidth - 15,
                            (optDescId != null && !optDescId.isEmpty())
                                    ? Component.translatable(optDescId)
                                    : null
                    );

            // Same but for subcategories
            Function<String, Component> tooltipSingularSub =
                    id -> tooltipWithDescSub.apply(id, null);

            // Debug configuration
            ConfigCategory dB = b.getOrCreateCategory(Component.translatable(Translations.Config.DEBUG));

            dB.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.DEBUG_LOGGING),
                    config.isDebugLogEnabled())
                    .setTooltip(tooltipSingular.apply(Translations.Config.RESET))
                    .setSaveConsumer(config::setDebugLog)
                    .setDefaultValue(false)
                    .build()
            );

            // Wires configuration

            SubCategoryBuilder wires = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.WIRES));

            wires.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.WIRE_ENERGY_TRANSFER_LIMIT),
                    config.wireTransferLimit())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.WIRE_ENERGY_TRANSFER_LIMIT))
                    .setSaveConsumer(config::setWireTransferLimit)
                    .setDefaultValue(128)
                    .build()
            );

            wires.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.HEAVY_WIRE_ENERGY_TRANSFER_LIMIT),
                    config.heavyWireTransferLimit())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.HEAVY_WIRE_ENERGY_TRANSFER_LIMIT))
                    .setSaveConsumer(config::setHeavyWireTransferLimit)
                    .setDefaultValue(256)
                    .build()
            );

            // Machines configuration

            SubCategoryBuilder machines = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.MACHINES));

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.ENERGY_STORAGE_SIZE),
                    config.machineEnergyStorageSize())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.ENERGY_STORAGE_SIZE))
                    .setSaveConsumer(config::setMachineEnergyStorageSize)
                    .setDefaultValue(30_000)
                    .requireRestart()
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.ENERGY_STORAGE_MODULE_STORAGE_SIZE),
                    config.energyStorageModuleStorageSize())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.ENERGY_STORAGE_MODULE_STORAGE_SIZE))
                    .setSaveConsumer(config::setEnergyStorageModuleStorageSize)
                    .setDefaultValue(300_000)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.COAL_GENERATOR_ENERGY_PRODUCTION_RATE),
                    config.coalGeneratorEnergyProductionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.COAL_GENERATOR_ENERGY_PRODUCTION_RATE))
                    .setSaveConsumer(config::setCoalGeneratorEnergyProductionRate)
                    .setDefaultValue(120)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.SOLAR_PANEL_ENERGY_PRODUCTION_RATE),
                    config.solarPanelEnergyProductionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.SOLAR_PANEL_ENERGY_PRODUCTION_RATE))
                    .setSaveConsumer(config::setSolarPanelEnergyProductionRate)
                    .setDefaultValue(44)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.CIRCUIT_FABRICATOR_ENERGY_CONSUMPTION_RATE),
                    config.circuitFabricatorEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.CIRCUIT_FABRICATOR_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setCircuitFabricatorEnergyConsumptionRate)
                    .setDefaultValue(20)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.ELECTRIC_COMPRESSOR_ENERGY_CONSUMPTION_RATE),
                    config.electricCompressorEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.ELECTRIC_COMPRESSOR_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setElectricCompressorEnergyConsumptionRate)
                    .setDefaultValue(75)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.ELECTRIC_FURNACE_ENERGY_CONSUMPTION_RATE),
                    config.electricFurnaceEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.ELECTRIC_FURNACE_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setElectricFurnaceEnergyConsumptionRate)
                    .setDefaultValue(20)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.ELECTRIC_ARC_FURNACE_ENERGY_CONSUMPTION_RATE),
                    config.electricArcFurnaceEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.ELECTRIC_ARC_FURNACE_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setElectricArcFurnaceEnergyConsumptionRate)
                    .setDefaultValue(20)
                    .build()
            );

            machines.add(new FloatFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.ELECTRIC_ARC_FURNACE_BONUS_CHANCE),
                    config.electricArcFurnaceBonusChance())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.ELECTRIC_ARC_FURNACE_BONUS_CHANCE))
                    .setSaveConsumer(config::setElectricArcFurnaceBonusChance)
                    .setDefaultValue(0.25F)
                    .setMin(0.0F)
                    .setMax(1.0F)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.OXYGEN_COLLECTOR_ENERGY_CONSUMPTION_RATE),
                    config.oxygenCollectorEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.OXYGEN_COLLECTOR_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setOxygenCollectorEnergyConsumptionRate)
                    .setDefaultValue(10)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.OXYGEN_COMPRESSOR_ENERGY_CONSUMPTION_RATE),
                    config.oxygenCompressorEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.OXYGEN_COMPRESSOR_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setOxygenCompressorEnergyConsumptionRate)
                    .setDefaultValue(15)
                    .requireRestart()
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.OXYGEN_SEALER_ENERGY_CONSUMPTION_RATE),
                    config.oxygenSealerEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.OXYGEN_SEALER_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setOxygenSealerEnergyConsumptionRate)
                    .setDefaultValue(10)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.OXYGEN_SEALER_OXYGEN_CONSUMPTION_RATE),
                    config.oxygenSealerOxygenConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.OXYGEN_SEALER_OXYGEN_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setOxygenSealerOxygenConsumptionRate)
                    .setDefaultValue(1000)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.OXYGEN_SEALER_UNSEALED_OXYGEN_CONSUMPTION_RATE),
                    config.oxygenSealerUnsealedOxygenConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.OXYGEN_SEALER_UNSEALED_OXYGEN_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setOxygenSealerUnsealedOxygenConsumptionRate)
                    .setDefaultValue(6000)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.MAX_SEALING_POWER),
                    config.maxSealingPower())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.MAX_SEALING_POWER))
                    .setSaveConsumer(config::setMaxSealingPower)
                    .setDefaultValue(1024)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.REFINERY_ENERGY_CONSUMPTION_RATE),
                    config.refineryEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.REFINERY_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setRefineryEnergyConsumptionRate)
                    .setDefaultValue(60)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.FUEL_LOADER_ENERGY_CONSUMPTION_RATE),
                    config.fuelLoaderEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.FUEL_LOADER_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setFuelLoaderEnergyConsumptionRate)
                    .setDefaultValue(15)
                    .build()
            );

            machines.add(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    labelSub.apply(Translations.Config.FOOD_CANNER_ENERGY_CONSUMPTION_RATE),
                    config.foodCannerEnergyConsumptionRate())
                    .setTooltip(tooltipSingularSub.apply(Translations.Config.FOOD_CANNER_ENERGY_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setFoodCannerEnergyConsumptionRate)
                    .setDefaultValue(15)
                    .requireRestart()
                    .build()
            );

            b.getOrCreateCategory(Component.translatable(Translations.Config.ENERGY)).addEntry(wires.build()).addEntry(machines.build());

            // Client configuration

            ConfigCategory client = b.getOrCreateCategory(Component.translatable(Translations.Config.CLIENT));

            client.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.SQUARE_CANNED_FOOD),
                    config.squareCannedFood())
                    .setTooltip(tooltipSingular.apply(Translations.Config.SQUARE_CANNED_FOOD))
                    .setSaveConsumer(config::setSquareCannedFood)
                    .setDefaultValue(false)
                    .build()
            );

            client.addEntry(ConfigEntryBuilder.create().startEnumSelector(
                    label.apply(Translations.Config.OXYGEN_HUD_CORNER),
                    HudPosition.Corner.class,
                    config.oxygenHudPosition().corner())
                    .setEnumNameProvider(corner -> Component.translatable(Translations.Config.OXYGEN_HUD_CORNER + "." + corner.name().toLowerCase(java.util.Locale.ROOT)))
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.OXYGEN_HUD_CORNER, Translations.Config.OXYGEN_HUD_CORNER_DESC))
                    .setSaveConsumer(corner -> config.oxygenHudCorner = corner)
                    .setDefaultValue(DEFAULT_OXYGEN_HUD_POSITION.corner())
                    .build()
            );

            client.addEntry(ConfigEntryBuilder.create().startIntField(
                    label.apply(Translations.Config.OXYGEN_HUD_X),
                    config.oxygenHudX)
                    .setTooltip(tooltipSingular.apply(Translations.Config.OXYGEN_HUD_X))
                    .setSaveConsumer(x -> config.oxygenHudX = x)
                    .setDefaultValue(DEFAULT_OXYGEN_HUD_POSITION.x())
                    .setMin(0)
                    .build()
            );

            client.addEntry(ConfigEntryBuilder.create().startIntField(
                    label.apply(Translations.Config.OXYGEN_HUD_Y),
                    config.oxygenHudY)
                    .setTooltip(tooltipSingular.apply(Translations.Config.OXYGEN_HUD_Y))
                    .setSaveConsumer(y -> config.oxygenHudY = y)
                    .setDefaultValue(DEFAULT_OXYGEN_HUD_POSITION.y())
                    .setMin(0)
                    .build()
            );

            client.addEntry(decimal(Translations.Config.MOON_SURFACE_SHADER_STRENGTH, label, tooltipWithDesc,
                    config.moonSurfaceShaderStrength(), value -> config.moonSurfaceShaderStrength = value, 1.0F, 0.0F, 1.0F));
            client.addEntry(toggle(Translations.Config.JUPITER_VOLUMETRIC_CLOUDS, label, tooltipWithDesc,
                    config.jupiterVolumetricClouds, value -> config.jupiterVolumetricClouds = value, true));
            client.addEntry(integer(Translations.Config.JUPITER_CLOUD_RESOLUTION_DIVISOR, label, tooltipWithDesc,
                    config.jupiterCloudResolutionDivisor(), value -> config.jupiterCloudResolutionDivisor = value, 4, 2, 4));
            client.addEntry(toggle(Translations.Config.VOLCANO_CAMERA_SHAKE, label, tooltipWithDesc,
                    config.volcanoCameraShake, value -> config.volcanoCameraShake = value, true));

            // Skybox configuration

            SubCategoryBuilder skybox = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.SKYBOX));

            // Creative configuration

            SubCategoryBuilder creative = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.CREATIVE));

            creative.add(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    Component.translatable(Translations.Config.ENABLE_CREATIVE_GEARINV),
                    config.enableCreativeGearInv)
                    .setSaveConsumer(config::setCreativeGearInv)
                    .setDefaultValue(true)
                    .build()
            );

            ConfigCategory misc = b.getOrCreateCategory(Component.translatable(Translations.Config.MISC));

            misc.addEntry(creative.build());

            misc.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.DISABLE_SPACE_STATION_CREATION),
                    config.disableSpaceStationCreation())
                    .setTooltip(tooltipSingular.apply(Translations.Config.DISABLE_SPACE_STATION_CREATION))
                    .setSaveConsumer(config::setDisableSpaceStationCreation)
                    .setDefaultValue(false)
                    .build()
            );

            misc.addEntry(ConfigEntryBuilder.create().startStrList(
                    label.apply(Translations.Config.SPACE_STATION_ALLOWED_BODIES),
                    config.spaceStationAllowedBodies())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.SPACE_STATION_ALLOWED_BODIES, Translations.Config.SPACE_STATION_ALLOWED_BODIES_DESC))
                    .setSaveConsumer(config::setSpaceStationAllowedBodies)
                    .setDefaultValue(java.util.Collections.emptyList())
                    .build()
            );

            misc.addEntry(ConfigEntryBuilder.create().startStrList(
                    label.apply(Translations.Config.SPACE_STATION_SHARED_BODIES),
                    config.spaceStationSharedBodies())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.SPACE_STATION_SHARED_BODIES, Translations.Config.SPACE_STATION_SHARED_BODIES_DESC))
                    .setSaveConsumer(config::setSpaceStationSharedBodies)
                    .setDefaultValue(java.util.Collections.emptyList())
                    .build()
            );

            misc.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.FLUID_CANISTER_CAPACITY),
                    config.fluidCanisterCapacity())
                    .setTooltip(tooltipSingular.apply(Translations.Config.FLUID_CANISTER_CAPACITY))
                    .setSaveConsumer(config::setFluidCanisterCapacity)
                    .setDefaultValue(FluidConstants.BUCKET)
                    .setMin(0)
                    .setMax(Long.MAX_VALUE)
                    .build()
            );

            misc.addEntry(integer(Translations.Config.ASTRO_MINER_MAX, label, tooltipWithDesc,
                    config.astroMinerMax, value -> config.astroMinerMax = value, 6, 0, Integer.MAX_VALUE));

            // Life support configuration

            ConfigCategory lifeSupport = b.getOrCreateCategory(Component.translatable(Translations.Config.LIFE_SUPPORT));

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.SMALL_OXYGEN_TANK_CAPACITY),
                    config.smallOxygenTankCapacity())
                    .setTooltip(tooltipSingular.apply(Translations.Config.SMALL_OXYGEN_TANK_CAPACITY))
                    .setSaveConsumer(config::setSmallOxygenTankCapacity)
                    .setDefaultValue(FluidConstants.BUCKET)
                    .setMin(0)
                    .setMax(Long.MAX_VALUE)
                    .build()
            );

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.MEDIUM_OXYGEN_TANK_CAPACITY),
                    config.mediumOxygenTankCapacity())
                    .setTooltip(tooltipSingular.apply(Translations.Config.MEDIUM_OXYGEN_TANK_CAPACITY))
                    .setSaveConsumer(config::setMediumOxygenTankCapacity)
                    .setDefaultValue(2 * FluidConstants.BUCKET)
                    .setMin(0)
                    .setMax(Long.MAX_VALUE)
                    .build()
            );

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.LARGE_OXYGEN_TANK_CAPACITY),
                    config.largeOxygenTankCapacity())
                    .setTooltip(tooltipSingular.apply(Translations.Config.LARGE_OXYGEN_TANK_CAPACITY))
                    .setSaveConsumer(config::setLargeOxygenTankCapacity)
                    .setDefaultValue(3 * FluidConstants.BUCKET)
                    .setMin(0)
                    .setMax(Long.MAX_VALUE)
                    .build()
            );

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.PLAYER_OXYGEN_CONSUMPTION_RATE),
                    config.playerOxygenConsumptionRate())
                    .setTooltip(tooltipSingular.apply(Translations.Config.PLAYER_OXYGEN_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setPlayerOxygenConsumptionRate)
                    .setDefaultValue(5L)
                    .setMin(0)
                    .setMax(100000)
                    .build()
            );

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.WOLF_OXYGEN_CONSUMPTION_RATE),
                    config.wolfOxygenConsumptionRate())
                    .setTooltip(tooltipSingular.apply(Translations.Config.WOLF_OXYGEN_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setWolfOxygenConsumptionRate)
                    .setDefaultValue(3L)
                    .setMin(0)
                    .setMax(100000)
                    .build()
            );

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.CAT_OXYGEN_CONSUMPTION_RATE),
                    config.catOxygenConsumptionRate())
                    .setTooltip(tooltipSingular.apply(Translations.Config.CAT_OXYGEN_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setCatOxygenConsumptionRate)
                    .setDefaultValue(2L)
                    .setMin(0)
                    .setMax(100000)
                    .build()
            );

            lifeSupport.addEntry(new LongFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.PARROT_OXYGEN_CONSUMPTION_RATE),
                    config.parrotOxygenConsumptionRate())
                    .setTooltip(tooltipSingular.apply(Translations.Config.PARROT_OXYGEN_CONSUMPTION_RATE))
                    .setSaveConsumer(config::setParrotOxygenConsumptionRate)
                    .setDefaultValue(1L)
                    .setMin(0)
                    .setMax(100000)
                    .build()
            );

            lifeSupport.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.CANNOT_EAT_IN_NO_ATMOSPHERE),
                    config.cannotEatInNoAtmosphere())
                    .setTooltip(tooltipSingular.apply(Translations.Config.CANNOT_EAT_IN_NO_ATMOSPHERE))
                    .setSaveConsumer(config::setCannotEatInNoAtmosphere)
                    .setDefaultValue(true)
                    .build()
            );

            lifeSupport.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.CANNOT_EAT_WITH_MASK),
                    config.cannotEatWithMask())
                    .setTooltip(tooltipSingular.apply(Translations.Config.CANNOT_EAT_WITH_MASK))
                    .setSaveConsumer(config::setCannotEatWithMask)
                    .setDefaultValue(true)
                    .build()
            );

            // Commands configuration

            ConfigCategory commands = b.getOrCreateCategory(Component.translatable(Translations.Config.COMMANDS));

            commands.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.ENABLE_GC_HOUSTON),
                    config.enableGcHouston())
                    .setTooltip(tooltipSingular.apply(Translations.Config.ENABLE_GC_HOUSTON))
                    .setSaveConsumer(config::setEnableGcHouston)
                    .setDefaultValue(true)
                    .build()
            );

            // Difficulty configuration

            ConfigCategory difficulty = b.getOrCreateCategory(Component.translatable(Translations.Config.DIFFICULTY));

            difficulty.addEntry(new FloatFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.METEOR_SPAWN_MULTIPLIER),
                    config.meteorSpawnMultiplier())
                    .setTooltip(tooltipSingular.apply(Translations.Config.METEOR_SPAWN_MULTIPLIER))
                    .setSaveConsumer(config::setMeteorSpawnMultiplier)
                    .setDefaultValue(1.0f)
                    .setMin(Mth.EPSILON)
                    .build()
            );

            difficulty.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.EVOLVE_MOBS_IN_SPACE),
                    config.evolveMobsInSpace())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.EVOLVE_MOBS_IN_SPACE, Translations.Config.EVOLVE_MOBS_IN_SPACE_DESC))
                    .setSaveConsumer(config::setEvolveMobsInSpace)
                    .setDefaultValue(true)
                    .build()
            );

            difficulty.addEntry(new FloatFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.EVOLVED_HEALTH_MULTIPLIER),
                    config.evolvedHealthMultiplier())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.EVOLVED_HEALTH_MULTIPLIER, Translations.Config.EVOLVED_HEALTH_MULTIPLIER_DESC))
                    .setSaveConsumer(config::setEvolvedHealthMultiplier)
                    .setDefaultValue(DEFAULT_EVOLVED_HEALTH_MULTIPLIER)
                    .setMin(MIN_EVOLVED_HEALTH_MULTIPLIER)
                    .setMax(MAX_EVOLVED_HEALTH_MULTIPLIER)
                    .build()
            );

            difficulty.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.METEORS_ENABLED),
                    config.meteorsEnabled())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.METEORS_ENABLED, Translations.Config.METEORS_ENABLED_DESC))
                    .setSaveConsumer(config::setMeteorsEnabled)
                    .setDefaultValue(true)
                    .build()
            );

            difficulty.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.METEOR_IMPACT_BLOCK_DAMAGE),
                    config.meteorImpactBlockDamage())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.METEOR_IMPACT_BLOCK_DAMAGE, Translations.Config.METEOR_IMPACT_BLOCK_DAMAGE_DESC))
                    .setSaveConsumer(config::setMeteorImpactBlockDamage)
                    .setDefaultValue(true)
                    .build()
            );

            difficulty.addEntry(ConfigEntryBuilder.create().startStrList(
                    label.apply(Translations.Config.METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS),
                    config.meteorImpactBlockDamageExceptions())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS, Translations.Config.METEOR_IMPACT_BLOCK_DAMAGE_EXCEPTIONS_DESC))
                    .setSaveConsumer(config::setMeteorImpactBlockDamageExceptions)
                    .setDefaultValue(java.util.Collections.emptyList())
                    .build()
            );

            difficulty.addEntry(new IntFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.METEOR_MAX_CRATER_RADIUS),
                    config.meteorMaxCraterRadius())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.METEOR_MAX_CRATER_RADIUS, Translations.Config.METEOR_MAX_CRATER_RADIUS_DESC))
                    .setSaveConsumer(config::setMeteorMaxCraterRadius)
                    .setDefaultValue(12)
                    .setMin(1)
                    .setMax(48)
                    .build()
            );

            difficulty.addEntry(new DoubleFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.BOSS_HEALTH_MODIFIER),
                    config.bossHealthMultiplier())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.BOSS_HEALTH_MODIFIER, Translations.Config.BOSS_HEALTH_MODIFIER_DESC))
                    .setSaveConsumer(config::setBossHealthMultiplier)
                    .setDefaultValue(1)
                    .build()
            );

            SubCategoryBuilder meteorShowers = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.METEOR_SHOWERS));
            meteorShowers.add(integer(Translations.Config.METEOR_SPORADIC_INTERVAL, labelSub, tooltipWithDescSub,
                    config.meteorSporadicInterval, value -> config.meteorSporadicInterval = value, DEFAULT_METEOR_SPORADIC_INTERVAL, 1, Integer.MAX_VALUE));
            meteorShowers.add(integer(Translations.Config.METEOR_SHOWER_MEAN_INTERVAL, labelSub, tooltipWithDescSub,
                    config.meteorShowerMeanInterval, value -> config.meteorShowerMeanInterval = value, DEFAULT_METEOR_SHOWER_MEAN_INTERVAL, 1, Integer.MAX_VALUE));
            meteorShowers.add(integer(Translations.Config.METEOR_SHOWER_MIN_DURATION, labelSub, tooltipWithDescSub,
                    config.meteorShowerMinDuration, value -> config.meteorShowerMinDuration = value, 3600, 1, Integer.MAX_VALUE));
            meteorShowers.add(integer(Translations.Config.METEOR_SHOWER_MAX_DURATION, labelSub, tooltipWithDescSub,
                    config.meteorShowerMaxDuration, value -> config.meteorShowerMaxDuration = value, 9600, 1, Integer.MAX_VALUE));
            meteorShowers.add(decimal(Translations.Config.METEOR_SHOWER_INTENSITY, labelSub, tooltipWithDescSub,
                    config.meteorShowerIntensity, value -> config.meteorShowerIntensity = value, 1.0F, 0.0F, Float.MAX_VALUE));
            meteorShowers.add(decimal(Translations.Config.METEOR_SHOWER_PEAK_MULTIPLIER, labelSub, tooltipWithDescSub,
                    config.meteorShowerPeakMultiplier, value -> config.meteorShowerPeakMultiplier = value, DEFAULT_METEOR_SHOWER_PEAK_MULTIPLIER, 1.0F, Float.MAX_VALUE));
            meteorShowers.add(integer(Translations.Config.METEOR_MAX_CONCURRENT, labelSub, tooltipWithDescSub,
                    config.meteorMaxConcurrent, value -> config.meteorMaxConcurrent = value, 12, 0, Integer.MAX_VALUE));
            meteorShowers.add(toggle(Translations.Config.METEOR_FRAGMENTATION, labelSub, tooltipWithDescSub,
                    config.meteorFragmentation, value -> config.meteorFragmentation = value, true));
            difficulty.addEntry(meteorShowers.build());

            SubCategoryBuilder dustStorms = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.DUST_STORMS));
            dustStorms.add(toggle(Translations.Config.DUST_STORMS_ENABLED, labelSub, tooltipWithDescSub,
                    config.dustStormsEnabled, value -> config.dustStormsEnabled = value, true));
            dustStorms.add(integer(Translations.Config.DUST_STORM_MEAN_INTERVAL, labelSub, tooltipWithDescSub,
                    config.dustStormMeanInterval, value -> config.dustStormMeanInterval = value, 36000, 1, Integer.MAX_VALUE));
            dustStorms.add(integer(Translations.Config.DUST_STORM_MIN_DURATION, labelSub, tooltipWithDescSub,
                    config.dustStormMinDuration, value -> config.dustStormMinDuration = value, 2400, 1, Integer.MAX_VALUE));
            dustStorms.add(integer(Translations.Config.DUST_STORM_MAX_DURATION, labelSub, tooltipWithDescSub,
                    config.dustStormMaxDuration, value -> config.dustStormMaxDuration = value, 6000, 1, Integer.MAX_VALUE));
            dustStorms.add(decimal(Translations.Config.DUST_STORM_INTENSITY, labelSub, tooltipWithDescSub,
                    config.dustStormIntensity, value -> config.dustStormIntensity = value, 1.0F, 0.0F, Float.MAX_VALUE));
            dustStorms.add(toggle(Translations.Config.DUST_STORM_DAMAGE, labelSub, tooltipWithDescSub,
                    config.dustStormDamage, value -> config.dustStormDamage = value, true));
            dustStorms.add(decimal(Translations.Config.DUST_STORM_SOLAR_PENALTY, labelSub, tooltipWithDescSub,
                    config.dustStormSolarPenalty, value -> config.dustStormSolarPenalty = value, 0.9F, 0.0F, 1.0F));
            dustStorms.add(toggle(Translations.Config.MACHINE_DUST_ENABLED, labelSub, tooltipWithDescSub,
                    config.machineDustEnabled, value -> config.machineDustEnabled = value, true));
            dustStorms.add(toggle(Translations.Config.TERRAIN_DUST_ENABLED, labelSub, tooltipWithDescSub,
                    config.terrainDustEnabled, value -> config.terrainDustEnabled = value, true));
            difficulty.addEntry(dustStorms.build());

            SubCategoryBuilder solarFlares = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.SOLAR_FLARES));
            solarFlares.add(toggle(Translations.Config.SOLAR_FLARES_ENABLED, labelSub, tooltipWithDescSub,
                    config.solarFlaresEnabled, value -> config.solarFlaresEnabled = value, true));
            solarFlares.add(integer(Translations.Config.SOLAR_FLARE_MEAN_INTERVAL, labelSub, tooltipWithDescSub,
                    config.solarFlareMeanInterval, value -> config.solarFlareMeanInterval = value, 36000, 1, Integer.MAX_VALUE));
            solarFlares.add(integer(Translations.Config.SOLAR_FLARE_MIN_DURATION, labelSub, tooltipWithDescSub,
                    config.solarFlareMinDuration, value -> config.solarFlareMinDuration = value, 2400, 1, Integer.MAX_VALUE));
            solarFlares.add(integer(Translations.Config.SOLAR_FLARE_MAX_DURATION, labelSub, tooltipWithDescSub,
                    config.solarFlareMaxDuration, value -> config.solarFlareMaxDuration = value, 6000, 1, Integer.MAX_VALUE));
            solarFlares.add(decimal(Translations.Config.SOLAR_FLARE_INTENSITY, labelSub, tooltipWithDescSub,
                    config.solarFlareIntensity, value -> config.solarFlareIntensity = value, 1.0F, 0.0F, Float.MAX_VALUE));
            solarFlares.add(toggle(Translations.Config.SOLAR_FLARE_DAMAGE, labelSub, tooltipWithDescSub,
                    config.solarFlareDamage, value -> config.solarFlareDamage = value, true));
            difficulty.addEntry(solarFlares.build());

            SubCategoryBuilder volcanoes = ConfigEntryBuilder.create().startSubCategory(Component.translatable(Translations.Config.VOLCANOES));
            volcanoes.add(toggle(Translations.Config.VOLCANO_ERUPTIONS_ENABLED, labelSub, tooltipWithDescSub,
                    config.volcanoEruptionsEnabled, value -> config.volcanoEruptionsEnabled = value, true));
            volcanoes.add(decimal(Translations.Config.VOLCANO_INTERVAL_SCALE, labelSub, tooltipWithDescSub,
                    config.volcanoIntervalScale, value -> config.volcanoIntervalScale = value, 1.0F, 0.01F, Float.MAX_VALUE));
            volcanoes.add(toggle(Translations.Config.VOLCANO_BLOCK_DAMAGE, labelSub, tooltipWithDescSub,
                    config.volcanoBlockDamage, value -> config.volcanoBlockDamage = value, true));
            difficulty.addEntry(volcanoes.build());

            // Rocket configuration

            ConfigCategory rockets = b.getOrCreateCategory(Component.translatable(Translations.Config.ROCKETS));
            rockets.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    Component.translatable("config.galacticraft.seamless_space_travel"), config.seamlessSpaceTravel())
                    .setTooltip(Component.translatable("config.galacticraft.seamless_space_travel.description"))
                    .setSaveConsumer(config::setSeamlessSpaceTravel).setDefaultValue(false).build());

            rockets.addEntry(new BooleanToggleBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.GC4_ROCKET_FUEL_MODE),
                    config.gc4RocketFuelMode())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.GC4_ROCKET_FUEL_MODE, Translations.Config.GC4_ROCKET_FUEL_MODE_DESC))
                    .setSaveConsumer(config::setGc4RocketFuelMode)
                    .setDefaultValue(true)
                    .build()
            );

            rockets.addEntry(new IntFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.ROCKET_FUEL_TANK_CAPACITY),
                    config.rocketFuelTankCapacity())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.ROCKET_FUEL_TANK_CAPACITY, Translations.Config.ROCKET_FUEL_TANK_CAPACITY_DESC))
                    .setSaveConsumer(config::setRocketFuelTankCapacity)
                    .setDefaultValue(RocketFlightLogic.DEFAULT_FUEL_TANK_CAPACITY_BUCKETS)
                    .build()
            );

            rockets.addEntry(new IntFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.ROCKET_BURN_TICKS_PER_BUCKET),
                    config.rocketBurnTicksPerBucket())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.ROCKET_BURN_TICKS_PER_BUCKET, Translations.Config.ROCKET_BURN_TICKS_PER_BUCKET_DESC))
                    .setSaveConsumer(config::setRocketBurnTicksPerBucket)
                    .setDefaultValue(RocketFlightLogic.DEFAULT_BURN_TICKS_PER_BUCKET)
                    .build()
            );

            rockets.addEntry(new DoubleFieldBuilder(
                    Component.translatable(Translations.Config.RESET),
                    label.apply(Translations.Config.REFINERY_OIL_TO_FUEL_RATIO),
                    config.refineryOilToFuelRatio())
                    .setTooltip(tooltipWithDesc.apply(Translations.Config.REFINERY_OIL_TO_FUEL_RATIO, Translations.Config.REFINERY_OIL_TO_FUEL_RATIO_DESC))
                    .setSaveConsumer(config::setRefineryOilToFuelRatio)
                    .setDefaultValue(RefineryFuelLogic.DEFAULT_OIL_TO_FUEL_RATIO)
                    .build()
            );

            rockets.addEntry(toggle(Translations.Config.TELESCOPE_REQUIRED_FOR_TRAVEL, label, tooltipWithDesc,
                    config.telescopeRequiredForTravel, value -> config.telescopeRequiredForTravel = value, false));

            return b.build();
        }

        private static BooleanListEntry toggle(String key, Function<String, Component> label, BiFunction<String, String, Component> tooltip,
                                               boolean value, Consumer<Boolean> save, boolean defaultValue) {
            return ConfigEntryBuilder.create().startBooleanToggle(label.apply(key), value)
                    .setTooltip(tooltip.apply(key, key + ".desc")).setSaveConsumer(save).setDefaultValue(defaultValue).build();
        }

        private static IntegerListEntry integer(String key, Function<String, Component> label, BiFunction<String, String, Component> tooltip,
                                                int value, Consumer<Integer> save, int defaultValue, int min, int max) {
            return ConfigEntryBuilder.create().startIntField(label.apply(key), value)
                    .setTooltip(tooltip.apply(key, key + ".desc")).setSaveConsumer(save).setDefaultValue(defaultValue).setMin(min).setMax(max).build();
        }

        private static FloatListEntry decimal(String key, Function<String, Component> label, BiFunction<String, String, Component> tooltip,
                                              float value, Consumer<Float> save, float defaultValue, float min, float max) {
            return ConfigEntryBuilder.create().startFloatField(label.apply(key), value)
                    .setTooltip(tooltip.apply(key, key + ".desc")).setSaveConsumer(save).setDefaultValue(defaultValue).setMin(min).setMax(max).build();
        }

        private Component buildTooltip(MutableComponent name, Font font, int maxLw, @Nullable MutableComponent desc) {
            FormattedCharSequence fcs = name.getVisualOrderText();

            if (font.width(fcs) <= maxLw) {
                return desc != null ? desc : Component.empty();
            }

            MutableComponent tooltip = Component.empty().append(name);
            if (desc != null && !desc.getString().isEmpty()) {
                tooltip.append(Component.literal("\n")).append(desc);
            }
            return tooltip;
        }

        private static Component ellipsize(Component full, Font font, int maxPx) {
            FormattedCharSequence fcs = full.getVisualOrderText();
            if (font.width(fcs) <= maxPx) return full;

            String s = full.getString();
            int ell = font.width("…");
            if (ell >= maxPx) return Component.literal("");

            String cut = font.plainSubstrByWidth(s, maxPx - ell);
            return Component.literal(cut.trim() + "…");
        }
    }
}
