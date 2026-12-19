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

package dev.galacticraft.mod.content.block.environment;

import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.mars.SludgelingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BacterialSludgeBlock extends LiquidBlock {
    public static final int SPAWN_RANGE = 5;
    public static final int MAX_NEARBY = 3;
    private static final Vec3 DRAG = new Vec3(0.6D, 0.75D, 0.6D);

    public BacterialSludgeBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof SludgelingEntity) return;
        if (entity instanceof Player player && player.getAbilities().flying) return;
        entity.makeStuckInBlock(state, DRAG);
        if (entity instanceof LivingEntity && level instanceof ServerLevel serverLevel) stirUpSludgeling(serverLevel, pos);
    }

    public static void stirUpSludgeling(ServerLevel level, BlockPos pos) {
        AABB area = new AABB(pos).inflate(SPAWN_RANGE);
        if (level.getEntitiesOfClass(SludgelingEntity.class, area).size() >= MAX_NEARBY) return;
        SludgelingEntity sludgeling = GCEntityTypes.SLUDGELING.create(level);
        if (sludgeling == null) return;
        RandomSource random = level.random;
        sludgeling.moveTo(pos.getX() + random.nextInt(5) - 2 + 0.5D, pos.getY(), pos.getZ() + random.nextInt(5) - 2 + 0.5D,
                random.nextFloat() * 360.0F, 0.0F);
        // Never inside the cave wall: fall back to the sludge block itself.
        if (!level.noCollision(sludgeling)) sludgeling.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        level.addFreshEntity(sludgeling);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(1200) == 0) {
            level.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS,
                    random.nextFloat() * 0.25F + 0.75F, 0.00001F + random.nextFloat() * 0.5F, false);
        }
    }
}
