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

package dev.galacticraft.test.compat;

import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.support.network.AbstractNetworkNodeContainerBlockEntity;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCFluids;
import dev.galacticraft.mod.content.block.entity.ParachestBlockEntity;
import dev.galacticraft.mod.content.block.entity.TreasureChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

/** The destructor mining moon rock is the control for the locked-chest checks that expect nothing. */
public final class RefinedStorageCheck {
    private static final BlockPos CONTROLLER = new BlockPos(4000, 200, 4000);
    private static final BlockPos PARACHEST = CONTROLLER.east(2);
    private static final BlockPos ROCK = CONTROLLER.above(2);
    private static final BlockPos LOCKED_BELOW = CONTROLLER.below(2);
    private static final BlockPos LOCKED_NORTH = CONTROLLER.north(2);

    private RefinedStorageCheck() {}

    public static void check(MinecraftServer server) {
        ServerLevel level = server.overworld();
        level.setChunkForced(CONTROLLER.getX() >> 4, CONTROLLER.getZ() >> 4, true);

        level.setBlockAndUpdate(PARACHEST, GCBlocks.PARACHEST.defaultBlockState());
        ParachestBlockEntity parachest = (ParachestBlockEntity) level.getBlockEntity(PARACHEST);
        NonNullList<ItemStack> cargo = NonNullList.withSize(12, ItemStack.EMPTY);
        cargo.set(0, new ItemStack(Items.DIAMOND, 3));
        parachest.setItems(cargo);
        parachest.setFuel(81000);
        parachest.setChanged();

        level.setBlockAndUpdate(ROCK, GCBlocks.MOON_ROCK.defaultBlockState());
        placeLockedChest(level, LOCKED_BELOW);
        placeLockedChest(level, LOCKED_NORTH);

        level.setBlockAndUpdate(CONTROLLER, block("creative_controller").defaultBlockState());
        level.setBlockAndUpdate(CONTROLLER.east(), facing(block("external_storage"), Direction.EAST));
        level.setBlockAndUpdate(CONTROLLER.north(), facing(block("external_storage"), Direction.NORTH));
        level.setBlockAndUpdate(CONTROLLER.above(), facing(block("destructor"), Direction.UP));
        level.setBlockAndUpdate(CONTROLLER.below(), facing(block("destructor"), Direction.DOWN));

        Checks.later(server, 100, RefinedStorageCheck::inspect);
    }

    private static void inspect(MinecraftServer server) {
        ServerLevel level = server.overworld();
        Collection<ResourceAmount> stored = storage(level);
        require(stored != null, "The Refined Storage network never formed");
        if (stored == null) return;
        LOGGER.info("RS: network holds {}", stored);

        require(itemCount(stored, Items.DIAMOND) == 3, "External storage does not show the parachest's cargo");
        require(stored.stream().anyMatch(a -> a.resource() instanceof FluidResource fluid && fluid.fluid().isSame(GCFluids.FUEL)),
                "External storage does not show the parachest's fuel tank");
        require(level.getBlockState(ROCK).isAir(), "The destructor never mined the moon rock (control)");
        require(level.getBlockState(LOCKED_BELOW).is(GCBlocks.TREASURE_CHEST_TIER_1), "A destructor broke a locked treasure chest");
        require(itemCount(stored, Items.EMERALD) == 0, "Refined Storage reached a locked treasure chest's loot");
        Checks.later(server, 1, s -> s.overworld().setChunkForced(CONTROLLER.getX() >> 4, CONTROLLER.getZ() >> 4, false));
    }

    private static @Nullable Collection<ResourceAmount> storage(ServerLevel level) {
        if (!(level.getBlockEntity(CONTROLLER) instanceof AbstractNetworkNodeContainerBlockEntity<?> controller)) return null;
        for (InWorldNetworkNodeContainer container : controller.getContainerProvider().getContainers()) {
            Network network = container.getNode().getNetwork();
            if (network != null) return network.getComponent(StorageNetworkComponent.class).getAll();
        }
        return null;
    }

    private static long itemCount(Collection<ResourceAmount> stored, Item item) {
        return stored.stream().filter(a -> a.resource() instanceof ItemResource resource && resource.item() == item)
                .mapToLong(ResourceAmount::amount).sum();
    }

    private static void placeLockedChest(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, GCBlocks.TREASURE_CHEST_TIER_1.defaultBlockState());
        TreasureChestBlockEntity chest = (TreasureChestBlockEntity) level.getBlockEntity(pos);
        chest.setItem(0, new ItemStack(Items.EMERALD, 5));
        require(chest.isLocked(), "A freshly placed treasure chest is not locked");
    }

    private static Block block(String path) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath("refinedstorage", path))
                .orElseThrow(() -> new IllegalStateException("refinedstorage:" + path + " is not registered"));
    }

    private static BlockState facing(Block block, Direction direction) {
        BlockState state = block.defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            if (property.getValueClass() == Direction.class && property.getPossibleValues().contains(direction)) {
                return with(state, property, direction);
            }
        }
        throw new IllegalStateException(block + " has no direction property");
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, Object value) {
        return state.setValue(property, property.getValueClass().cast(value));
    }
}
