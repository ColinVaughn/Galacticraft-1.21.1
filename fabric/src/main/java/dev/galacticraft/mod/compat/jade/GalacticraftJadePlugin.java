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

package dev.galacticraft.mod.compat.jade;

import dev.galacticraft.machinelib.api.block.MachineBlock;
import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.mod.content.block.decoration.FlagBlock;
import dev.galacticraft.mod.content.block.entity.machine.OxygenBubbleDistributorBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.OxygenSealerBlockEntity;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/** NeoForge finds the annotation; Fabric uses the "jade" entrypoint. */
@WailaPlugin
public class GalacticraftJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(JadeProviders.MachineStatus.INSTANCE, MachineBlockEntity.class);
        registration.registerBlockDataProvider(JadeProviders.SealerState.INSTANCE, OxygenSealerBlockEntity.class);
        registration.registerBlockDataProvider(JadeProviders.BubbleSize.INSTANCE, OxygenBubbleDistributorBlockEntity.class);
        registration.registerEntityDataProvider(JadeProviders.OxygenTanks.INSTANCE, LivingEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(JadeProviders.MachineStatus.INSTANCE, MachineBlock.class);
        // The sealer and distributor are plain SimpleMachineBlocks, so these only show when their server data arrives.
        registration.registerBlockComponent(JadeProviders.SealerState.INSTANCE, MachineBlock.class);
        registration.registerBlockComponent(JadeProviders.BubbleSize.INSTANCE, MachineBlock.class);
        registration.registerEntityComponent(JadeProviders.RocketFuel.INSTANCE, RocketEntity.class);
        registration.registerEntityComponent(JadeProviders.OxygenTanks.INSTANCE, LivingEntity.class);
        registration.addRayTraceCallback((hit, accessor, original) -> redirectFlag(registration, accessor));
    }

    private static Accessor<?> redirectFlag(IWailaClientRegistration registration, Accessor<?> accessor) {
        if (!(accessor instanceof BlockAccessor block) || !(block.getBlock() instanceof FlagBlock)) return accessor;
        BlockState state = block.getBlockState();
        if (state.getValue(FlagBlock.SECTION) == FlagBlock.Section.BOTTOM) return accessor;
        Level level = block.getLevel();
        BlockPos base = FlagBlock.getBaseBlockPos(state, block.getPosition());
        BlockState baseState = level.getBlockState(base);
        if (!(baseState.getBlock() instanceof FlagBlock)) return accessor;
        BlockHitResult hit = new BlockHitResult(base.getCenter(), block.getSide(), base, block.getHitResult().isInside());
        return registration.blockAccessor().from(block).hit(hit).blockState(baseState)
                .blockEntity(() -> level.getBlockEntity(base)).build();
    }
}
