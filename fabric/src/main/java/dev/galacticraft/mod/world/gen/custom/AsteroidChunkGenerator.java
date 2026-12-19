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

package dev.galacticraft.mod.world.gen.custom;

import dev.galacticraft.mod.compat.CompatBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.galacticraft.api.perlin.NoiseModule;
import dev.galacticraft.api.perlin.generator.Billowed;
import dev.galacticraft.api.perlin.generator.Gradient;
import dev.galacticraft.api.vector.BlockVec3;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.world.biome.GCBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static dev.galacticraft.impl.internal.fabric.GalacticraftAPI.currentWorldSaveDirectory;
import static dev.galacticraft.mod.world.gen.custom.AsteroidSaveData.saveDataID;


public class AsteroidChunkGenerator extends ChunkGenerator {

    //from WorldAsteroidProvider
    private HashSet<AsteroidData> asteroids = new HashSet<>();
    private boolean dataNotLoaded = true;
    private AsteroidSaveData datafile;
    private double solarMultiplier = -1D;

    private int largeCount = 0;
    private final long seed;
    private final Random rand;
    private final NoiseModule asteroidDensity;
    private final NoiseModule asteroidTurbulance;
    private final ResourceKey<Level> dimensionKey;

    private final NoiseModule asteroidSkewX;
    private final NoiseModule asteroidSkewY;
    private final NoiseModule asteroidSkewZ;

    private final SpecialAsteroidBlockHandler coreHandler;
    private final SpecialAsteroidBlockHandler shellHandler;
    private final SpecialAsteroidBlockHandler carbonaceousCoreHandler;
    private final SpecialAsteroidBlockHandler metallicCoreHandler;
    private final SpecialAsteroidBlockHandler frozenCoreHandler;
    private final SpecialAsteroidBlock carbonaceousShell;
    private final SpecialAsteroidBlock metallicShell;
    private final SpecialAsteroidBlock frozenShell;
    //micdoodle8 says do not change but I did :)
    private static final int CHUNK_SIZE_X = 16;
    private static final int CHUNK_SIZE_Y = 384;
    private static final int CHUNK_SIZE_Z = 16;
    private static final int MIN_Y = -64;

    private static final int MAX_ASTEROID_RADIUS = 25;
    private static final int MIN_ASTEROID_RADIUS = 5;

    private static final int MAX_ASTEROID_SKEW = 8;

    //MIN_ASTEROID_Y is -64 + 48
    private static final int MIN_ASTEROID_Y = -16;
    //MAX_ASTEROID_Y is 384 - 64 - 48
    private static final int MAX_ASTEROID_Y = AsteroidChunkGenerator.CHUNK_SIZE_Y - 64 - 48;
    //default is 800
    private static final int ASTEROID_CHANCE = 800;
    private static final int ASTEROID_CORE_CHANCE = 2; //1 / n chance per asteroid
    private static final int ASTEROID_SHELL_CHANCE = 2; //1 / n chance per asteroid

    private static final int MIN_BLOCKS_PER_CHUNK = 50;
    private static final int MAX_BLOCKS_PER_CHUNK = 200;

    private static final int ILMENITE_CHANCE = 400;
    private static final int IRON_CHANCE = 300;
    private static final int ALUMINUM_CHANCE = 250;

    private static final int RANDOM_BLOCK_FADE_SIZE = 32;
    private static final int FADE_BLOCK_CHANCE = 5; //1 / n chance of a block being in the fade zone

    // One deterministic candidate per region, with only 1 in 16 regions containing a body.
    // This puts Ceres-like dwarf planets several thousand blocks apart on average.
    private static final int DWARF_PLANET_REGION_SIZE = 2048;
    private static final int DWARF_PLANET_REGION_CHANCE = 16;
    private static final int MIN_DWARF_PLANET_RADIUS = 72;
    private static final int MAX_DWARF_PLANET_RADIUS = 96;

    private static final int NOISE_OFFSET_SIZE = 256;
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState BASE_ASTEROID_STATE = GCBlocks.ASTEROID_ROCK.defaultBlockState();

    private static HashSet<BlockVec3> chunksDone = new HashSet<>();
    private int largeAsteroidsLastChunkX;
    private int largeAsteroidsLastChunkZ;

