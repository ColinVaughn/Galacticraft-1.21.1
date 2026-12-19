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

package dev.galacticraft.mod.content.block.entity;

import dev.galacticraft.mod.content.entity.vehicle.RocketCargoLogic;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/**
 * Size is saved with the items and restored before they are read back. Shared by both loaders:
 * NeoForge sized itself off its empty default, so clients got no cargo rows (#29).
 */
public final class ParachestSize {
    /** The launch pad, the rocket and the fuel container; everything before them is rocket cargo. */
    public static final int NON_CARGO_SLOTS = 3;
    private static final String SIZE_KEY = "size";

    private ParachestSize() {}

    public static NonNullList<ItemStack> emptyInventory() {
        return NonNullList.withSize(NON_CARGO_SLOTS, ItemStack.EMPTY);
    }

    public static NonNullList<ItemStack> load(CompoundTag nbt, HolderLookup.Provider registryLookup) {
        NonNullList<ItemStack> inventory = NonNullList.withSize(readSize(nbt), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(nbt, inventory, registryLookup);
        return inventory;
    }

    public static void save(CompoundTag nbt, NonNullList<ItemStack> inventory, HolderLookup.Provider registryLookup) {
        nbt.putInt(SIZE_KEY, inventory.size());
        ContainerHelper.saveAllItems(nbt, inventory, registryLookup);
    }

    /**
     * Older saves have no size, so derive it from the items, rounded up to whole rows.
     */
    private static int readSize(CompoundTag nbt) {
        if (nbt.contains(SIZE_KEY)) {
            return Math.max(NON_CARGO_SLOTS, nbt.getInt(SIZE_KEY));
        }

        int highestSlot = -1;
        ListTag items = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < items.size(); i++) {
            highestSlot = Math.max(highestSlot, items.getCompound(i).getByte("Slot") & 255);
        }

        int cargo = Math.max(0, highestSlot + 1 - NON_CARGO_SLOTS);
        int rows = (cargo + RocketCargoLogic.SLOTS_PER_ROW - 1) / RocketCargoLogic.SLOTS_PER_ROW;
        return rows * RocketCargoLogic.SLOTS_PER_ROW + NON_CARGO_SLOTS;
    }
}
