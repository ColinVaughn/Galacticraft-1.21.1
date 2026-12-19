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

package dev.galacticraft.mod.screen;

import dev.architectury.registry.menu.MenuRegistry;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity.SlimelingInventory;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class SlimelingMenu extends AbstractContainerMenu {
    public static final int STORAGE_START = 1, PLAYER_START = 1 + SlimelingInventory.STORAGE_SLOTS, HOTBAR_START = PLAYER_START + 27, END = HOTBAR_START + 9;

    public final @Nullable SlimelingEntity slimeling;
    private final Container container;

    public SlimelingMenu(int syncId, Inventory playerInventory, int entityId) {
        this(syncId, playerInventory, playerInventory.player.level().getEntity(entityId) instanceof SlimelingEntity s ? s : null);
    }

    public SlimelingMenu(int syncId, Inventory playerInventory, @Nullable SlimelingEntity slimeling) {
        super(GCMenuTypes.SLIMELING, syncId);
        this.slimeling = slimeling;
        this.container = slimeling == null ? new SimpleContainer(1 + SlimelingInventory.STORAGE_SLOTS) : slimeling.getInventory();

        this.addSlot(new Slot(this.container, SlimelingInventory.BAG_SLOT, 9, 30) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return SlimelingInventory.isBag(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(this.container, 1 + column + row * 9, 8 + column * 18, 54 + row * 18) {
                @Override
                public boolean isActive() {
                    return SlimelingMenu.this.hasBag();
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return SlimelingMenu.this.hasBag();
                }
            });
        }
        for (int row = 0; row < 3; row++) for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column + (row + 1) * 9, 8 + column * 18, 129 + row * 18));
        }
        for (int column = 0; column < 9; column++) this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 187));
    }

    public static void open(ServerPlayer player, SlimelingEntity slimeling) {
        int id = slimeling.getId();
        MenuRegistry.openExtendedMenu(player, new SimpleMenuProvider(
                (syncId, inventory, p) -> new SlimelingMenu(syncId, inventory, slimeling),
                Component.empty()), buf -> buf.writeInt(id));
    }

    public boolean hasBag() {
        return this.slimeling != null && this.slimeling.hasBag();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < PLAYER_START) {
            if (!this.moveItemStackTo(stack, PLAYER_START, END, true)) return ItemStack.EMPTY;
        } else if (SlimelingInventory.isBag(stack) && !this.slots.get(0).hasItem()) {
            if (!this.moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        } else if (this.hasBag() && this.moveItemStackTo(stack, STORAGE_START, PLAYER_START, false)) {
            // Moved into the bag.
        } else if (index < HOTBAR_START) {
            if (!this.moveItemStackTo(stack, HOTBAR_START, END, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, PLAYER_START, HOTBAR_START, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return stack.getCount() == original.getCount() ? ItemStack.EMPTY : original;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.slimeling != null && this.container.stillValid(player);
    }
}
