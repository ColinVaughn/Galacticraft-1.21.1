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

import dev.galacticraft.machinelib.api.block.entity.MachineBlockEntity;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.block.entity.machine.OxygenBubbleDistributorBlockEntity;
import dev.galacticraft.mod.content.block.entity.machine.OxygenSealerBlockEntity;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.content.item.OxygenTankItem;
import dev.galacticraft.mod.util.Translations;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.StreamServerDataProvider;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

final class JadeProviders {
    private JadeProviders() {}

    /** Galacticraft fluids are in droplets on both loaders, 81 per millibucket. */
    static String millibuckets(long droplets) {
        return droplets == Long.MAX_VALUE ? "∞" : String.format("%,d", droplets / 81);
    }

    /** A machine's status lives only on the server. */
    enum MachineStatus implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, Component> {
        INSTANCE;

        private static final ResourceLocation UID = Constant.id("machine_status");

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            this.decodeFromData(accessor).ifPresent(status -> tooltip.add(Component.translatable(Translations.Compat.JADE_STATUS, status)));
        }

        @Override
        public Component streamData(BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof MachineBlockEntity machine)) return null;
            return machine.getState().getStatusText(machine.getRedstoneMode());
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Component> streamCodec() {
            return ComponentSerialization.STREAM_CODEC;
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    enum SealerState implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, Boolean> {
        INSTANCE;

        private static final ResourceLocation UID = Constant.id("sealer_state");

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            this.decodeFromData(accessor).ifPresent(sealed -> tooltip.add(sealed
                    ? Component.translatable(Translations.Compat.JADE_SEALED).withStyle(ChatFormatting.GREEN)
                    : Component.translatable(Translations.Compat.JADE_NOT_SEALED).withStyle(ChatFormatting.RED)));
        }

        @Override
        public Boolean streamData(BlockAccessor accessor) {
            return accessor.getBlockEntity() instanceof OxygenSealerBlockEntity sealer ? sealer.isSealed() : null;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Boolean> streamCodec() {
            return ByteBufCodecs.BOOL.cast();
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    record Bubble(double size, int target) {
        static final StreamCodec<ByteBuf, Bubble> CODEC = StreamCodec.composite(
                ByteBufCodecs.DOUBLE, Bubble::size,
                ByteBufCodecs.VAR_INT, Bubble::target,
                Bubble::new);
    }

    enum BubbleSize implements IBlockComponentProvider, StreamServerDataProvider<BlockAccessor, Bubble> {
        INSTANCE;

        private static final ResourceLocation UID = Constant.id("bubble_size");

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            this.decodeFromData(accessor).ifPresent(bubble -> tooltip.add(Component.translatable(
                    Translations.Compat.JADE_BUBBLE, String.format("%.1f", bubble.size()), bubble.target())));
        }

        @Override
        public Bubble streamData(BlockAccessor accessor) {
            return accessor.getBlockEntity() instanceof OxygenBubbleDistributorBlockEntity distributor
                    ? new Bubble(distributor.getSize(), distributor.getTargetSize()) : null;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Bubble> streamCodec() {
            return Bubble.CODEC.cast();
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    enum RocketFuel implements IEntityComponentProvider {
        INSTANCE;

        private static final ResourceLocation UID = Constant.id("rocket_fuel");

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof RocketEntity rocket)) return;
            tooltip.add(Component.translatable(Translations.Compat.JADE_FUEL,
                    millibuckets(rocket.getFuel()), millibuckets(rocket.getFuelTankCapacity())));
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }

    record Tank(int slot, long amount, long capacity) {
        static final StreamCodec<ByteBuf, Tank> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Tank::slot,
                ByteBufCodecs.VAR_LONG, Tank::amount,
                ByteBufCodecs.VAR_LONG, Tank::capacity,
                Tank::new);
    }

    /** Clients only learn a mob's tank size, never its contents. */
    enum OxygenTanks implements IEntityComponentProvider, StreamServerDataProvider<EntityAccessor, List<Tank>> {
        INSTANCE;

        private static final ResourceLocation UID = Constant.id("oxygen_tanks");

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            this.decodeFromData(accessor).ifPresent(tanks -> tanks.forEach(tank ->
                    tooltip.add(Component.translatable(Translations.Compat.JADE_OXYGEN_TANK, tank.slot() + 1,
                            millibuckets(tank.amount()), millibuckets(tank.capacity())))));
        }

        @Override
        public List<Tank> streamData(EntityAccessor accessor) {
            if (!(accessor.getEntity() instanceof LivingEntity entity)) return null;
            Container tanks = entity.galacticraft$getOxygenTanks();
            List<Tank> worn = new ArrayList<>();
            for (int i = 0; i < tanks.getContainerSize(); i++) {
                if (!(tanks.getItem(i).getItem() instanceof OxygenTankItem)) continue;
                var storage = OxygenTankItem.getStorage(tanks.getItem(i));
                if (storage != null) worn.add(new Tank(i, storage.getAmount(), storage.getCapacity()));
            }
            return worn.isEmpty() ? null : worn;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, List<Tank>> streamCodec() {
            return Tank.CODEC.apply(ByteBufCodecs.list()).cast();
        }

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
    }
}
