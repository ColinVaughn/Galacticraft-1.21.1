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
package dev.galacticraft.mod.content.block.entity;

import dev.galacticraft.mod.content.GCBlockEntityTypes;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.block.special.SlimelingEggBlock;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class SlimelingEggBlockEntity extends BlockEntity {
    private int timeToHatch = -1;
    private @Nullable UUID owner;
    private String ownerName = "";

    public SlimelingEggBlockEntity(BlockPos pos, BlockState state) {
        super(GCBlockEntityTypes.SLIMELING_EGG, pos, state);
    }

    public void startHatching(int ticks, Player player) {
        this.timeToHatch = ticks;
        this.owner = player.getUUID();
        this.ownerName = player.getGameProfile().getName();
        this.setChanged();
    }

    public int getTimeToHatch() {
        return this.timeToHatch;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, SlimelingEggBlockEntity egg) {
        if (egg.timeToHatch > 0) {
            egg.timeToHatch--;
            egg.setChanged();
            return;
        }
        if (egg.timeToHatch != 0 || egg.owner == null || !(state.getBlock() instanceof SlimelingEggBlock block)) return;
        SlimelingEntity slimeling = GCEntityTypes.SLIMELING.create(level);
        if (slimeling == null) return;
        slimeling.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        slimeling.setColor(block.color());
        slimeling.setOwnerUUID(egg.owner);
        slimeling.setOwnerName(egg.ownerName);
        slimeling.setTame(true, true);
        slimeling.setHealth(20.0F);
        level.levelEvent(2001, pos, Block.getId(state));
        level.removeBlock(pos, false);
        level.addFreshEntity(slimeling);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("TimeToHatch", this.timeToHatch);
        if (this.owner != null) tag.putUUID("Owner", this.owner);
        tag.putString("OwnerName", this.ownerName);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.timeToHatch = tag.contains("TimeToHatch") ? tag.getInt("TimeToHatch") : -1;
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        this.ownerName = tag.getString("OwnerName");
    }
}
