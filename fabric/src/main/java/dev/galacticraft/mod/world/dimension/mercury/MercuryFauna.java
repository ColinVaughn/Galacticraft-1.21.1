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

package dev.galacticraft.mod.world.dimension.mercury;

import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.mercury.DuskSkitterEntity;
import dev.galacticraft.mod.content.entity.mercury.MagmaEelEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public final class MercuryFauna {
    static final int INTERVAL = 80;
    static final int SKITTER_CAP = 10;
    static final int EEL_CAP = 3;
    static final double RANGE = 56.0;

    private MercuryFauna() {
    }

    public static void tick(ServerLevel level) {
        if (level.getGameTime() % INTERVAL != 13 || !MercurySun.isMercury(level)) return;
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || level.getDifficulty() == Difficulty.PEACEFUL) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            populate(level, player);
        }
    }

    public static int populate(ServerLevel level, ServerPlayer player) {
        int added = 0;
        RandomSource random = level.random;
        AABB around = new AABB(player.blockPosition()).inflate(RANGE);
        if (level.getEntitiesOfClass(DuskSkitterEntity.class, around).size() < SKITTER_CAP) {
            added += spawnSkitterPack(level, player, random);
        }
        if (player.getY() < 24 && level.getEntitiesOfClass(MagmaEelEntity.class, around).size() < EEL_CAP) {
            added += spawnEel(level, player, random);
        }
        return added;
    }

    private static int spawnSkitterPack(ServerLevel level, ServerPlayer player, RandomSource random) {
        double sun = MercurySun.sunHeight(level);
        boolean day = sun > DuskSkitterEntity.DIG_IN_SUN;
        int pack = 2 + random.nextInt(3);
        BlockPos center = surfaceNear(level, player, random);
        if (center == null) return 0;
        int added = 0;
        for (int i = 0; i < pack; i++) {
            BlockPos at = center.offset(random.nextInt(5) - 2, 0, random.nextInt(5) - 2);
            at = new BlockPos(at.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ());
            if (!DuskSkitterEntity.canSpawnAt(level, at)) continue;
            DuskSkitterEntity skitter = GCEntityTypes.DUSK_SKITTER.create(level);
            if (skitter == null) break;
            skitter.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
            skitter.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.NATURAL, null);
            if (day) skitter.spawnBuried();
            level.addFreshEntity(skitter);
            added++;
        }
        return added;
    }

    private static int spawnEel(ServerLevel level, ServerPlayer player, RandomSource random) {
        BlockPos lava = lavaNear(level, player, random);
        if (lava == null) return 0;
        MagmaEelEntity eel = GCEntityTypes.MAGMA_EEL.create(level);
        if (eel == null) return 0;
        eel.moveTo(lava.getX() + 0.5, lava.getY() + 0.2, lava.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
        eel.finalizeSpawn(level, level.getCurrentDifficultyAt(lava), MobSpawnType.NATURAL, null);
        level.addFreshEntity(eel);
        return 1;
    }

    private static BlockPos surfaceNear(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < 4; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0, distance = 24.0 + random.nextDouble() * 24.0;
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
            BlockPos column = new BlockPos(x, 0, z);
            if (!level.isLoaded(column)) continue;
            BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (level.isBreathable(at) || level.getBiome(at).is(dev.galacticraft.mod.world.biome.GCBiomes.Mercury.MERCURY_COLD_TRAP)) continue;
            if (Math.abs(at.getY() - player.getY()) > 24) continue;
            return at;
        }
        return null;
    }

    private static BlockPos lavaNear(ServerLevel level, ServerPlayer player, RandomSource random) {
        for (int attempt = 0; attempt < 6; attempt++) {
            BlockPos at = player.blockPosition().offset(random.nextInt(49) - 24, random.nextInt(17) - 12, random.nextInt(49) - 24);
            if (!level.isLoaded(at)) continue;
            if (level.getFluidState(at).is(FluidTags.LAVA) && level.getFluidState(at.below()).is(FluidTags.LAVA)
                    && player.distanceToSqr(at.getX(), at.getY(), at.getZ()) > 12 * 12) {
                return at.below();
            }
        }
        return null;
    }
}