    public static final MapCodec<AsteroidChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biomeSource").forGetter(generator -> generator.biomeSource),
                    ServerLevel.RESOURCE_KEY_CODEC.fieldOf("dimensionKey").forGetter(generator -> generator.dimensionKey),
                    Codec.LONG.fieldOf("par2").forGetter(generator -> generator.seed)
            ).apply(instance, AsteroidChunkGenerator::new));

    public AsteroidChunkGenerator(BiomeSource biomeSource, ResourceKey<Level> dimensionKey, long par2) {
        super(biomeSource);
        this.dimensionKey = dimensionKey;
        this.seed = par2;
        this.rand = new Random(par2);

        this.asteroidDensity = new Billowed(this.rand.nextLong(), 2, 0.25F);
        this.asteroidDensity.setFrequency(.009F);
        this.asteroidDensity.amplitude = 0.6F;

        this.asteroidTurbulance = new Gradient(this.rand.nextLong(), 1, 0.2F);
        this.asteroidTurbulance.setFrequency(.08F);
        this.asteroidTurbulance.amplitude = 0.5F;

        this.asteroidSkewX = new Gradient(this.rand.nextLong(), 1, 1);
        this.asteroidSkewX.amplitude = AsteroidChunkGenerator.MAX_ASTEROID_SKEW;
        this.asteroidSkewX.frequencyX = 0.005F;

        this.asteroidSkewY = new Gradient(this.rand.nextLong(), 1, 1);
        this.asteroidSkewY.amplitude = AsteroidChunkGenerator.MAX_ASTEROID_SKEW;
        this.asteroidSkewY.frequencyY = 0.005F;

        this.asteroidSkewZ = new Gradient(this.rand.nextLong(), 1, 1);
        this.asteroidSkewZ.amplitude = AsteroidChunkGenerator.MAX_ASTEROID_SKEW;
        this.asteroidSkewZ.frequencyZ = 0.005F;

        this.coreHandler = new SpecialAsteroidBlockHandler();
        this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_2, 5, 0.3));
        this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_1, 7, 0.3));
        this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK, 11, 0.25));

        //!ConfigManagerAst.disableAluminumGen
        if (true)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ALUMINUM_ORE, 5, 0.2));
        //!ConfigManagerAsteroids.disableIlmeniteGen
        if (true)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ILMENITE_ORE, 4, 0.15));
        //!ConfigManagerAsteroids.disableIronGen
        if (true)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_IRON_ORE, 3, 0.2));
        //ConfigManagerCore.enableSiliconOreGen
        if (true)
            this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_SILICON_ORE, 2, 0.15));
        //Solid Meteoric Iron - has no config to disable
        this.coreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.METEORIC_IRON_BLOCK, 2, 0.13));
        //Diamond ore - has no config to disable
        this.coreHandler.addBlock(new SpecialAsteroidBlock(Blocks.DIAMOND_ORE, 1, 0.1));
        Block skyStone = CompatBlocks.skyStone();
        if (skyStone != null) this.coreHandler.addBlock(new SpecialAsteroidBlock(skyStone, 2, 0.15));

        this.shellHandler = new SpecialAsteroidBlockHandler();
        this.shellHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK, 1, 0.15));
        this.shellHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_1, 3, 0.15));
        this.shellHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_2, 1, 0.15));
        this.shellHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.DENSE_ICE, 1, 0.15));

        this.carbonaceousCoreHandler = new SpecialAsteroidBlockHandler();
        this.carbonaceousCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_2, 9, 0.3));
        this.carbonaceousCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_SILICON_ORE, 3, 0.18));
        this.carbonaceousCoreHandler.addBlock(new SpecialAsteroidBlock(Blocks.DIAMOND_ORE, 1, 0.1));

        this.metallicCoreHandler = new SpecialAsteroidBlockHandler();
        this.metallicCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_IRON_ORE, 6, 0.24));
        this.metallicCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ALUMINUM_ORE, 5, 0.22));
        this.metallicCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ILMENITE_ORE, 4, 0.18));
        this.metallicCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.RAW_METEORIC_IRON_BLOCK, 2, 0.13));
        this.metallicCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_SILICON_ORE, 1, 0.15));
        if (skyStone != null) this.metallicCoreHandler.addBlock(new SpecialAsteroidBlock(skyStone, 2, 0.13));

        this.frozenCoreHandler = new SpecialAsteroidBlockHandler();
        this.frozenCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.DENSE_ICE, 8, 0.35));
        this.frozenCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_2, 4, 0.25));
        this.frozenCoreHandler.addBlock(new SpecialAsteroidBlock(GCBlocks.ASTEROID_SILICON_ORE, 1, 0.15));

        this.carbonaceousShell = new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_2, 1, 0.18);
        this.metallicShell = new SpecialAsteroidBlock(GCBlocks.ASTEROID_ROCK_1, 1, 0.12);
        this.frozenShell = new SpecialAsteroidBlock(GCBlocks.DENSE_ICE, 1, 0.22);
    }

    private synchronized ChunkAccess generateChunkData(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunkAccess) {
        int heightLimit = chunkAccess.getHeight();
        int chunkX = chunkAccess.getPos().x;
        int chunkZ = chunkAccess.getPos().z;

        this.largeCount = 0;
        final Random random = new Random();
        final int asteroidChance = AsteroidChunkGenerator.ASTEROID_CHANCE;
        final int rangeY = AsteroidChunkGenerator.MAX_ASTEROID_Y - AsteroidChunkGenerator.MIN_ASTEROID_Y;
        final int rangeSize = AsteroidChunkGenerator.MAX_ASTEROID_RADIUS - AsteroidChunkGenerator.MIN_ASTEROID_RADIUS;

        //If asteroid centre is nearby might need to generate some asteroid parts in this chunk
        for (int i = chunkX - 3; i < chunkX + 3; i++) {
            int minX = i * 16;
            int maxX = minX + AsteroidChunkGenerator.CHUNK_SIZE_X;
            for (int k = chunkZ - 3; k < chunkZ + 3; k++) {
                int minZ = k * 16;
                int maxZ = minZ + AsteroidChunkGenerator.CHUNK_SIZE_Z;

                //something about redundant code in gc4's code
                for (int x = minX; x < maxX; x += 2) {
                    for (int z = minZ; z < maxZ; z += 2) {
                        //the next line is called 3136 times per chunk generated apparently? saying something about slow getNoise
                        if (this.randFromPointPos(x, z) < (this.asteroidDensity.getNoise(x, z) + 0.4) / asteroidChance) {
                            random.setSeed(x + z * 3067L);
                            int y = random.nextInt(rangeY) + AsteroidChunkGenerator.MIN_ASTEROID_Y;
                            int size = random.nextInt(rangeSize) + AsteroidChunkGenerator.MIN_ASTEROID_RADIUS;

                            //generate the parts of the asteroid which are in this chunk
                            AsteroidProfile profile = this.getProfile(x, y, z, randomState);
                            this.generateAsteroid(random, x, y, z, chunkX << 4, chunkZ << 4, size, chunkAccess, profile);
                            this.largeCount++;
                        }
                    }
                }
            }
        }

        // Dwarf planets are generated last so their coherent layers replace any ordinary
        // asteroids that happen to overlap them, while their craters remain open to space.
        this.generateDwarfPlanets(chunkAccess);

        return chunkAccess;
    }

    public DimensionDataStorage getDimensionDataStorage(MinecraftServer server) {
        ServerLevel level = server.getLevel(dimensionKey);
        if (level == null) {
            throw new IllegalStateException("ServerLevel for the given dimensionKey does not exist.");
        }
        return level.getDataStorage();
    }

    private void generateAsteroid(Random rand, int asteroidX, int asteroidY, int asteroidZ, int chunkX, int chunkZ,
                                  int size, ChunkAccess primer, AsteroidProfile profile) {
        SpecialAsteroidBlock core = switch (profile) {
            case CARBONACEOUS -> this.carbonaceousCoreHandler.getBlock(rand, size);
            case METALLIC -> this.metallicCoreHandler.getBlock(rand, size);
            case FROZEN -> this.frozenCoreHandler.getBlock(rand, size);
            case STANDARD -> this.coreHandler.getBlock(rand, size);
        };

        SpecialAsteroidBlock shell = this.pickShell(rand, size, profile);

        //Add to the list of asteroids for external use
        this.addAsteroid(asteroidX, asteroidY, asteroidZ, size, core.index);

        final int xMin = Mth.clamp(Math.max(chunkX, asteroidX - size - AsteroidChunkGenerator.MAX_ASTEROID_SKEW - 2) - chunkX, 0, 16);
        final int zMin = Mth.clamp(Math.max(chunkZ, asteroidZ - size - AsteroidChunkGenerator.MAX_ASTEROID_SKEW - 2) - chunkZ, 0, 16);
        final int yMin = asteroidY - size - AsteroidChunkGenerator.MAX_ASTEROID_SKEW - 2;
        final int yMax = asteroidY + size + AsteroidChunkGenerator.MAX_ASTEROID_SKEW + 2;
        final int xMax = Mth.clamp(Math.min(chunkX + 16, asteroidX + size + AsteroidChunkGenerator.MAX_ASTEROID_SKEW + 2) - chunkX, 0, 16);
        final int zMax = Mth.clamp(Math.min(chunkZ + 16, asteroidZ + size + AsteroidChunkGenerator.MAX_ASTEROID_SKEW + 2) - chunkZ, 0, 16);
        final int xSize = xMax - xMin;
        final int ySize = yMax - yMin;
        final int zSize = zMax - zMin;

        if (xSize <= 0 || ySize <= 0 || zSize <= 0) {
            return;
        }

        final float noiseOffsetX = this.randFromPoint(asteroidX, asteroidY, asteroidZ) * AsteroidChunkGenerator.NOISE_OFFSET_SIZE + chunkX;
        final float noiseOffsetY = this.randFromPoint(asteroidX * 7, asteroidY * 11, asteroidZ * 13) * AsteroidChunkGenerator.NOISE_OFFSET_SIZE;
        final float noiseOffsetZ = this.randFromPoint(asteroidX * 17, asteroidY * 23, asteroidZ * 29) * AsteroidChunkGenerator.NOISE_OFFSET_SIZE + chunkZ;
        this.setOtherAxisFrequency(1F / (size * 2F / 2F));

        float[] sizeXArray = new float[ySize * zSize];
        float[] sizeZArray = new float[xSize * ySize];
        float[] sizeYArray = new float[xSize * zSize];

        for (int x = 0; x < xSize; x++) {
            int xx = x * zSize;
            float xxx = x + noiseOffsetX;
            for (int z = 0; z < zSize; z++) {
                sizeYArray[xx + z] = this.asteroidSkewY.getNoise(xxx, z + noiseOffsetZ);
            }
        }

        AsteroidData asteroidData = new AsteroidData(sizeYArray, xMin, zMin, xMax, zMax, zSize, size, asteroidX, asteroidY, asteroidZ);
        this.largeAsteroidsLastChunkX = chunkX;
        this.largeAsteroidsLastChunkZ = chunkZ;

        for (int y = 0; y < ySize; y++) {
            int yy = y * zSize;
            float yyy = y + noiseOffsetY;
            for (int z = 0; z < zSize; z++) {
                sizeXArray[yy + z] = this.asteroidSkewX.getNoise(yyy, z + noiseOffsetZ);
            }
        }

        for (int x = 0; x < xSize; x++) {
            int xx = x * ySize;
            float xxx = x + noiseOffsetX;
            for (int y = 0; y < ySize; y++) {
                sizeZArray[xx + y] = this.asteroidSkewZ.getNoise(xxx, y + noiseOffsetY);
            }
        }

        double shellThickness = 0;
        int terrainY = 0;
        int terrainYY = 0;

        BlockState asteroidShell = null;
        if (shell != null) {
            asteroidShell = shell.block.defaultBlockState();
            shellThickness = 1.0 - shell.thickness;
        }

        BlockState asteroidCore = core.block.defaultBlockState();
        BlockState asteroidRock0 = GCBlocks.ASTEROID_ROCK.defaultBlockState();
        BlockState asteroidRock1 = GCBlocks.ASTEROID_ROCK_1.defaultBlockState();

        for (int x = xMax - 1; x >= xMin; x--) {
            int indexXY = (x - xMin) * ySize - yMin;
            int indexXZ = (x - xMin) * zSize - zMin;
            int distanceX = asteroidX - (x + chunkX);
            int indexBaseX = x * AsteroidChunkGenerator.CHUNK_SIZE_Y << 4;
            float xx = x + chunkX;

            for (int z = zMin; z < zMax; z++) {
                float sizeY = size + sizeYArray[indexXZ + z];
                sizeY *= sizeY;
                int distanceZ = asteroidZ - (z + chunkZ);
                int indexBase = indexBaseX | z * AsteroidChunkGenerator.CHUNK_SIZE_Y;
                float zz = z + chunkZ;

                for (int y = yMin; y < yMax; y++) {
                    float dSizeX = distanceX / (size + sizeXArray[(y - yMin) * zSize + z - zMin]);
                    float dSizeZ = distanceZ / (size + sizeZArray[indexXY + y]);
                    dSizeX *= dSizeX;
                    dSizeZ *= dSizeZ;
                    int distanceY = asteroidY - y;
                    distanceY *= distanceY;
                    float distance = dSizeX + distanceY / sizeY + dSizeZ;
                    float distanceAbove = distance;
                    distance += this.asteroidTurbulance.getNoise(xx, y, zz);

                    if (distance <= 1) {
                        int index = indexBase | y;
                        primer.setBlockState(new BlockPos(x, y, z), pickAsteroidBlock(rand, distance, core, shell, shellThickness,
                                asteroidCore, asteroidRock0, asteroidShell, asteroidRock1), false);
                    }
                }
            }
        }
    }

    private SpecialAsteroidBlock pickShell(Random rand, int size, AsteroidProfile profile) {
        SpecialAsteroidBlock shell = null;
        if (profile != AsteroidProfile.STANDARD || rand.nextInt(AsteroidChunkGenerator.ASTEROID_SHELL_CHANCE) == 0) {
            shell = switch (profile) {
                case CARBONACEOUS -> this.carbonaceousShell;
                case METALLIC -> this.metallicShell;
                case FROZEN -> this.frozenShell;
                case STANDARD -> this.shellHandler.getBlock(rand, size);
            };
        }
        return shell;
    }

    private static BlockState pickAsteroidBlock(Random rand, float distance, SpecialAsteroidBlock core, SpecialAsteroidBlock shell,
                                                double shellThickness, BlockState asteroidCore, BlockState asteroidRock0,
                                                BlockState asteroidShell, BlockState asteroidRock1) {
        if (distance <= core.thickness) {
            return rand.nextBoolean() ? asteroidCore : asteroidRock0;
        } else if (shell != null && distance >= shellThickness) {
            return asteroidShell;
        } else {
            return asteroidRock1;
        }
    }

    private AsteroidProfile getProfile(int blockX, int blockY, int blockZ, RandomState randomState) {
        if (randomState == null) {
            return AsteroidProfile.STANDARD;
        }

        var biome = this.biomeSource.getNoiseBiome(
                QuartPos.fromBlock(blockX), QuartPos.fromBlock(blockY), QuartPos.fromBlock(blockZ), randomState.sampler()
        );
        if (biome.is(GCBiomes.Asteroid.CARBONACEOUS_FIELD)) {
            return AsteroidProfile.CARBONACEOUS;
        }
        if (biome.is(GCBiomes.Asteroid.METALLIC_BELT)) {
            return AsteroidProfile.METALLIC;
        }
        if (biome.is(GCBiomes.Asteroid.FROZEN_CLUSTER)) {
            return AsteroidProfile.FROZEN;
        }
        return AsteroidProfile.STANDARD;
    }

    private enum AsteroidProfile {
        STANDARD,
        CARBONACEOUS,
        METALLIC,
        FROZEN
    }

    private void generateDwarfPlanets(ChunkAccess chunk) {
        int minX = chunk.getPos().getMinBlockX();
        int minZ = chunk.getPos().getMinBlockZ();
        int maxX = minX + CHUNK_SIZE_X;
        int maxZ = minZ + CHUNK_SIZE_Z;

        for (DwarfPlanet planet : this.getDwarfPlanetsIntersecting(minX, minZ, maxX, maxZ)) {
            int xMin = Math.max(minX, planet.x() - planet.radius() - 4);
            int xMax = Math.min(maxX, planet.x() + planet.radius() + 5);
            int zMin = Math.max(minZ, planet.z() - planet.radius() - 4);
            int zMax = Math.min(maxZ, planet.z() + planet.radius() + 5);
            int yMin = Math.max(chunk.getMinBuildHeight(), planet.y() - planet.radius() - 4);
            int yMax = Math.min(chunk.getMaxBuildHeight(), planet.y() + planet.radius() + 5);

            for (int x = xMin; x < xMax; x++) {
                for (int z = zMin; z < zMax; z++) {
                    for (int y = yMin; y < yMax; y++) {
                        BlockState state = this.getDwarfPlanetBlock(planet, x, y, z);
                        if (state != null) {
                            chunk.setBlockState(new BlockPos(x, y, z), state, false);
                        }
                    }
                }
            }
        }
    }

    /** Returns null outside the body, air in an impact crater, or the body's layered material. */
    private BlockState getDwarfPlanetBlock(DwarfPlanet planet, int x, int y, int z) {
        double dx = x - planet.x();
        double dy = y - planet.y();
        double dz = z - planet.z();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double localRadius = planet.radius() + this.asteroidTurbulance.getNoise(x, y, z) * 5.0D;
        if (distance > localRadius) {
            return null;
        }

        for (DwarfPlanetCrater crater : planet.craters()) {
            double craterX = x - crater.x();
            double craterY = y - crater.y();
            double craterZ = z - crater.z();
            if (craterX * craterX + craterY * craterY + craterZ * craterZ < crater.radius() * crater.radius()) {
                return AIR;
            }
        }

        double depth = localRadius - distance;
        long material = mix64(this.seed ^ (long) x * 341873128712L ^ (long) y * 132897987541L ^ (long) z * 42317861L);

        if (depth < 3.0D) {
            // Coarse patches form bright water-ice fields; calcite reads as rare exposed salts.
            float icePatch = this.randFromPoint(Math.floorDiv(x, 6), Math.floorDiv(y, 6), Math.floorDiv(z, 6));
            if (icePatch > 0.78F) {
                return GCBlocks.DENSE_ICE.defaultBlockState();
            }
            if (positiveMod(material, 19) == 0) {
                return Blocks.CALCITE.defaultBlockState();
            }
            return GCBlocks.ASTEROID_ROCK.defaultBlockState();
        }

        double normalizedDistance = distance / planet.radius();
        if (normalizedDistance < 0.34D) {
            if (positiveMod(material, 43) == 0) {
                return GCBlocks.RAW_METEORIC_IRON_BLOCK.defaultBlockState();
            }
            if (positiveMod(material, 31) == 0) {
                return GCBlocks.ILMENITE_ORE.defaultBlockState();
            }
            return GCBlocks.ASTEROID_ROCK_2.defaultBlockState();
        }

        if (positiveMod(material, 149) == 0) {
            return GCBlocks.ASTEROID_ALUMINUM_ORE.defaultBlockState();
        }
        if (positiveMod(material, 181) == 0) {
            return GCBlocks.ASTEROID_IRON_ORE.defaultBlockState();
        }
        if (positiveMod(material, 223) == 0) {
            return GCBlocks.ASTEROID_SILICON_ORE.defaultBlockState();
        }
        if (depth > 8.0D && positiveMod(material, 79) == 0) {
            return GCBlocks.DENSE_ICE.defaultBlockState();
        }
        return GCBlocks.ASTEROID_ROCK_1.defaultBlockState();
    }

    private List<DwarfPlanet> getDwarfPlanetsIntersecting(int minX, int minZ, int maxX, int maxZ) {
        List<DwarfPlanet> planets = new ArrayList<>(1);
        int minRegionX = Math.floorDiv(minX - MAX_DWARF_PLANET_RADIUS - 5, DWARF_PLANET_REGION_SIZE);
        int maxRegionX = Math.floorDiv(maxX + MAX_DWARF_PLANET_RADIUS + 4, DWARF_PLANET_REGION_SIZE);
        int minRegionZ = Math.floorDiv(minZ - MAX_DWARF_PLANET_RADIUS - 5, DWARF_PLANET_REGION_SIZE);
        int maxRegionZ = Math.floorDiv(maxZ + MAX_DWARF_PLANET_RADIUS + 4, DWARF_PLANET_REGION_SIZE);

        for (int regionX = minRegionX; regionX <= maxRegionX; regionX++) {
            for (int regionZ = minRegionZ; regionZ <= maxRegionZ; regionZ++) {
                DwarfPlanet planet = this.createDwarfPlanet(regionX, regionZ);
                if (planet != null
                        && planet.x() + planet.radius() + 4 >= minX
                        && planet.x() - planet.radius() - 4 < maxX
                        && planet.z() + planet.radius() + 4 >= minZ
                        && planet.z() - planet.radius() - 4 < maxZ) {
                    planets.add(planet);
                }
            }
        }
        return planets;
    }

    private DwarfPlanet createDwarfPlanet(int regionX, int regionZ) {
        long regionSeed = mix64(this.seed
                ^ (long) regionX * 0x9E3779B97F4A7C15L
                ^ (long) regionZ * 0xC2B2AE3D27D4EB4FL);
        Random random = new Random(regionSeed);
        if (random.nextInt(DWARF_PLANET_REGION_CHANCE) != 0) {
            return null;
        }

        int radius = MIN_DWARF_PLANET_RADIUS + random.nextInt(MAX_DWARF_PLANET_RADIUS - MIN_DWARF_PLANET_RADIUS + 1);
        int margin = radius + 16;
        int x = regionX * DWARF_PLANET_REGION_SIZE + margin
                + random.nextInt(DWARF_PLANET_REGION_SIZE - margin * 2);
        int z = regionZ * DWARF_PLANET_REGION_SIZE + margin
                + random.nextInt(DWARF_PLANET_REGION_SIZE - margin * 2);
        int y = 112 + random.nextInt(48);

        List<DwarfPlanetCrater> craters = new ArrayList<>();
        int craterCount = 5 + random.nextInt(5);
        for (int i = 0; i < craterCount; i++) {
            double nx = random.nextGaussian();
            double ny = random.nextGaussian();
            double nz = random.nextGaussian();
            double length = Math.sqrt(nx * nx + ny * ny + nz * nz);
            int craterRadius = 7 + random.nextInt(8);
            double surfaceDistance = radius - craterRadius * 0.30D;
            craters.add(new DwarfPlanetCrater(
                    x + nx / length * surfaceDistance,
                    y + ny / length * surfaceDistance,
                    z + nz / length * surfaceDistance,
                    craterRadius
            ));
        }
        return new DwarfPlanet(x, y, z, radius, List.copyOf(craters));
    }

    private static int positiveMod(long value, int divisor) {
        return (int) ((value & Long.MAX_VALUE) % divisor);
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }

    private record DwarfPlanet(int x, int y, int z, int radius, List<DwarfPlanetCrater> craters) {
    }

    private record DwarfPlanetCrater(double x, double y, double z, int radius) {
    }

    private final int getTerrainHeightFor(float yMod, int asteroidY, int asteroidSize) {
        return (int) (asteroidY - asteroidSize / 4 + yMod * 1.5F);
    }

    private final int getTerrainHeightAt(int x, int z, float[] yModArray, int xMin, int zMin, int zSize, int asteroidY, int asteroidSize) {
        final int index = (x - xMin) * zSize - zMin;
        if (index < yModArray.length && index >= 0) {
            final float yMod = yModArray[index];
            return this.getTerrainHeightFor(yMod, asteroidY, asteroidSize);
        }
        return 1;
    }

    @Override
    protected @NotNull MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public synchronized void applyCarvers(WorldGenRegion region, long seed, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunkAccess, GenerationStep.Carving carving) {
        int chunkX = chunkAccess.getPos().x;
        int chunkZ = chunkAccess.getPos().z;

        int x = chunkX << 4;
        int z = chunkZ << 4;
        if (!AsteroidChunkGenerator.chunksDone.add(new BlockVec3(x, 0, z))) {
            return;
        }

//        BlockFalling.fallInstantly = true;
//        this.world.getBiome(new BlockPos(x + 16, 0, z + 16));
//        BlockFalling.fallInstantly = false;

        this.rand.setSeed(seed);
        long var7 = this.rand.nextLong() / 2L * 2L + 1L;
        long var9 = this.rand.nextLong() / 2L * 2L + 1L;
        this.rand.setSeed(chunkX * var7 + chunkZ * var9 ^ seed);

        //50:50 chance to include small blocks each chunk
        if (this.rand.nextBoolean()) {
            double density = this.asteroidDensity.getNoise(chunkX * 16, chunkZ * 16) * 0.54;
            int numOfBlocks = (int) Math.ceil(Mth.clamp(this.randFromPoint(chunkX, chunkZ), 0.4, 1) * AsteroidChunkGenerator.MAX_BLOCKS_PER_CHUNK * density + AsteroidChunkGenerator.MIN_BLOCKS_PER_CHUNK);
            int y0 = this.rand.nextInt(2);
            Block block;
            int yRange = AsteroidChunkGenerator.MAX_ASTEROID_Y - AsteroidChunkGenerator.MIN_ASTEROID_Y;
            x += 4;
            z += 4;

            for (int i = 0; i < numOfBlocks; i++) {
                int y = this.rand.nextInt(yRange) + AsteroidChunkGenerator.MIN_ASTEROID_Y;

                //50:50 chance vertically as well
                if (y0 == (y / 16) % 2) {
                    int px = x + this.rand.nextInt(AsteroidChunkGenerator.CHUNK_SIZE_X);
                    int pz = z + this.rand.nextInt(AsteroidChunkGenerator.CHUNK_SIZE_Z);

                    block = GCBlocks.ASTEROID_ROCK;

                    if (this.rand.nextInt(ILMENITE_CHANCE) == 0) {
                        block = GCBlocks.ILMENITE_ORE;
                    } else if (this.rand.nextInt(IRON_CHANCE) == 0) {
                        block = GCBlocks.MARS_IRON_ORE;
                    } else if (this.rand.nextInt(ALUMINUM_CHANCE) == 0) {
                        block = GCBlocks.ALUMINUM_ORE;
                    }

                    chunkAccess.setBlockState(new BlockPos(px, y, pz), block.defaultBlockState(), false);
                    int count = 9;
                    if (!(chunkAccess.getBlockState(new BlockPos(px - 1, y, pz)).isAir())) {
                        count = 1;
                    } else if (!(chunkAccess.getBlockState(new BlockPos(px - 2, y, pz)).isAir())) {
                        count = 3;
                    } else if (!(chunkAccess.getBlockState(new BlockPos(px - 3, y, pz)).isAir())) {
                        count = 5;
                    } else if (!(chunkAccess.getBlockState(new BlockPos(px - 4, y, pz)).isAir())) {
                        count = 7;
                    }
                    //world.setLightFor(EnumSkyBlock.BLOCK, new BlockPos(px - (count > 1 ? 1 : 0), y, pz), count);
                }
            }
        }

        if (this.largeAsteroidsLastChunkX != chunkX || this.largeAsteroidsLastChunkZ != chunkZ) {
            this.generateChunkData(null, null, null, chunkAccess);
        }

        this.rand.setSeed(chunkX * var7 + chunkZ * var9 ^ seed);

//         // Update all block lighting
//         for (int xx = 0; xx < 16; xx++) {
//             int xPos = x + xx;
//             for (int zz = 0; zz < 16; zz++) {
//                 int zPos = z + zz;

//                 // Asteroid at min height 48, size 20, can't have lit blocks below 16
//                 for (int y = 16; y < 240; y++) {
// //LIGHTTEMP                    world.checkLightFor(EnumSkyBlock.BLOCK, new BlockPos(xPos, y, zPos));
//                 }
//             }
//         }

    }

    @Override
    public void buildSurface(WorldGenRegion region, StructureManager structureManager, RandomState randomState, ChunkAccess chunkAccess) {

    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion region) {
        ChunkPos chunkPos = region.getCenter();
        NaturalSpawner.spawnMobsForChunkGeneration(region, region.getBiome(chunkPos.getMiddleBlockPosition(this.getSeaLevel())), chunkPos, region.getRandom());
    }

    @Override
    public int getGenDepth() {
        return CHUNK_SIZE_Y;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState noiseConfig, StructureManager structureAccessor, ChunkAccess chunk) {
        return CompletableFuture.completedFuture(this.generateChunkData(blender, noiseConfig, structureAccessor, chunk));
    }


    @Override
    public int getSeaLevel() {
        return 0;
    }

    @Override
    public int getMinY() {
        return MIN_Y;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types types, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        BlockState[] column = this.buildBaseColumn(x, z, levelHeightAccessor);
        int minY = levelHeightAccessor.getMinBuildHeight();

        for (int index = column.length - 1; index >= 0; index--) {
            if (types.isOpaque().test(column[index])) {
                return minY + index + 1;
            }
        }

        return minY;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        return new NoiseColumn(levelHeightAccessor.getMinBuildHeight(), this.buildBaseColumn(x, z, levelHeightAccessor));
    }

    @Override
    public void addDebugScreenInfo(List<String> list, RandomState randomState, BlockPos blockPos) {

    }

    private synchronized BlockState[] buildBaseColumn(int blockX, int blockZ, LevelHeightAccessor levelHeightAccessor) {
        int minY = levelHeightAccessor.getMinBuildHeight();
        BlockState[] states = new BlockState[levelHeightAccessor.getHeight()];
        Arrays.fill(states, AIR);
        this.fillLargeAsteroidColumn(blockX, blockZ, minY, minY + states.length, states);
        this.fillDwarfPlanetColumn(blockX, blockZ, minY, minY + states.length, states);
        return states;
    }

    private void fillDwarfPlanetColumn(int blockX, int blockZ, int minY, int maxY, BlockState[] states) {
        for (DwarfPlanet planet : this.getDwarfPlanetsIntersecting(blockX, blockZ, blockX + 1, blockZ + 1)) {
            int yMin = Math.max(minY, planet.y() - planet.radius() - 4);
            int yMax = Math.min(maxY, planet.y() + planet.radius() + 5);
            for (int y = yMin; y < yMax; y++) {
                BlockState state = this.getDwarfPlanetBlock(planet, blockX, y, blockZ);
                if (state != null) {
                    states[y - minY] = state;
                }
            }
        }
    }

    private void fillLargeAsteroidColumn(int blockX, int blockZ, int minY, int maxY, BlockState[] states) {
        int chunkX = blockX >> 4;
        int chunkZ = blockZ >> 4;
        Random random = new Random();
        int rangeY = AsteroidChunkGenerator.MAX_ASTEROID_Y - AsteroidChunkGenerator.MIN_ASTEROID_Y;
        int rangeSize = AsteroidChunkGenerator.MAX_ASTEROID_RADIUS - AsteroidChunkGenerator.MIN_ASTEROID_RADIUS;

        for (int i = chunkX - 3; i < chunkX + 3; i++) {
            int minX = i * 16;
            int maxX = minX + AsteroidChunkGenerator.CHUNK_SIZE_X;
            for (int k = chunkZ - 3; k < chunkZ + 3; k++) {
                int minZ = k * 16;
                int maxZ = minZ + AsteroidChunkGenerator.CHUNK_SIZE_Z;

                for (int asteroidX = minX; asteroidX < maxX; asteroidX += 2) {
                    for (int asteroidZ = minZ; asteroidZ < maxZ; asteroidZ += 2) {
                        if (this.shouldGenerateLargeAsteroid(asteroidX, asteroidZ)) {
                            random.setSeed(asteroidX + asteroidZ * 3067L);
                            int asteroidY = random.nextInt(rangeY) + AsteroidChunkGenerator.MIN_ASTEROID_Y;
                            int size = random.nextInt(rangeSize) + AsteroidChunkGenerator.MIN_ASTEROID_RADIUS;
                            this.fillAsteroidColumn(blockX, blockZ, minY, maxY, states, asteroidX, asteroidY, asteroidZ, size);
                        }
                    }
                }
            }
        }
    }

    private boolean shouldGenerateLargeAsteroid(int x, int z) {
        return this.randFromPointPos(x, z) < (this.asteroidDensity.getNoise(x, z) + 0.4) / AsteroidChunkGenerator.ASTEROID_CHANCE;
    }

    private void fillAsteroidColumn(int blockX, int blockZ, int minY, int maxY, BlockState[] states, int asteroidX, int asteroidY, int asteroidZ, int size) {
        int reach = size + AsteroidChunkGenerator.MAX_ASTEROID_SKEW + 2;
        if (blockX < asteroidX - reach || blockX >= asteroidX + reach || blockZ < asteroidZ - reach || blockZ >= asteroidZ + reach) {
            return;
        }

        int yMin = Math.max(minY, asteroidY - reach);
        int yMax = Math.min(maxY, asteroidY + reach);
        if (yMin >= yMax) {
            return;
        }

        float noiseOffsetX = this.randFromPoint(asteroidX, asteroidY, asteroidZ) * AsteroidChunkGenerator.NOISE_OFFSET_SIZE;
        float noiseOffsetY = this.randFromPoint(asteroidX * 7, asteroidY * 11, asteroidZ * 13) * AsteroidChunkGenerator.NOISE_OFFSET_SIZE;
        float noiseOffsetZ = this.randFromPoint(asteroidX * 17, asteroidY * 23, asteroidZ * 29) * AsteroidChunkGenerator.NOISE_OFFSET_SIZE;
        this.setOtherAxisFrequency(1.0F / size);

        float sizeY = size + this.asteroidSkewY.getNoise(blockX + noiseOffsetX, blockZ + noiseOffsetZ);
        sizeY *= sizeY;
        int distanceX = asteroidX - blockX;
        int distanceZ = asteroidZ - blockZ;

        for (int y = yMin; y < yMax; y++) {
            float dSizeX = distanceX / (size + this.asteroidSkewX.getNoise(y + noiseOffsetY, blockZ + noiseOffsetZ));
            float dSizeZ = distanceZ / (size + this.asteroidSkewZ.getNoise(blockX + noiseOffsetX, y + noiseOffsetY));
            dSizeX *= dSizeX;
            dSizeZ *= dSizeZ;

            int distanceY = asteroidY - y;
            distanceY *= distanceY;
            float distance = dSizeX + distanceY / sizeY + dSizeZ;
            distance += this.asteroidTurbulance.getNoise(blockX, y, blockZ);

            if (distance <= 1) {
                states[y - minY] = BASE_ASTEROID_STATE;
            }
        }
    }

    private float randFromPointPos(int x, int z) {
        int n = x + z * 57;
        n ^= n << 13;
        n = n * (n * n * 15731 + 789221) + 1376312589 & 0x3fffffff;
        return 1.0F - n / 1073741824.0F;
    }

    private final void setOtherAxisFrequency(float frequency) {
        this.asteroidSkewX.frequencyY = frequency;
        this.asteroidSkewX.frequencyZ = frequency;

        this.asteroidSkewY.frequencyX = frequency;
        this.asteroidSkewY.frequencyZ = frequency;

        this.asteroidSkewZ.frequencyX = frequency;
        this.asteroidSkewZ.frequencyY = frequency;
    }

    private float randFromPoint(int x, int y, int z) {
        int n = x + z * 57 + y * 571;
        n ^= n << 13;
        n = n * (n * n * 15731 + 789221) + 1376312589 & 0x7fffffff;
        return 1.0F - n / 1073741824.0F;
    }

    private float randFromPoint(int x, int z) {
        int n = x + z * 57;
        n ^= n << 13;
        n = n * (n * n * 15731 + 789221) + 1376312589 & 0x7fffffff;
        return 1.0F - n / 1073741824.0F;
    }

    public void addAsteroid(int x, int y, int z, int size, int core) {
        AsteroidData coords = new AsteroidData(x, y, z, size, core);
        if (!this.asteroids.contains(coords)) {
            if (this.dataNotLoaded) {
                this.loadAsteroidSavedData();
            }
            if (!this.asteroids.contains(coords)) {
                this.addToNBT(this.datafile.datacompound, coords);
                this.asteroids.add(coords);
            }
        }
    }

    private void addToNBT(CompoundTag nbt, AsteroidData coords) {
        ListTag coordList = nbt.getList("coords", 10);
        CompoundTag tag = new CompoundTag();
        coords.writeToNBT(tag);
        coordList.add(tag);
        nbt.put("coords", coordList);
        this.datafile.setDirty();
        Path dataPath = Path.of(currentWorldSaveDirectory.toString(), saveDataID);
        Path dataFile = dataPath.resolve("data.dat");
        this.setData(dataFile, datafile);
    }


    private void writeToNBT(CompoundTag nbt) {
        ListTag coordList = new ListTag();
        for (AsteroidData coords : this.asteroids) {
            CompoundTag tag = new CompoundTag();
            coords.writeToNBT(tag);
            coordList.add(tag);
        }
        nbt.put("coords", coordList);
        this.datafile.setDirty();
        Path dataPath = Path.of(currentWorldSaveDirectory.toString(), saveDataID);
        Path dataFile = dataPath.resolve("data.dat");
        this.setData(dataFile, datafile);
    }

    private static class AsteroidData {
        public float[] sizeYArray;
        public int xMinArray;
        public int zMinArray;
        public int xMax;
        public int zMax;
        public int zSizeArray;
        public int asteroidSizeArray;
        public int asteroidXArray;
        public int asteroidYArray;
        public int asteroidZArray;

        public AsteroidData(float[] sizeYArray2, int xMin, int zMin, int xmax, int zmax, int zSize, int size, int asteroidX, int asteroidY, int asteroidZ) {
            this.sizeYArray = sizeYArray2.clone();
            this.xMinArray = xMin;
            this.zMinArray = zMin;
            this.xMax = xmax;
            this.zMax = zmax;
            this.zSizeArray = zSize;
            this.asteroidSizeArray = size;
            this.asteroidXArray = asteroidX;
            this.asteroidYArray = asteroidY;
            this.asteroidZArray = asteroidZ;
        }

        protected BlockVec3 centre;
        protected int sizeAndLandedFlag = 15;
        protected int coreAndSpawnedFlag = -2;

        public AsteroidData(int x, int y, int z) {
            this.centre = new BlockVec3(x, y, z);
        }

        public AsteroidData(int x, int y, int z, int size, int core) {
            this.centre = new BlockVec3(x, y, z);
            this.sizeAndLandedFlag = size;
            this.coreAndSpawnedFlag = core;
        }

        public AsteroidData(BlockVec3 bv) {
            this.centre = bv;
        }

        @Override
        public int hashCode() {
            if (this.centre != null) {
                return this.centre.hashCode();
            } else {
                return 0;
            }
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof AsteroidData) {
                BlockVec3 vector = ((AsteroidData) o).centre;
                return this.centre.x == vector.x && this.centre.y == vector.y && this.centre.z == vector.z;
            }

            if (o instanceof BlockVec3) {
                BlockVec3 vector = (BlockVec3) o;
                return this.centre.x == vector.x && this.centre.y == vector.y && this.centre.z == vector.z;
            }

            return false;
        }

        public CompoundTag writeToNBT(CompoundTag tag) {
            tag.putInt("x", this.centre.x);
            tag.putInt("y", this.centre.y);
            tag.putInt("z", this.centre.z);
            tag.putInt("coreAndFlag", this.coreAndSpawnedFlag);
            tag.putInt("sizeAndFlag", this.sizeAndLandedFlag);

            return tag;
        }

        public static AsteroidData readFromNBT(CompoundTag tag) {
            BlockVec3 tempVector = new BlockVec3();
            tempVector.x = tag.getInt("x");
            tempVector.y = tag.getInt("y");
            tempVector.z = tag.getInt("z");

            AsteroidData roid = new AsteroidData(tempVector);
            if (tag.hasUUID("coreAndFlag")) {
                roid.coreAndSpawnedFlag = tag.getInt("coreAndFlag");
            }
            if (tag.hasUUID("sizeAndFlag")) {
                roid.sizeAndLandedFlag = tag.getInt("sizeAndFlag");
            }

            return roid;
        }
    }

    private int getIndex(int x, int y, int z) {
        return x * AsteroidChunkGenerator.CHUNK_SIZE_Y * 16 | z * AsteroidChunkGenerator.CHUNK_SIZE_Y | y;
    }

    public void loadAsteroidSavedData() {
        Path dataPath = Path.of(currentWorldSaveDirectory.toString(), saveDataID);
        Path dataFile = dataPath.resolve("data.dat");

        this.datafile = this.loadData(dataFile);

        if (this.datafile == null) {
            if (!Files.exists(dataFile)) {
                try {
                    Files.createDirectories(dataPath);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                try {
                    Files.createFile(dataFile);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            this.datafile = new AsteroidSaveData("");
            this.writeToNBT(this.datafile.datacompound);
            this.setData(dataFile, this.datafile);
        } else {
            this.readFromNBT(this.datafile.datacompound);
        }

        this.dataNotLoaded = false;

    }

    public void setData(Path filePath, AsteroidSaveData data) {
        try {
            NbtIo.write(data.datacompound, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public AsteroidSaveData loadData(Path filePath) {
        if (Files.exists(filePath)) {
            CompoundTag tag;
            try {
                tag = NbtIo.read(filePath);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            AsteroidSaveData saveData = new AsteroidSaveData("");
            saveData.datacompound = tag;
            return saveData;
        } else {
            return null;
        }
    }


    private void readFromNBT(CompoundTag nbt) {
        ListTag coordList = nbt.getList("coords", 10);
        if (coordList.size() > 0) {
            for (int j = 0; j < coordList.size(); j++) {
                CompoundTag tag1 = coordList.getCompound(j);

                if (tag1 != null) {
                    this.asteroids.add(AsteroidData.readFromNBT(tag1));
                }
            }
        }
    }

    public BlockVec3 isLargeAsteroidAt(int x0, int z0) {
        int originChunkX = x0 >> 4;
        int originChunkZ = z0 >> 4;

        for (int radius = 0; radius <= 32; radius++) {
            BlockVec3 asteroid = this.getLargeAsteroidInRing(originChunkX, originChunkZ, radius);
            if (asteroid != null) {
                return asteroid;
            }
        }

        return null;
    }

    private BlockVec3 getLargeAsteroidInRing(int originChunkX, int originChunkZ, int radius) {
        for (int offset = -radius; offset <= radius; offset++) {
            BlockVec3 asteroid = getLargeAsteroidInChunk(originChunkX + offset, originChunkZ - radius);
            if (asteroid != null) {
                return asteroid;
            }

            if (radius > 0) {
                asteroid = getLargeAsteroidInChunk(originChunkX + offset, originChunkZ + radius);
                if (asteroid != null) {
                    return asteroid;
                }
            }
        }

        for (int offset = -radius + 1; offset < radius; offset++) {
            BlockVec3 asteroid = getLargeAsteroidInChunk(originChunkX - radius, originChunkZ + offset);
            if (asteroid != null) {
                return asteroid;
            }

            if (radius > 0) {
                asteroid = getLargeAsteroidInChunk(originChunkX + radius, originChunkZ + offset);
                if (asteroid != null) {
                    return asteroid;
                }
            }
        }

        return null;
    }

    private BlockVec3 getLargeAsteroidInChunk(int chunkX, int chunkZ) {
        int minX = chunkX * AsteroidChunkGenerator.CHUNK_SIZE_X;
        int minZ = chunkZ * AsteroidChunkGenerator.CHUNK_SIZE_Z;

        for (int x = minX; x < minX + AsteroidChunkGenerator.CHUNK_SIZE_X; x += 2) {
            for (int z = minZ; z < minZ + AsteroidChunkGenerator.CHUNK_SIZE_Z; z += 2) {
                // Keep this predicate and seed in sync with generateChunkData().
                if (this.randFromPointPos(x, z) < (this.asteroidDensity.getNoise(x, z) + 0.4) / AsteroidChunkGenerator.ASTEROID_CHANCE) {
                    Random random = new Random(x + z * 3067L);
                    int y = random.nextInt(AsteroidChunkGenerator.MAX_ASTEROID_Y - AsteroidChunkGenerator.MIN_ASTEROID_Y)
                            + AsteroidChunkGenerator.MIN_ASTEROID_Y;
                    return new BlockVec3(x, y, z);
                }
            }
        }

        return null;
    }

}
